package com.black.gradle.lib.squareup

import com.black.gradle.lib.core.Library

sealed class OkHttpLibrary : Library() {
    override val group: String = "com.squareup.okhttp3"
    override val version: String = "4.11.0"

    object LoggingInterceptor : OkHttpLibrary() {
        override val name: String = "logging-interceptor"
    }

    object MockWebServer : OkHttpLibrary() {
        override val name: String = "mockwebserver"
    }

    object OkHttp : OkHttpLibrary() {
        override val name: String = "okhttp"
    }
}
