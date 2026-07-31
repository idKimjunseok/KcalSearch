import com.black.gradle.lib.android.AndroidLibrary
import com.black.gradle.lib.coil.CoilLibrary
import com.black.gradle.lib.etc.EtcLibrary
import com.black.gradle.lib.google.GoogleLibrary
import com.black.gradle.lib.java.JavaLibrary
import com.black.gradle.lib.junit.JUnitLibrary
import com.black.gradle.lib.kotlin.CoroutinesLibrary
import com.black.gradle.lib.kotlin.KotlinLibrary
import com.black.gradle.lib.mockk.MockkLibrary
import com.black.gradle.version.AndroidSdkVersion
import com.black.gradle.version.JdkVersion
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin(module = "android")
    id("com.android.library")
    id("com.google.dagger.hilt.android")
    id("com.google.devtools.ksp")
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.black.kcalsearch.ui"
    compileSdk = AndroidSdkVersion.COMPILE

    defaultConfig {
        minSdk = AndroidSdkVersion.MIN
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
        multiDexEnabled = true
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
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    viewBinding {
        enable = true
    }

    buildFeatures {
        viewBinding = true
        compose = true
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

    implementation(project(":kcalSearch-domain"))
    implementation(project(":kcalSearch-resources"))
    implementation(project(":camera"))
    implementation(project(":common-error"))

    implementation(AndroidLibrary.Annotation.notation)
    implementation(AndroidLibrary.AppCompat.notation)
    implementation(AndroidLibrary.Activity.ActivityCompose.notation)
    implementation(AndroidLibrary.ConstraintLayout.notation)
    implementation(AndroidLibrary.Material.notation)
    implementation(AndroidLibrary.Navigation.FragmentKtx.notation)
    implementation(AndroidLibrary.Navigation.UiKtx.notation)
    implementation(AndroidLibrary.Paging.Compose.notation)
    implementation(AndroidLibrary.Paging.RuntimeKtx.notation)
    implementation(AndroidLibrary.RecyclerView.notation)
    implementation(AndroidLibrary.SwipeRefreshLayout.notation)
    implementation(AndroidLibrary.Work.RuntimeKtx.notation)
    implementation(AndroidLibrary.Hilt.NavigationCompose.notation)
    implementation(EtcLibrary.Timber.notation)
    implementation(GoogleLibrary.AutoFactory.notation)
    implementation(GoogleLibrary.Dagger.HiltAndroid.notation)
    implementation(JavaLibrary.Inject.notation)

    // Compose 성능 — Stable 컬렉션 (CLAUDE.md Section 7)
    implementation("org.jetbrains.kotlinx:kotlinx-collections-immutable:0.3.7")

    // Coil for image loading
    implementation(CoilLibrary.CoilCompose.notation)

    // Firebase Cloud Messaging (오후 2시 리마인더 등 원격 푸시 알림 수신)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)

    ksp(GoogleLibrary.Dagger.HiltAndroidCompiler.notation)

    implementation(AndroidLibrary.Core.Ktx.notation)
    implementation(AndroidLibrary.ComposeUi.Ui.notation)
    implementation(AndroidLibrary.ComposeMaterial3.Material3.notation)
    implementation(AndroidLibrary.ComposeRuntime.notation)
    implementation(AndroidLibrary.ComposeFoundation.notation)
    implementation(AndroidLibrary.Camera.Core.notation)
    implementation(AndroidLibrary.Camera.View.notation)
    implementation(AndroidLibrary.PlayServices.Ads.notation)
    implementation(AndroidLibrary.Navigation.Compose.notation)
    implementation(AndroidLibrary.Lifecycle.LifecycleRuntimeCompose.notation)
    implementation(AndroidLibrary.Lifecycle.LifecycleViewModelKtx.notation)
    implementation(AndroidLibrary.Lifecycle.LifecycleViewmodelCompose.notation)
    implementation(JUnitLibrary.JUnit.notation)

    implementation(AndroidLibrary.ComposeUi.UiGraphics.notation)
    implementation(AndroidLibrary.ComposeUi.UiToolingPreview.notation)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(AndroidLibrary.ComposeUi.UiTestJunit4.notation)
    androidTestImplementation(GoogleLibrary.Dagger.HiltAndroidTesting.notation)
    debugImplementation(AndroidLibrary.ComposeUi.UiTooling.notation)
    debugImplementation(AndroidLibrary.ComposeUi.UiTestManifest.notation)

    testImplementation(MockkLibrary.Mockk.notation)
    testImplementation("com.google.truth:truth:1.1.3")
    testImplementation("r:javafaker:1.0.2")

    androidTestImplementation("androidx.test:runner:1.5.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("com.google.truth:truth:1.1.3")
    testImplementation(CoroutinesLibrary.Test.notation)
    testImplementation(EtcLibrary.Turbine.notation)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
