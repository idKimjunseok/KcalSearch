import com.black.gradle.lib.android.AndroidLibrary
import com.black.gradle.lib.google.GoogleLibrary
import com.black.gradle.lib.kotlin.KotlinLibrary
import com.black.gradle.version.AndroidSdkVersion
import com.black.gradle.version.JdkVersion
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("android")
    id("com.android.library")
    id("com.google.dagger.hilt.android")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.black.kcalsearch.database"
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

    kotlin {
        jvmToolchain(17)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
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
                "proguard-rules.pro",
            )
        }
    }
}

dependencies {
    coreLibraryDesugaring(AndroidLibrary.DesugarJdkLibs.notation)

    // Room
    implementation(AndroidLibrary.Room.RoomRuntime.notation)
    implementation(AndroidLibrary.Room.RoomKtx.notation)
    ksp(AndroidLibrary.Room.RoomCompiler.notation)

    // Hilt
    implementation(GoogleLibrary.Dagger.HiltAndroid.notation)
    ksp(GoogleLibrary.Dagger.HiltAndroidCompiler.notation)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
