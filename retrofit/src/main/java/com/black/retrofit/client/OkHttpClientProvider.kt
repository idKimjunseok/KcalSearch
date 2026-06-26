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
) {
    // OkHttp's default Logger relies on Platform.get().log(), which can be quietly
    // dropped depending on build/log-stripping setup. Logging through android.util.Log
    // directly with a fixed tag guarantees it shows up in logcat (release builds included),
    // so we can confirm whether requests are actually leaving the device.
    private val httpLoggingInterceptor =
        HttpLoggingInterceptor { message -> Log.d(HTTP_LOG_TAG, message) }
            .apply { level = Level.BODY }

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
