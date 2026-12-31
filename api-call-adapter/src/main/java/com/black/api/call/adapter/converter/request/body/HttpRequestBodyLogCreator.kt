package com.black.api.call.adapter.converter.request.body

import com.black.api.call.adapter.converter.request.check.HttpRequestBodyPlainTextChecker
import okhttp3.Headers
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okio.Buffer
import java.nio.charset.Charset

/**
 * The creator class for HTTP request body logs.
 */
class HttpRequestBodyLogCreator(
    private val plainTextChecker: HttpRequestBodyPlainTextChecker =
        HttpRequestBodyPlainTextChecker()
) {
    /**
     * Creates a [body] log message.
     */
    fun create(body: RequestBody?): String = if (body == null) {
        EMPTY
    } else {
        StringBuilder()
            .append(TYPE_KEY)
            .appendTypeAndBody(body)
            .toString()
    }

    private fun StringBuilder.appendTypeAndBody(body: RequestBody): StringBuilder =
        if (body is MultipartBody) {
            append(MULTIPART_TYPE)
                .append(NEW_LINE)
                .append(createMultipartBodyLog(body))
        } else {
            append(DEFAULT_TYPE)
                .append(NEW_LINE)
                .append(createDefaultBodyLog(body))
        }

    private fun createMultipartBodyLog(body: MultipartBody): String =
        StringBuilder()
            .append(PART_START)
            .appendMultipart(body.parts)
            .append(PART_END)
            .toString()

    private fun StringBuilder.appendMultipart(parts: List<MultipartBody.Part>): StringBuilder {
        parts.forEach {
            append(NEW_LINE)
            append(createDefaultBodyLog(it.body, it.headers))
            append(NEW_LINE)
        }

        return this
    }

    private fun createDefaultBodyLog(body: RequestBody, headers: Headers? = null): String {
        val sb = StringBuilder()
            .append(HEADERS_KEY)
            .appendIfNotNull(headers?.toString())
            .append(NEW_LINE)
            .append(BODY_KEY)

        try {
            val buffer = Buffer().apply(body::writeTo)

            val charset = body.contentType()?.charset(DEFAULT_CHARSET)
            if (charset != null && plainTextChecker.isPlainText(buffer)) {
                sb.append(buffer.readString(charset))
            } else {
                sb.append(NON_TEXT)
            }
        } catch (ignored: Exception) {
            // Do nothing.
        }

        return sb.toString()
    }

    private fun StringBuilder.appendIfNotNull(str: String?): StringBuilder =
        if (str == null) this else append(str)

    companion object {
        private const val EMPTY: String = ""
        private const val TYPE_KEY: String = "TYPE: "
        private const val MULTIPART_TYPE: String = "MULTIPART"
        private const val DEFAULT_TYPE: String = "DEFAULT"
        private const val HEADERS_KEY: String = "HEADERS: "
        private const val BODY_KEY: String = "BODY: "
        private const val PART_START: String = "==========PART START=========="
        private const val PART_END: String = "==========PART END=========="
        private const val NON_TEXT: String = "NON_TEXT"
        private const val NEW_LINE: String = "\n"

        private val DEFAULT_CHARSET: Charset = Charset.forName("UTF-8" /* charsetName */)
    }
}
