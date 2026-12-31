import com.black.gradle.lib.google.GoogleLibrary
import com.black.gradle.lib.android.AndroidLibrary
import com.black.gradle.lib.kotlin.CoroutinesLibrary
import com.black.gradle.lib.kotlin.KotlinLibrary
import com.black.gradle.lib.mockito.MockitoLibrary
import com.black.gradle.lib.robolectric.RobolectricLibrary
import com.black.gradle.lib.squareup.RetrofitLibrary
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
    namespace = "com.black.kcalsearch.data"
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

    // Robolectric needs merged resources to run on SDK 29+.
    testOptions.unitTests.isIncludeAndroidResources = true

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

    implementation(project(":retrofit"))
    implementation(project(":api-call-adapter"))
    implementation(project(":kcalSearch-domain"))
    implementation(project(":kcalSearch-database"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.exifinterface)
    implementation(libs.material)
    implementation(GoogleLibrary.Gson.notation)
    implementation(RetrofitLibrary.Retrofit.notation)
    implementation(RetrofitLibrary.ConverterGson.notation)
    implementation(GoogleLibrary.Dagger.HiltAndroid.notation)
    ksp(GoogleLibrary.Dagger.HiltAndroidCompiler.notation)
    implementation(AndroidLibrary.DataStore.notation)

    testImplementation(libs.junit)
    testImplementation(MockitoLibrary.Inline.notation)
    testImplementation(MockitoLibrary.Kotlin.notation)
    testImplementation(CoroutinesLibrary.Test.notation)
    testImplementation(RobolectricLibrary.Robolectric.notation)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
