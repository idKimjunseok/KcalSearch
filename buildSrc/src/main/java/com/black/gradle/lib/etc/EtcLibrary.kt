package com.black.gradle.lib.etc

import com.black.gradle.lib.core.Library

sealed class EtcLibrary: Library() {
    object AndroidDeviceNames : EtcLibrary() {
        override val group: String = "com.jaredrummler"
        override val name: String = "android-device-names"
        override val version: String = "2.1.1"
    }

    object CircleIndicator : EtcLibrary() {
        override val group: String = "me.relex"
        override val name: String = "circleindicator"
        override val version: String = "2.1.6"
    }

    object ChipsLayoutManager : EtcLibrary() {
        override val group: String = "com.beloo.widget"
        override val name: String = "ChipsLayoutManager"
        override val version: String = "0.3.7@aar"
    }

    object GlideTransformations : EtcLibrary() {
        override val group: String = "jp.wasabeef"
        override val name: String = "glide-transformations"
        override val version: String = "4.3.0"
    }

    object RollingText : EtcLibrary() {
        override val group: String = "com.yy.mobile"
        override val name: String = "RollingText"
        override val version: String = "1.2.9"
    }

    object ReactiveNetworkRx2 : EtcLibrary() {
        override val group: String = "com.github.pwittchen"
        override val name: String = "reactivenetwork-rx2"
        override val version: String = "3.0.8"
    }

    sealed class FiberTheMax : EtcLibrary() {
        override val group: String = "com.github.fiberthemax"

        object ViewSwitcher : FiberTheMax() {
            override val name: String = "ViewSwitcher"
            override val version: String = "1.6.5"
        }

        object StickyLayoutManager : FiberTheMax() {
            override val name: String = "sticky-layoutmanager"
            override val version: String = "1.0.2"
        }
    }

    object FastCsv : EtcLibrary() {
        override val group: String = "de.siegmar"
        override val name: String = "fastcsv"
        override val version: String = "1.0.2"
    }

    object LiveDataExtensions : EtcLibrary() {
        override val group: String = "com.snakydesign.livedataextensions"
        override val name: String = "lives"
        override val version: String = "2.0.0"
    }

    object RxPreferences : EtcLibrary() {
        override val group: String = "com.f2prateek.rx.preferences2"
        override val name: String = "rx-preferences"
        override val version: String = "2.0.1"
    }

    object ReplayingShareKotlin : EtcLibrary() {
        override val group: String = "com.jakewharton.rx2"
        override val name: String = "replaying-share-kotlin"
        override val version: String = "2.2.0"
    }

    object RxRelay : EtcLibrary() {
        override val group: String = "com.jakewharton.rxrelay2"
        override val name: String = "rxrelay"
        override val version: String = "2.1.1"
    }

    object RxExoplayer : EtcLibrary() {
        override val group: String = "com.github.satoshun.reactivex.exoplayer2"
        override val name: String = "rxexoplayer"
        override val version: String = "0.2.0"
    }

    object Timber : EtcLibrary() {
        override val group: String = "com.jakewharton.timber"
        override val name: String = "timber"
        override val version: String = "5.0.1"
    }

    sealed class Ted : EtcLibrary() {
        override val group: String = "io.github.ParkSangGwon"
        override val version: String = "3.3.0"

        object Coroutine : Ted() {
            override val name: String = "tedpermission-coroutine"
        }

        object OnActivityResult : Ted() {
            override val name: String = "tedonactivityresult-rx2"
            override val version: String = "1.1.4"
        }

        object PermissionRx2 : Ted() {
            override val name: String = "tedpermission-rx2"
        }
    }

    object VerticalViewPager : EtcLibrary() {
        override val group: String = "com.github.castorflex.verticalviewpager"
        override val name: String = "library"
        override val version: String = "19.0.1"
    }

    object WebpDecoder : EtcLibrary() {
        override val group: String = "com.zlc.glide"
        override val name: String = "webpdecoder"
        override val version: String = "2.0.4.12.0"
    }

    object UCrop : EtcLibrary() {
        override val group: String = "com.github.yalantis"
        override val name: String = "ucrop"
        override val version: String = "2.2.2-native"
    }

    sealed class Apng4Android : EtcLibrary() {
        override val group: String = "com.github.penfeizhou.android.animation"
        override val version: String = "2.26.0"

        object APNG : Apng4Android() {
            override val name: String = "apng"
        }

        object GlidePlugin : Apng4Android() {
            override val name: String = "glide-plugin"
        }
    }

    object Turbine : EtcLibrary() {
        override val group: String = "app.cash.turbine"
        override val name: String = "turbine"
        override val version: String = "1.0.0"
    }

    object PhotoView : EtcLibrary() {
        override val group: String = "com.github.chrisbanes"
        override val name: String = "PhotoView"
        override val version: String = "2.0.0"
    }

    object Transcoder : EtcLibrary() {
        override val group: String = "com.otaliastudios"
        override val name: String = "transcoder"
        override val version: String = "0.10.5"
    }
}
