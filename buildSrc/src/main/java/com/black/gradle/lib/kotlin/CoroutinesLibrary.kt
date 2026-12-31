package com.black.gradle.lib.kotlin

import com.black.gradle.lib.core.Library

sealed class CoroutinesLibrary : Library() {
    override val group: String = "org.jetbrains.kotlinx"
    override val version: String = "1.7.3"

    object Core : CoroutinesLibrary() {
        override val name: String = "kotlinx-coroutines-core"
    }

    object Android : CoroutinesLibrary() {
        override val name: String = "kotlinx-coroutines-android"
    }

    object PlayService : CoroutinesLibrary() {
        override val name: String = "kotlinx-coroutines-play-services"
    }

    object Rx2 : CoroutinesLibrary() {
        override val name: String = "kotlinx-coroutines-rx2"
    }

    object Test : CoroutinesLibrary() {
        override val name: String = "kotlinx-coroutines-test"
    }
}
