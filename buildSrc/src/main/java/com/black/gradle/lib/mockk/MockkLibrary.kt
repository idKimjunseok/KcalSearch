package com.black.gradle.lib.mockk

import com.black.gradle.lib.core.Library


sealed class MockkLibrary : Library() {
    object Mockk : MockkLibrary() {
        override val group: String = "io.mockk"
        override val name: String = "mockk"
        override val version: String = "1.13.10"
    }
}
