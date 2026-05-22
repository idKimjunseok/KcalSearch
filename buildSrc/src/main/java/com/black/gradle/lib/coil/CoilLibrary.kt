package com.black.gradle.lib.coil

import com.black.gradle.lib.core.Library

sealed class CoilLibrary : Library() {
    override val group: String = "io.coil-kt"
    override val version: String = "2.5.0"

    object CoilCompose : CoilLibrary() {
        override val name: String = "coil-compose"
    }

    object CoilGif : CoilLibrary() {
        override val name: String = "coil-gif"
    }
}
