package com.black.gradle.version

import org.gradle.api.JavaVersion

object JdkVersion {
    private val JAVA_VERSION: JavaVersion = JavaVersion.VERSION_11

    val SOURCE_COMPAT: JavaVersion = JAVA_VERSION
    val TARGET_COMPAT: JavaVersion = JAVA_VERSION
    val JVM_TARGET: String = JAVA_VERSION.toString()
}
