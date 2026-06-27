package com.black.retrofit.client

import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import okhttp3.logging.HttpLoggingInterceptor.Level
import java.time.Duration
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OkHttpClientProvider @Inject constructor(
    @McpApiKey private val mcpApiKey: String,
    @HttpLoggingEnabled private val httpLoggingEnabled: Boolean,
) {
    private val httpLoggingInterceptor =
        HttpLoggingInterceptor { message -> Log.d(HTTP_LOG_TAG, message) }
            .apply { level = if (httpLoggingEnabled) Level.BODY else Level.NONE }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .readTimeout(READ_TIMEOUT)
        .writeTimeout(WRITE_TIMEOUT)
        .connectTimeout(CONNECT_TIMEOUT)
        .addInterceptor(AuthInterceptor())
        .addInterceptor(ApiKeyInterceptor(mcpApiKey))
        .addInterceptor(AcceptLanguageInterceptor())
        .addInterceptor(httpLoggingInterceptor)
        .build()

    fun get(): OkHttpClient = okHttpClient

    companion object {
        const val HTTP_LOG_TAG = "KcalSearchHttp"
        private val READ_TIMEOUT: Duration = Duration.ofSeconds(30L /* seconds */)
        private val WRITE_TIMEOUT: Duration = Duration.ofSeconds(30L /* seconds */)
        private val CONNECT_TIMEOUT: Duration = Duration.ofSeconds(30L /* seconds */)
    }
}
