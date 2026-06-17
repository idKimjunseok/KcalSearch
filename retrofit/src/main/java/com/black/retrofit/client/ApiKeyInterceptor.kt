package com.black.retrofit.client

import okhttp3.Interceptor
import okhttp3.Response

class ApiKeyInterceptor(private val apiKey: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .addHeader(HEADER_X_API_KEY, apiKey)
            .build()
        return chain.proceed(request)
    }

    companion object {
        private const val HEADER_X_API_KEY = "X-API-Key"
    }
}
