buildscript {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }

    dependencies {
        classpath(libs.kotlin.gradle.plugin)
        val plugins = setOf(
            com.black.gradle.lib.android.AndroidLibrary.BuildGradle,
            com.black.gradle.lib.android.AndroidLibrary.Navigation.SafeArgsGradlePlugin,
            com.black.gradle.lib.android.AndroidLibrary.PlayServices.OssLicensesPlugin,
            com.black.gradle.lib.google.GoogleLibrary.Dagger.HiltAndroidGradlePlugin,
            com.black.gradle.lib.google.GoogleLibrary.GoogleServices,
            com.black.gradle.lib.google.GoogleLibrary.Firebase.CrashlyticsGradle,
            com.black.gradle.lib.google.GoogleLibrary.KspGradlePlugin,
            com.black.gradle.lib.kotlin.KotlinLibrary.GradlePlugin
        )
        plugins.forEach { plugin -> classpath(plugin.notation) }
    }
}
plugins {
    alias(libs.plugins.android.library) apply false
}
