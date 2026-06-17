package com.black.retrofit.client

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import okhttp3.logging.HttpLoggingInterceptor.Level
import java.time.Duration
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OkHttpClientProvider @Inject constructor(
    @McpApiKey private val mcpApiKey: String,
) {
    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .readTimeout(READ_TIMEOUT)
        .writeTimeout(WRITE_TIMEOUT)
        .connectTimeout(CONNECT_TIMEOUT)
        .addInterceptor(AuthInterceptor())
        .addInterceptor(ApiKeyInterceptor(mcpApiKey))
        .addInterceptor(AcceptLanguageInterceptor())
        .addInterceptor(HttpLoggingInterceptor().apply { level = Level.BODY })
        .build()

    fun get(): OkHttpClient = okHttpClient


    companion object {
        private val READ_TIMEOUT: Duration = Duration.ofSeconds(30L /* seconds */)
        private val WRITE_TIMEOUT: Duration = Duration.ofSeconds(30L /* seconds */)
        private val CONNECT_TIMEOUT: Duration = Duration.ofSeconds(30L /* seconds */)
    }
}
