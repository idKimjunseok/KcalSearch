package com.black.api.call.adapter.converter.request.check

import okio.Buffer

/**
 * The checker class that the HTTP request body is a plain text or not.
 *
 * https://github.com/square/okhttp/blob/06644bb0507873e9a3b89d9107da537f1b140e91/okhttp-logging-interceptor/src/main/java/okhttp3/logging/HttpLoggingInterceptor.java#L301-L319
 */
class HttpRequestBodyPlainTextChecker {
    /**
     * Checks if the [buffer] contains plain texts or not.
     */
    fun isPlainText(buffer: Buffer): Boolean {
        try {
            val copiedBuffer = Buffer()

            val byteCount = if (buffer.size < 64L) buffer.size else 64L
            buffer.copyTo(copiedBuffer, 0L /* offset */, byteCount)

            for (i in 0 until 16) {
                if (copiedBuffer.exhausted()) break

                val codePoint = copiedBuffer.readUtf8CodePoint()
                if (Character.isISOControl(codePoint) && !Character.isWhitespace(codePoint)) {
                    return false
                }
            }
            return true
        } catch (ignored: Exception) {
            // Do nothing.
            return false
        }
    }
}
