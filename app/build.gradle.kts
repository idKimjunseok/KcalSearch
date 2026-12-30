import com.android.build.gradle.api.BaseVariantOutput
import com.black.gradle.lib.android.AndroidLibrary
import com.black.gradle.lib.etc.EtcLibrary
import com.black.gradle.lib.google.GoogleLibrary
import com.black.gradle.lib.junit.JUnitLibrary
import com.black.gradle.version.AndroidSdkVersion
import com.black.gradle.version.JdkVersion
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension
import java.text.SimpleDateFormat
import java.util.Date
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
        versionCode = 14
        versionName = "1.2.0"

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

    applicationVariants.all {
        val variant = this
        val formattedDate = SimpleDateFormat("MM_dd_HH:mm").format(Date())
        val appName = "KcalSearch"

        outputs.all {
            // BaseVariantOutput으로 명시적 캐스팅을 해야만 outputFileName 속성에 접근 가능합니다.
            val output = (this as com.android.build.gradle.internal.api.BaseVariantOutputImpl)
            output.outputFileName = "${appName}_${variant.name}_${variant.versionName}(${variant.versionCode})_$formattedDate.apk"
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
    implementation(libs.firebase.messaging)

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

// 2. AAB 이름 변경 (Task 후처리 방식)
// AAB는 공식 API에서 파일명 속성을 제공하지 않으므로 Bundle Task가 끝난 후 이름을 직접 변경(rename)합니다.
tasks.configureEach {
    // Task 이름이 'sign'으로 시작하고 'Bundle'로 끝나는지 확인 (예: signReleaseBundle)
    if (name.startsWith("sign") && name.endsWith("Bundle")) {
        doLast {
            val formattedDate = SimpleDateFormat("MM_dd_HH:mm").format(Date())
            val appName = "KcalSearch"
            val vName = android.defaultConfig.versionName
            val vCode = android.defaultConfig.versionCode

            outputs.files.forEach { file ->
                // 생성된 결과물 중 .aab 확장자를 가진 파일만 탐색
                val aabFile = file.walkTopDown().find { it.extension == "aab" }
                if (aabFile != null) {
                    // Task 이름에서 variant 유추 (signReleaseBundle -> release)
                    val variantName =
                        name
                            .removePrefix("sign")
                            .removeSuffix("Bundle")
                            .replaceFirstChar { it.lowercase() }

                    // 새 파일명 지정 및 변경
                    val newFileName = "${appName}_${vName}_${vCode}_${variantName}_$formattedDate.aab"
                    val newFile = file("${aabFile.parent}/$newFileName")
                    aabFile.copyTo(newFile, overwrite = true)
                }
            }
        }
    }
}
