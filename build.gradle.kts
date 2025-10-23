buildscript {
    repositories {
        google()
        mavenCentral()
    }

    dependencies {
//        classpath(libs.kotlin.gradle.plugin)
        classpath(libs.plugins.jetbrains.kotlin.android)
        val plugins = setOf(
            com.black.gradle.lib.android.AndroidLibrary.BuildGradle,
            com.black.gradle.lib.android.AndroidLibrary.Navigation.SafeArgsGradlePlugin,
            com.black.gradle.lib.android.AndroidLibrary.PlayServices.OssLicensesPlugin,
            com.black.gradle.lib.google.GoogleLibrary.Dagger.HiltAndroidGradlePlugin,
            com.black.gradle.lib.google.GoogleLibrary.GoogleServices,
            com.black.gradle.lib.google.GoogleLibrary.KspGradlePlugin,
            com.black.gradle.lib.kotlin.KotlinLibrary.GradlePlugin,
            com.black.gradle.lib.kotlin.KotlinLibrary.ComposeCompilerPlugin
        )
        plugins.forEach { plugin -> classpath(plugin.notation) }
    }
}
