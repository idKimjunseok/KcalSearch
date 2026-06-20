import com.black.gradle.lib.java.JavaLibrary
import com.black.gradle.lib.kotlin.CoroutinesLibrary
import com.black.gradle.lib.kotlin.KotlinLibrary
import com.black.gradle.lib.mockito.MockitoLibrary
import com.black.gradle.version.JdkVersion
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("android")
    id("com.android.library")
}

android {
    namespace = "com.black.kcalsearch.domain"
    compileSdk = 35

    defaultConfig {
        minSdk = 24
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JdkVersion.SOURCE_COMPAT
        targetCompatibility = JdkVersion.TARGET_COMPAT
    }

    kotlin {
        jvmToolchain(17)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }
}

dependencies {
    implementation(JavaLibrary.Inject.notation)
    implementation(CoroutinesLibrary.Core.notation)
    testImplementation(libs.junit)
    testImplementation(MockitoLibrary.Kotlin.notation)
    testImplementation(CoroutinesLibrary.Test.notation)
}
