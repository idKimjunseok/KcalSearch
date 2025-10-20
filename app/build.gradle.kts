import com.black.gradle.lib.android.AndroidLibrary
import com.black.gradle.lib.google.GoogleLibrary
import com.black.gradle.lib.junit.JUnitLibrary
import com.black.gradle.version.JdkVersion
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin(module = "android")
    id("com.android.application")
    id("com.google.dagger.hilt.android")
    kotlin(module = "kapt")
    id ("com.google.relay") version "0.3.12"
}

android {
    namespace = "com.black.kcalsearch"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.black.kcalsearch"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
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
    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.3"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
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
}

dependencies {

    coreLibraryDesugaring(AndroidLibrary.DesugarJdkLibs.notation)

    implementation(AndroidLibrary.Hilt.Work.notation)
    implementation(AndroidLibrary.Work.RuntimeKtx.notation)
    implementation(GoogleLibrary.Dagger.HiltAndroid.notation)

    kapt(GoogleLibrary.Dagger.HiltAndroidCompiler.notation)

    implementation(AndroidLibrary.Core.Ktx.notation)
    implementation(AndroidLibrary.Lifecycle.LifecycleRuntimeCompose.notation)
    implementation(AndroidLibrary.Lifecycle.LifecycleViewModelKtx.notation)
    implementation(AndroidLibrary.Activity.ActivityCompose.notation)
    implementation(AndroidLibrary.ComposeUi.notation)
    implementation(AndroidLibrary.ComposeMaterial3.Material3.notation)
    implementation(GoogleLibrary.GoogleAi.Generativeai.notation)
    implementation(JUnitLibrary.JUnit.notation)


//    implementation(libs.androidx.core.ktx)
//    implementation(libs.androidx.lifecycle.runtime.ktx)
//    implementation(libs.androidx.lifecycle.viewmodel.compose)
//    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
//    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
//    implementation(libs.androidx.material3)
//    implementation(libs.generativeai)
//    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

tasks.withType<KotlinCompile>().configureEach {
    kotlinOptions.jvmTarget = JdkVersion.JVM_TARGET
}
