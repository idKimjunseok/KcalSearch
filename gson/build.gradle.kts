import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import com.black.gradle.lib.google.GoogleLibrary
import com.black.gradle.lib.kotlin.KotlinLibrary
import com.black.gradle.version.JdkVersion

plugins {
    kotlin(module = "jvm")
}

java {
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

dependencies {
    implementation(KotlinLibrary.Stdlib.notation)
    implementation(GoogleLibrary.Gson.notation)
}

tasks.withType<KotlinCompile>().configureEach {
    kotlinOptions.jvmTarget = JdkVersion.JVM_TARGET
}
