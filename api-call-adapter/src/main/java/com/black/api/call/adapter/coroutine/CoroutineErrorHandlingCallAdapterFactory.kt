package com.black.api.call.adapter.coroutine

import com.black.api.call.adapter.converter.HttpExceptionConverter
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.CallAdapter
import retrofit2.Retrofit
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type

class CoroutineErrorHandlingCallAdapterFactory(
    private val gson: Gson,
    private val exceptionConverter: HttpExceptionConverter =
        HttpExceptionConverter(gson = gson)
) : CallAdapter.Factory() {
    override fun get(
        returnType: Type,
        annotations: Array<Annotation>,
        retrofit: Retrofit
    ): CallAdapter<Any, Any>? {
        if (getRawType(returnType) != Call::class.java) return null

        check(returnType is ParameterizedType) {
            "return type must be parameterized as Call$returnType"
        }

        val responseType = getParameterUpperBound(0, returnType)

        return CoroutineErrorHandlingCallAdapter(responseType, exceptionConverter)
    }
}
