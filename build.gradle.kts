buildscript {
    repositories {
        google()
        mavenCentral()
    }

    dependencies {
        val plugins =
            setOf(
                com.black.gradle.lib.android.AndroidLibrary.Navigation.SafeArgsGradlePlugin,
                com.black.gradle.lib.android.AndroidLibrary.PlayServices.OssLicensesPlugin,
                com.black.gradle.lib.google.GoogleLibrary.Dagger.HiltAndroidGradlePlugin,
                com.black.gradle.lib.google.GoogleLibrary.GoogleServices,
            )
        plugins.forEach { plugin -> classpath(plugin.notation) }
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.jetbrains.kotlin.android) apply false
    alias(libs.plugins.compose.compiler) apply false
}
