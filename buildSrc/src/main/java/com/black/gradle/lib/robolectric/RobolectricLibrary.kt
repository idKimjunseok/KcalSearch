package com.black.gradle.lib.robolectric

import com.black.gradle.lib.core.Library

sealed class RobolectricLibrary : Library() {
    object Robolectric : RobolectricLibrary() {
        override val group: String = "org.robolectric"
        override val name: String = "robolectric"
        override val version: String = "4.10.3"
    }
}
