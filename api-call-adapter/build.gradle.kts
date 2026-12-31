import com.black.gradle.lib.android.AndroidLibrary
import com.black.gradle.lib.etc.EtcLibrary
import com.black.gradle.lib.google.GoogleLibrary
import com.black.gradle.lib.junit.JUnitLibrary
import com.black.gradle.lib.kotlin.KotlinLibrary
import com.black.gradle.lib.mockito.MockitoLibrary
import com.black.gradle.lib.robolectric.RobolectricLibrary
import com.black.gradle.lib.squareup.OkHttpLibrary
import com.black.gradle.lib.squareup.RetrofitLibrary
import com.black.gradle.version.AndroidSdkVersion
import com.black.gradle.version.JdkVersion
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.library")
    kotlin("android")
}

android {
    namespace = "com.black.api.call.adapter"
    compileSdk = AndroidSdkVersion.COMPILE

    defaultConfig {
        minSdk = AndroidSdkVersion.MIN

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JdkVersion.SOURCE_COMPAT
        targetCompatibility = JdkVersion.TARGET_COMPAT
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.fromTarget(JdkVersion.JVM_TARGET))
    }
    sourceSets.all {
        languageSettings.apply {
            languageVersion = KotlinLibrary.Stdlib.languageVersion
            progressiveMode = KotlinLibrary.Stdlib.isProgressiveMode
        }
    }
}

dependencies {
    coreLibraryDesugaring(AndroidLibrary.DesugarJdkLibs.notation)

    implementation(project(path = ":common-error"))

    implementation(AndroidLibrary.Annotation.notation)
    implementation(EtcLibrary.Timber.notation)
    implementation(GoogleLibrary.Gson.notation)
    implementation(RetrofitLibrary.AdapterRxJava2.notation)
    implementation(OkHttpLibrary.OkHttp.notation)
    implementation(RetrofitLibrary.Retrofit.notation)

    testImplementation(JUnitLibrary.JUnit.notation)
    testImplementation(KotlinLibrary.Test.notation)
    testImplementation(MockitoLibrary.Inline.notation)
    testImplementation(MockitoLibrary.Kotlin.notation)
    testImplementation(RobolectricLibrary.Robolectric.notation)
}
