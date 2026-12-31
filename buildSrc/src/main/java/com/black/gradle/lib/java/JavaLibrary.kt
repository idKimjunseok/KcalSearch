package com.black.gradle.lib.java

import com.black.gradle.lib.core.Library

sealed class JavaLibrary : Library() {
    object Inject : JavaLibrary() {
        override val group: String = "javax.inject"
        override val name: String = "javax.inject"
        override val version: String = "1"
    }
}
