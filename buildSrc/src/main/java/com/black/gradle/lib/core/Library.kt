package com.black.gradle.lib.core

abstract class Library {
    abstract val group: String
    abstract val name: String
    abstract val version: String

    val notation: String
        get() = "$group:$name:$version"
}
