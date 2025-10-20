package com.black.retrofit.interceptor.timestamp

import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response

class TimestampInterceptor(
    private val currentTimeMillis: () -> Long = { System.currentTimeMillis() }
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.createRequest()
        return chain.proceed(request)
    }

    private fun Interceptor.Chain.createRequest(): Request =
        request()
            .newBuilder()
            .addHeader(REQUEST_TIMESTAMP, currentTimeMillis().toString())
            .build()

    companion object {
        private const val REQUEST_TIMESTAMP: String = "Request-Timestamp"
    }
}
