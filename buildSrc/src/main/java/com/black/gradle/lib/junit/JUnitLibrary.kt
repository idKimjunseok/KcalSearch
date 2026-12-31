package com.black.gradle.lib.junit

import com.black.gradle.lib.core.Library

sealed class JUnitLibrary: Library() {
    object JUnit : JUnitLibrary() {
        override val group: String = "junit"
        override val name: String = "junit"
        override val version: String = "4.13.2"
    }
}
