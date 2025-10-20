import com.black.gradle.lib.android.AndroidLibrary
import com.black.gradle.lib.google.GoogleLibrary
import com.black.gradle.lib.java.JavaLibrary
import com.black.gradle.lib.kotlin.KotlinLibrary
import com.black.gradle.lib.squareup.OkHttpLibrary
import com.black.gradle.lib.squareup.RetrofitLibrary
import com.black.gradle.version.AndroidSdkVersion
import com.black.gradle.version.JdkVersion
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin(module = "android")
    id("com.android.library")
    kotlin(module = "kapt")
}

android {
    namespace = "com.black.retrofit"
    compileSdk = 36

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
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    coreLibraryDesugaring(AndroidLibrary.DesugarJdkLibs.notation)

    implementation(project(path = ":gson"))
    implementation(project(path = ":api-call-adapter"))

    implementation(AndroidLibrary.Annotation.notation)
    implementation(GoogleLibrary.Dagger.HiltAndroid.notation)
    implementation(GoogleLibrary.Gson.notation)
    implementation(JavaLibrary.Inject.notation)

    implementation(JavaLibrary.Inject.notation)
    implementation(OkHttpLibrary.LoggingInterceptor.notation)
    implementation(OkHttpLibrary.OkHttp.notation)
    implementation(RetrofitLibrary.ConverterGson.notation)
    implementation(RetrofitLibrary.Retrofit.notation)

    kapt(GoogleLibrary.Dagger.HiltAndroidCompiler.notation)
}

tasks.withType<KotlinCompile>().configureEach {
    kotlinOptions.jvmTarget = JdkVersion.JVM_TARGET
}
