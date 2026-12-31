package com.black.gradle.lib.android

import com.black.gradle.lib.core.Library

sealed class AndroidLibrary : Library() {
    sealed class Activity : AndroidLibrary() {
        override val group: String = "androidx.activity"
        override val version: String = "1.13.0"

        object ActivityKtx : Activity() {
            override val name: String = "activity-ktx"
        }

        object ActivityCompose : Activity() {
            override val name: String = "activity-compose"
        }
    }

    object Annotation : AndroidLibrary() {
        override val group: String = "androidx.annotation"
        override val name: String = "annotation"
        override val version: String = "1.8.1"
    }

    sealed class ArchCore : AndroidLibrary() {
        override val group: String = "androidx.arch.core"
        override val version: String = "2.2.0"

        object CoreRuntime : ArchCore() {
            override val name: String = "core-runtime"
        }

        object CoreCommon : ArchCore() {
            override val name: String = "core-common"
        }
    }

    object AppCompat : AndroidLibrary() {
        override val group: String = "androidx.appcompat"
        override val name: String = "appcompat"
        override val version: String = "1.7.1"
    }

    object BuildGradle : AndroidLibrary() {
        override val group: String = "com.android.tools.build"
        override val name: String = "gradle"
        override val version: String = "9.1.0"
    }

    sealed class Camera : AndroidLibrary() {
        override val group: String = "androidx.camera"
        override val version: String = "1.5.1"

        object Core : Camera() {
            override val name: String = "camera-core"
        }

        object Camera2 : Camera() {
            override val name: String = "camera-camera2"
        }

        object Lifecycle : Camera() {
            override val name: String = "camera-lifecycle"
        }

        object View : Camera() {
            override val name: String = "camera-view"
        }
    }

    object ComposeAnimation : AndroidLibrary() {
        override val group: String = "androidx.compose.animation"
        override val name: String = "animation"
        override val version: String = "1.8.1"
    }

    object ComposeCompiler : AndroidLibrary() {
        override val group: String = "androidx.compose.compiler"
        override val name: String = "compiler-hosted"
        override val version: String = "1.5.15"
    }

    sealed class ComposeMaterial3 : AndroidLibrary() {
        override val group: String = "androidx.compose.material3"
        override val version: String = "1.4.0"

        object Material3 : ComposeMaterial3() {
            override val name: String = "material3"
        }

        object Window : ComposeMaterial3() {
            override val name: String = "material3-window-size-class"
        }

        object Adaptive : ComposeMaterial3() {
            override val name: String = "material3-adaptive-navigation-suite"
        }
    }

    object ComposeRuntime : AndroidLibrary() {
        override val group: String = "androidx.compose.runtime"
        override val name: String = "runtime"
        override val version: String = "1.10.5"
    }

    sealed class ComposeUi : AndroidLibrary() {
        override val group: String = "androidx.compose.ui"
        override val version: String = "1.10.5"

        object Ui : ComposeUi() {
            override val name: String = "ui"
        }

        object UiGraphics : ComposeUi() {
            override val name: String = "ui-graphics"
        }

        object UiToolingPreview : ComposeUi() {
            override val name: String = "ui-tooling-preview"
        }

        object UiTooling : ComposeUi() {
            override val name: String = "ui-tooling"
        }

        object UiTestManifest : ComposeUi() {
            override val name: String = "ui-test-manifest"
        }

        object UiTestJunit4 : ComposeUi() {
            override val name: String = "ui-test-junit4"
        }
    }

    object ComposeFoundation : AndroidLibrary() {
        override val group: String = "androidx.compose.foundation"
        override val name: String = "foundation"
        override val version: String = "1.8.1"
    }

    object ConstraintLayout : AndroidLibrary() {
        override val group: String = "androidx.constraintlayout"
        override val name: String = "constraintlayout"
        override val version: String = "2.1.4"
    }

    sealed class Core : AndroidLibrary() {
        override val group: String = "androidx.core"

        object Ktx : Core() {
            override val name: String = "core-ktx"
            override val version: String = "1.18.0"
        }

        object SplashScreen : Core() {
            override val name: String = "core-splashscreen"
            override val version: String = "1.0.1"
        }
    }

    object DataStore : AndroidLibrary() {
        override val group: String = "androidx.datastore"
        override val name: String = "datastore-preferences"
        override val version: String = "1.0.0"
    }

    object DesugarJdkLibs : AndroidLibrary() {
        override val group: String = "com.android.tools"
        override val name: String = "desugar_jdk_libs"
        override val version: String = "2.0.3"
    }

    object DynamicAnimation : AndroidLibrary() {
        override val group: String = "androidx.dynamicanimation"
        override val name: String = "dynamicanimation-ktx"
        override val version: String = "1.0.0-alpha03"
    }

    sealed class ExoPlayer : AndroidLibrary() {
        override val group: String = "com.google.android.exoplayer"
        override val version: String = "2.11.8"

        object Core : ExoPlayer() {
            override val name: String = "exoplayer-core"
        }

        object Hls : ExoPlayer() {
            override val name: String = "exoplayer-hls"
        }

        object Ui : ExoPlayer() {
            override val name: String = "exoplayer-ui"
        }
    }

    object FragmentKtx : AndroidLibrary() {
        override val group: String = "androidx.fragment"
        override val name: String = "fragment-ktx"
        override val version: String = "1.6.1"
    }

    sealed class Hilt : AndroidLibrary() {
        override val group: String = "androidx.hilt"
        override val version: String = "1.3.0"

        object NavigationFragment : Hilt() {
            override val name: String = "hilt-navigation-fragment"
        }

        object NavigationCompose : Hilt() {
            override val name: String = "hilt-navigation-compose"
        }

        object Work : Hilt() {
            override val name: String = "hilt-work"
        }

        object Compiler : Hilt() {
            override val name: String = "hilt-compiler"
        }
    }

    sealed class Navigation : AndroidLibrary() {
        override val group: String = "androidx.navigation"
        override val version: String = "2.7.7"

        object FragmentKtx : Navigation() {
            override val name: String = "navigation-fragment-ktx"
        }

        object SafeArgsGradlePlugin : Navigation() {
            override val name: String = "navigation-safe-args-gradle-plugin"
        }

        object UiKtx : Navigation() {
            override val name: String = "navigation-ui-ktx"
        }

        object Compose : Navigation() {
            override val name: String = "navigation-compose"
        }
    }

    sealed class PlayCore : AndroidLibrary() {
        override val group: String = "com.google.android.play"

        object AppUpdateKtx : PlayCore() {
            override val name: String = "app-update-ktx"
            override val version: String = "2.1.0"
        }

        object Review : PlayCore() {
            override val name: String = "review-ktx"
            override val version: String = "2.0.1"
        }
    }

    object RecyclerView : AndroidLibrary() {
        override val group: String = "androidx.recyclerview"
        override val name: String = "recyclerview"
        override val version: String = "1.3.1"
    }

    sealed class Room : AndroidLibrary() {
        override val group: String = "androidx.room"
        override val version: String = "2.8.4"

        object RoomCompiler : Room() {
            override val name: String = "room-compiler"
        }

        object RoomKtx : Room() {
            override val name: String = "room-ktx"
        }

        object RoomRuntime : Room() {
            override val name: String = "room-runtime"
        }

        object RoomRxJava2 : Room() {
            override val name: String = "room-rxjava2"
        }

        object Paging3 : Room() {
            override val name: String = "room-paging"
        }
    }

    sealed class Lifecycle : AndroidLibrary() {
        override val group: String = "androidx.lifecycle"
        override val version: String = "2.10.0"

        object LifecycleCommonJava8 : Lifecycle() {
            override val name: String = "lifecycle-common-java8"
        }

        object LifecycleProcess : Lifecycle() {
            override val name: String = "lifecycle-process"
        }

        object LifecycleViewModelKtx : Lifecycle() {
            override val name: String = "lifecycle-viewmodel-ktx"
        }

        object LifecycleLiveDataKtx : Lifecycle() {
            override val name: String = "lifecycle-livedata-ktx"
        }

        object LifecycleViewModelSavedState : Lifecycle() {
            override val name: String = "lifecycle-viewmodel-savedstate"
        }

        object LifecycleReactiveStreamsKtx : Lifecycle() {
            override val name: String = "lifecycle-reactivestreams-ktx"
        }

        object LifecycleRuntimeCompose : Lifecycle() {
            override val name: String = "lifecycle-runtime-compose"
        }

        object LifecycleViewmodelCompose : Lifecycle() {
            override val name: String = "lifecycle-viewmodel-compose"
        }
    }

    object Material : AndroidLibrary() {
        override val group: String = "com.google.android.material"
        override val name: String = "material"
        override val version: String = "1.13.0"
    }

    sealed class Paging : AndroidLibrary() {
        override val group: String = "androidx.paging"
        override val version: String = "3.2.0"

        object Compose : Paging() {
            override val name: String = "paging-compose"
        }

        object RuntimeKtx : Paging() {
            override val name: String = "paging-runtime-ktx"
        }

        object RxJava2Ktx : Paging() {
            override val name: String = "paging-rxjava2-ktx"
        }
    }

    sealed class PlayServices : AndroidLibrary() {
        override val group: String = "com.google.android.gms"

        object Ads : PlayServices() {
            override val name: String = "play-services-ads"
            override val version: String = "25.3.0"
        }

        object Auth : PlayServices() {
            override val name: String = "play-services-auth"
            override val version: String = "20.6.0"
        }

        object ApiPhone : PlayServices() {
            override val name: String = "play-services-auth-api-phone"
            override val version: String = "18.0.1"
        }

        object OssLicenses : PlayServices() {
            override val name: String = "play-services-oss-licenses"
            override val version: String = "17.0.1"
        }

        object OssLicensesPlugin : PlayServices() {
            override val name: String = "oss-licenses-plugin"
            override val version: String = "0.10.6"
        }

        object Tasks : PlayServices() {
            override val name: String = "play-services-tasks"
            override val version: String = "18.0.2"
        }
    }

    object SwipeRefreshLayout : AndroidLibrary() {
        override val group: String = "androidx.swiperefreshlayout"
        override val name: String = "swiperefreshlayout"
        override val version: String = "1.1.0"
    }

    object ViewPager2 : AndroidLibrary() {
        override val group: String = "androidx.viewpager2"
        override val name: String = "viewpager2"
        override val version: String = "1.0.0"
    }

    sealed class Work : AndroidLibrary() {
        override val group: String = "androidx.work"
        override val version: String = "2.9.1"

        object RuntimeKtx : Work() {
            override val name: String = "work-runtime-ktx"
        }

        object RxJava2 : Work() {
            override val name: String = "work-rxjava2"
        }
    }

    object BillingClientKtx : AndroidLibrary() {
        override val group: String = "com.android.billingclient"
        override val name: String = "billing-ktx"
        override val version: String = "6.0.1"
    }

    object Flexbox : AndroidLibrary() {
        override val group: String = "com.google.android.flexbox"
        override val name: String = "flexbox"
        override val version: String = "3.0.0"
    }

    object InstallReferrer : AndroidLibrary() {
        override val group: String = "com.android.installreferrer"
        override val name: String = "installreferrer"
        override val version: String = "2.2"
    }

    object CardView : AndroidLibrary() {
        override val group: String = "androidx.cardview"
        override val name: String = "cardview"
        override val version: String = "1.0.0"
    }

    sealed class Media3 : AndroidLibrary() {
        override val group: String = "androidx.media3"
        override val version: String = "1.2.0"

        object ExoPlayer : Media3() {
            override val name: String = "media3-exoplayer"
        }

        object Extractor : Media3() {
            override val name: String = "media3-extractor"
        }
    }

    sealed class Paging3 : AndroidLibrary() {
        override val group: String = "androidx.paging"
        override val version: String = "3.2.1"

        object Runtime : Paging3() {
            override val name: String = "paging-runtime"
        }
    }

    object Window : AndroidLibrary() {
        override val group: String = "androidx.window"
        override val name: String = "window"
        override val version: String = "1.2.0"
    }
}
