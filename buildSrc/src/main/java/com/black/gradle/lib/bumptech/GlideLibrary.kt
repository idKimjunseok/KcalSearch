package com.black.gradle.lib.bumptech

import com.black.gradle.lib.core.Library

sealed class GlideLibrary : Library() {
    override val group: String = "com.github.bumptech.glide"
    override val version: String = "4.16.0"

    object Glide : GlideLibrary() {
        override val name: String = "glide"
    }

    object Okhttp3Integration : GlideLibrary() {
        override val name: String = "okhttp3-integration"
    }

    object Ksp : GlideLibrary() {
        override val name: String = "ksp"
    }
}
