import com.black.gradle.lib.android.AndroidLibrary
import com.black.gradle.lib.google.GoogleLibrary
import com.black.gradle.lib.junit.JUnitLibrary
import com.black.gradle.lib.kotlin.KotlinLibrary
import com.black.gradle.lib.mockito.MockitoLibrary
import com.black.gradle.lib.robolectric.RobolectricLibrary
import com.black.gradle.lib.squareup.RetrofitLibrary
import com.black.gradle.version.AndroidSdkVersion
import com.black.gradle.version.JdkVersion
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin(module = "android")
    id("com.android.library")
    id("com.google.dagger.hilt.android")
    kotlin(module = "kapt")
}

android {
    namespace = "com.black.common.error"
    compileSdk = 34

    defaultConfig {
        minSdk = AndroidSdkVersion.MIN

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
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

    kapt {
        correctErrorTypes = true

        javacOptions {
            option(name = "-Xmaxerrs", value = 1_000)
        }

        arguments {
            arg(name = "dagger.experimentalDaggerErrorMessages", values = arrayOf("enabled"))
        }
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

dependencies {
    coreLibraryDesugaring(AndroidLibrary.DesugarJdkLibs.notation)

    implementation(GoogleLibrary.Dagger.HiltAndroid.notation)

    kapt(GoogleLibrary.Dagger.HiltAndroidCompiler.notation)

    testImplementation(JUnitLibrary.JUnit.notation)
    testImplementation(KotlinLibrary.Test.notation)
    testImplementation(MockitoLibrary.Inline.notation)
    testImplementation(MockitoLibrary.Kotlin.notation)
    testImplementation(RetrofitLibrary.ConverterGson.notation)
    testImplementation(RobolectricLibrary.Robolectric.notation)
}
tasks.withType<KotlinCompile>().configureEach {
    kotlinOptions.jvmTarget = JdkVersion.JVM_TARGET
}
