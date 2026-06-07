import com.black.gradle.version.AndroidSdkVersion
import com.black.gradle.version.JdkVersion

/**
 * 앱 전역 리소스(strings, 추후 colors/drawables 등) 전용 모듈.
 *
 * 분리 목적: 텍스트나 리소스 수정 시 UI 모듈 전체를 재컴파일하지 않도록 빌드
 * 의존성 그래프의 leaf로 둔다. 향후 다국어 대응 시 values-en/ 등 추가 시에도
 * 이 모듈만 영향을 받는다.
 */
plugins {
    id("com.android.library")
}

android {
    namespace = "com.black.kcalsearch.resources"
    compileSdk = AndroidSdkVersion.COMPILE

    defaultConfig {
        minSdk = AndroidSdkVersion.MIN
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JdkVersion.SOURCE_COMPAT
        targetCompatibility = JdkVersion.TARGET_COMPAT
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
