package com.black.retrofit.client

import okhttp3.Interceptor
import okhttp3.Response
import java.util.Locale

/**
 * 디바이스 로케일을 Accept-Language 헤더로 전달한다.
 * 서버는 이 헤더를 파싱해 응답 언어(프롬프트/메시지/disclaimer 등)를 결정한다.
 * 예) 한국어 디바이스 -> "ko-KR,ko;q=0.9,en;q=0.8"
 *     영어 디바이스   -> "en-US,en;q=0.9,ko;q=0.8"
 */
class AcceptLanguageInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .addHeader(HEADER_ACCEPT_LANGUAGE, buildAcceptLanguage(Locale.getDefault()))
            .build()
        return chain.proceed(request)
    }

    private fun buildAcceptLanguage(locale: Locale): String {
        val language = locale.language
        val country = locale.country
        val primary = if (country.isNotEmpty()) "$language-$country" else language
        val fallback = if (language == FALLBACK_LANGUAGE_KO) FALLBACK_LANGUAGE_EN else FALLBACK_LANGUAGE_KO
        return "$primary,$language;q=0.9,$fallback;q=0.8"
    }

    companion object {
        private const val HEADER_ACCEPT_LANGUAGE = "Accept-Language"
        private const val FALLBACK_LANGUAGE_KO = "ko"
        private const val FALLBACK_LANGUAGE_EN = "en"
    }
}
