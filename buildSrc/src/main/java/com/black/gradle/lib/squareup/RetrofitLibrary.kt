package com.black.gradle.lib.squareup

import com.black.gradle.lib.core.Library

sealed class RetrofitLibrary : Library() {
    override val group: String = "com.squareup.retrofit2"
    override val version: String = "2.9.0"

    object AdapterRxJava2 : RetrofitLibrary() {
        override val name: String = "adapter-rxjava2"
    }

    object ConverterGson : RetrofitLibrary() {
        override val name: String = "converter-gson"
    }

    object Retrofit : RetrofitLibrary() {
        override val name: String = "retrofit"
    }
}
