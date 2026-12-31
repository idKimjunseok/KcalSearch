package com.black.gradle.lib.mockito

import com.black.gradle.lib.core.Library


sealed class MockitoLibrary : Library() {
    object Inline : MockitoLibrary() {
        override val group: String = "org.mockito"
        override val name: String = "mockito-inline"
        override val version: String = "5.2.0"
    }

    object Kotlin : MockitoLibrary() {
        override val group: String = "org.mockito.kotlin"
        override val name: String = "mockito-kotlin"
        override val version: String = "5.1.0"
    }
}
