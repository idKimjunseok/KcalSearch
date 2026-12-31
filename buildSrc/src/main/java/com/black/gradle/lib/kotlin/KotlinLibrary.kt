package com.black.gradle.lib.kotlin

import com.black.gradle.lib.core.Library

sealed class KotlinLibrary : Library() {
    override val group: String = "org.jetbrains.kotlin"
    override val version: String = "2.3.20"

    object ComposeCompilerPlugin : KotlinLibrary() {
        override val group: String = "org.jetbrains.kotlin.plugin.compose"
        override val name: String = "gradle.plugin"
    }

    object GradlePlugin : KotlinLibrary() {
        override val name: String = "kotlin-gradle-plugin"
    }

    object Stdlib : KotlinLibrary() {
        override val name: String = "kotlin-stdlib"

        val languageVersion: String
            get() {
                val regex = "^(0|[1-9]\\d*)\\.(0|[1-9]\\d*)\\.(0|[1-9]\\d*)$".toRegex()
                val matchResult = regex.find(version) ?: return ""
                val (major, minor, _) = matchResult.destructured
                return "$major.$minor"
            }

        const val isProgressiveMode: Boolean = true
    }

    object Test : KotlinLibrary() {
        override val name: String = "kotlin-test"
    }

    object MetadataJvm : KotlinLibrary() {
        override val name: String = "kotlin-metadata-jvm"
    }
}
