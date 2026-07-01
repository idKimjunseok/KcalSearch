import com.black.gradle.lib.android.AndroidLibrary
import com.black.gradle.lib.etc.EtcLibrary
import com.black.gradle.lib.google.GoogleLibrary
import com.black.gradle.lib.junit.JUnitLibrary
import com.black.gradle.version.AndroidSdkVersion
import com.black.gradle.version.JdkVersion
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension
import java.util.Properties

plugins {
    id("com.android.application")
    kotlin("android")
    id("com.google.dagger.hilt.android")
    id("com.google.devtools.ksp")
    alias(libs.plugins.compose.compiler)
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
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
        versionCode = 5
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
        buildConfigField("String", "apiKey", "\"${properties.getProperty("apiKey")}\"")
        buildConfigField("String", "mcpApiKey", "\"${properties.getProperty("mcpApiKey")}\"")
    }

    signingConfigs {
        create("release") {
            storeFile = rootProject.file(properties.getProperty("releaseStoreFile"))
            storePassword = properties.getProperty("releaseStorePassword")
            keyAlias = properties.getProperty("releaseKeyAlias")
            keyPassword = properties.getProperty("releaseKeyPassword")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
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
}

configurations.all {
    exclude(group = "com.intellij", module = "annotations")
}

dependencies {

    coreLibraryDesugaring(AndroidLibrary.DesugarJdkLibs.notation)

    implementation(project(":kcalSearch-ui"))
    implementation(project(":kcalSearch-data"))
    implementation(project(":retrofit"))

    implementation(AndroidLibrary.Hilt.Work.notation)
    implementation(AndroidLibrary.Hilt.NavigationCompose.notation)
    implementation(AndroidLibrary.Hilt.Compiler.notation)
    implementation(AndroidLibrary.Work.RuntimeKtx.notation)
    implementation(GoogleLibrary.Dagger.HiltAndroid.notation)

    ksp(GoogleLibrary.Dagger.HiltAndroidCompiler.notation)

    implementation(AndroidLibrary.Activity.ActivityCompose.notation)
    implementation(AndroidLibrary.Core.Ktx.notation)
    implementation(AndroidLibrary.ComposeUi.Ui.notation)
    implementation(AndroidLibrary.ComposeMaterial3.Material3.notation)
    implementation(AndroidLibrary.ComposeRuntime.notation)
    implementation(AndroidLibrary.ComposeFoundation.notation)
    implementation(AndroidLibrary.Camera.Core.notation)
    implementation(AndroidLibrary.Camera.View.notation)
    implementation(AndroidLibrary.Lifecycle.LifecycleRuntimeCompose.notation)
    implementation(AndroidLibrary.Lifecycle.LifecycleViewModelKtx.notation)
    implementation(AndroidLibrary.Lifecycle.LifecycleViewmodelCompose.notation)
    implementation(JUnitLibrary.JUnit.notation)
    implementation(EtcLibrary.Timber.notation)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.ai)
    implementation(libs.firebase.crashlytics)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

extensions.getByType<KotlinAndroidProjectExtension>().apply {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

val vName = android.defaultConfig.versionName
val vCode = android.defaultConfig.versionCode

android.applicationVariants.all {
    if (buildType.name == "release") {
        outputs.all {
            (this as com.android.build.gradle.internal.api.BaseVariantOutputImpl)
                .outputFileName = "kcalSearch_${vName}_${vCode}.apk"
        }
    }
}

afterEvaluate {
    tasks.named("bundleRelease") {
        doLast {
            val outputDir = layout.buildDirectory.dir("outputs/bundle/release").get().asFile
            File(outputDir, "app-release.aab")
                .renameTo(File(outputDir, "kcalSearch_${vName}_${vCode}.aab"))
        }
    }
}
