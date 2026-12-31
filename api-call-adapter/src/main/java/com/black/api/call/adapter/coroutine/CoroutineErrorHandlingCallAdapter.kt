package com.black.api.call.adapter.coroutine

import com.black.api.call.adapter.converter.HttpExceptionConverter
import retrofit2.Call
import retrofit2.CallAdapter
import java.lang.reflect.Type

internal class CoroutineErrorHandlingCallAdapter(
    private val successType: Type,
    private val exceptionConverter: HttpExceptionConverter
) : CallAdapter<Any, Any> {
    override fun responseType(): Type = successType

    override fun adapt(call: Call<Any>): Any = CoroutineResponseCall(call, exceptionConverter)
}
