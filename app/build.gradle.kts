import com.black.gradle.lib.android.AndroidLibrary
import com.black.gradle.lib.google.GoogleLibrary
import com.black.gradle.lib.junit.JUnitLibrary
import com.black.gradle.version.AndroidSdkVersion
import com.black.gradle.version.JdkVersion
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension
import java.util.Properties

plugins {
    id("com.android.application")
    kotlin("android") // Use this standard declaration for the Kotlin Android plugin
    id("com.google.dagger.hilt.android")
    kotlin("kapt")
    id("com.google.relay") version "0.3.12"
    alias(libs.plugins.compose.compiler)
    id("com.google.gms.google-services")
}

// Properties 객체 생성
val properties = Properties()
// 최상위 프로젝트의 local.properties 파일 로드
properties.load(project.rootProject.file("local.properties").inputStream())


android {
    namespace = "com.black.kcalsearch"
    compileSdk = AndroidSdkVersion.COMPILE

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
        buildConfigField("String", "apiKey", "\"${properties.getProperty("apiKey")}\"")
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
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }
    composeCompiler {
        enableStrongSkippingMode = true
        includeSourceInformation = true
        // composeCompiler 블록내의 설정들은 하단 Reference를 참고해보세요
        // Compose compiler -> Compose compiler options dsl
    }
    buildFeatures {
        compose = true
        buildConfig = true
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

    implementation(project(path = ":camera"))

    implementation(AndroidLibrary.Hilt.Work.notation)
    implementation(AndroidLibrary.Work.RuntimeKtx.notation)
    implementation(GoogleLibrary.Dagger.HiltAndroid.notation)

    kapt(GoogleLibrary.Dagger.HiltAndroidCompiler.notation)

    implementation(AndroidLibrary.Activity.ActivityCompose.notation)
    implementation(AndroidLibrary.Core.Ktx.notation)
    implementation(AndroidLibrary.ComposeUi.notation)
    implementation(AndroidLibrary.ComposeMaterial3.Material3.notation)
    implementation(AndroidLibrary.ComposeRuntime.notation)
    implementation(AndroidLibrary.ComposeFoundation.notation)
    implementation(AndroidLibrary.Camera.Core.notation)
    implementation(AndroidLibrary.Camera.View.notation)
//    implementation(GoogleLibrary.GoogleAi.Generativeai.notation)
    implementation(AndroidLibrary.Lifecycle.LifecycleRuntimeCompose.notation)
    implementation(AndroidLibrary.Lifecycle.LifecycleViewModelKtx.notation)
    implementation(AndroidLibrary.Lifecycle.LifecycleViewmodelCompose.notation)
    implementation(JUnitLibrary.JUnit.notation)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.ai)


//    implementation(libs.androidx.core.ktx)
//    implementation(libs.androidx.lifecycle.runtime.ktx)
//    implementation(libs.androidx.lifecycle.viewmodel.compose)
//    implementation(libs.androidx.activity.compose)
//    implementation(platform(libs.androidx.compose.bom))
//    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
//    implementation(libs.androidx.material3)
//    implementation(libs.generativeai)
//    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
//    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

extensions.getByType<KotlinAndroidProjectExtension>().apply {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}
