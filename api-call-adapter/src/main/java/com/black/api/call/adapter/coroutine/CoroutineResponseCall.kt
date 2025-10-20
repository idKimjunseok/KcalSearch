package com.black.api.call.adapter.coroutine

import com.black.api.call.adapter.converter.HttpExceptionConverter
import okhttp3.Request
import okio.Timeout
import retrofit2.Call
import retrofit2.Callback
import retrofit2.HttpException
import retrofit2.Response


internal class CoroutineResponseCall(
    private val call: Call<Any>,
    private val exceptionConverter: HttpExceptionConverter
) : Call<Any> {
    override fun enqueue(callback: Callback<Any>) =
        call.enqueue(object : Callback<Any> {
            override fun onResponse(call: Call<Any>, response: Response<Any>) {
                if (response.isSuccessful) {
                    callback.onResponse(
                        this@CoroutineResponseCall,
                        Response.success(response.body())
                    )
                    return
                }

                val exception = exceptionConverter.covert(call.request(), HttpException(response))
                callback.onFailure(this@CoroutineResponseCall, exception)
            }

            override fun onFailure(call: Call<Any>, throwable: Throwable) {
                val gripException = exceptionConverter.covert(call.request(), throwable)
                callback.onFailure(this@CoroutineResponseCall, gripException)
            }
        })

    override fun isExecuted() = call.isExecuted

    override fun clone() =
        CoroutineResponseCall(call.clone(), exceptionConverter)

    override fun isCanceled() = call.isCanceled

    override fun cancel() = call.cancel()

    override fun execute(): Response<Any> {
        throw UnsupportedOperationException("NetworkResponseCall doesn't support execute")
    }

    override fun request(): Request = call.request()

    override fun timeout(): Timeout = call.timeout()
}
