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
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin(module = "android")
    id("com.android.library")
}

android {
    namespace = "com.black.api.call.adapter"
    compileSdk = AndroidSdkVersion.COMPILE

    defaultConfig {
        minSdk = AndroidSdkVersion.MIN
        targetSdk = AndroidSdkVersion.TARGET

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JdkVersion.SOURCE_COMPAT
        targetCompatibility = JdkVersion.TARGET_COMPAT
    }

    kotlin {
        sourceSets.all {
            languageSettings.apply {
                languageVersion = KotlinLibrary.Stdlib.languageVersion
                progressiveMode = KotlinLibrary.Stdlib.isProgressiveMode
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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

tasks.withType<KotlinCompile>().configureEach {
    kotlinOptions.jvmTarget = JdkVersion.JVM_TARGET
}
