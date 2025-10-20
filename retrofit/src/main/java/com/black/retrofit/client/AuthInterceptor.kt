package com.black.retrofit.client

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor: Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val newRequest = request.newBuilder()
            .addHeader("X-Naver-Client-Id", "Ze3JOqryUKQ3rnyG51_C")
            .addHeader("X-Naver-Client-Secret", "YTLEdEbQfR")
            .build()
        return chain.proceed(newRequest)
    }
}
