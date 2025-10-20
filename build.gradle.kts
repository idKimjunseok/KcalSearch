//// Top-level build file where you can add configuration options common to all sub-projects/modules.
//plugins {
//    alias(libs.plugins.android.application) apply false
//    alias(libs.plugins.jetbrains.kotlin.android) apply false
//    alias(libs.plugins.google.android.libraries.mapsplatform.secrets.gradle.plugin) apply false
//}

buildscript {
    repositories {
        google()
        mavenCentral()
    }

    dependencies {
//        classpath(libs.kotlin.gradle.plugin)
        val plugins = setOf(
            com.black.gradle.lib.android.AndroidLibrary.BuildGradle,
            com.black.gradle.lib.android.AndroidLibrary.Navigation.SafeArgsGradlePlugin,
            com.black.gradle.lib.android.AndroidLibrary.PlayServices.OssLicensesPlugin,
            com.black.gradle.lib.google.GoogleLibrary.Dagger.HiltAndroidGradlePlugin,
            com.black.gradle.lib.google.GoogleLibrary.GoogleServices,
            com.black.gradle.lib.google.GoogleLibrary.KspGradlePlugin,
            com.black.gradle.lib.kotlin.KotlinLibrary.GradlePlugin
        )
        plugins.forEach { plugin -> classpath(plugin.notation) }
    }
}
