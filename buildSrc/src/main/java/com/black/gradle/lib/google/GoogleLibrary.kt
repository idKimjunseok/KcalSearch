package com.black.gradle.lib.google

import com.black.gradle.lib.core.Library

sealed class GoogleLibrary : Library() {
    object AutoFactory : GoogleLibrary() {
        override val group: String = "com.google.auto.factory"
        override val name: String = "auto-factory"
        override val version: String = "1.0"
    }

    sealed class Dagger : GoogleLibrary() {
        override val group: String = "com.google.dagger"
        override val version: String = "2.59.2"

        object HiltAndroid : Dagger() {
            override val name: String = "hilt-android"
        }

        object HiltAndroidGradlePlugin : Dagger() {
            override val name: String = "hilt-android-gradle-plugin"
        }

        object HiltAndroidCompiler : Dagger() {
            override val name: String = "hilt-android-compiler"
        }

        object HiltAndroidTesting : Dagger() {
            override val name: String = "hilt-android-testing"
        }

    }


    object GoogleServices : GoogleLibrary() {
        override val group: String = "com.google.gms"
        override val name: String = "google-services"
        override val version: String = "4.4.4"
    }

    object Gson : GoogleLibrary() {
        override val group: String = "com.google.code.gson"
        override val name: String = "gson"
        override val version: String = "2.10.1"
    }

    sealed class Firebase : GoogleLibrary() {
        override val group: String = "com.google.firebase"

        object AnalyticsKtx : Firebase() {
            override val name: String = "firebase-analytics-ktx"
            override val version: String = "21.3.0"
        }

        object AuthKtx : Firebase() {
            override val name: String = "firebase-auth-ktx"
            override val version: String = "22.1.1"
        }

        object CrashlyticsGradle : Firebase() {
            override val name: String = "firebase-crashlytics-gradle"
            override val version: String = "3.0.7"
        }

        object CrashlyticsKtx : Firebase() {
            override val name: String = "firebase-crashlytics-ktx"
            override val version: String = "18.4.1"
        }

        object ConfigKtx : Firebase() {
            override val name: String = "firebase-config-ktx"
            override val version: String = "21.4.1"
        }

        object DynamicLinksKtx : Firebase() {
            override val name: String = "firebase-dynamic-links-ktx"
            override val version: String = "21.1.0"
        }

        object FirestoreKtx : Firebase() {
            override val name: String = "firebase-firestore-ktx"
            override val version: String = "24.7.1"
        }

        object MessagingKtx : Firebase() {
            override val name: String = "firebase-messaging-ktx"
            override val version: String = "23.2.1"
        }

        object PerfPlugin : Firebase() {
            override val name: String = "perf-plugin"
            override val version: String = "1.4.2"
        }

        object PerfKtx : Firebase() {
            override val name: String = "firebase-perf-ktx"
            override val version: String = "20.4.1"
        }
    }

    object KspGradlePlugin : GoogleLibrary() {
        override val group: String = "com.google.devtools.ksp"
        override val name: String = "symbol-processing-gradle-plugin"
        override val version: String = "2.3.8"
    }

    object Recaptcha : GoogleLibrary() {
        override val group: String = "com.google.android.recaptcha"
        override val name: String = "recaptcha"
        override val version: String = "18.4.0"
    }

    sealed class GoogleAi : GoogleLibrary() {
        override val group: String = "com.google.ai.client.generativeai"

        object Generativeai : GoogleAi() {
            override val name: String = "generativeai"
            override val version: String = "0.9.0"
        }
    }
}
