package com.black.api.call.adapter.converter.request

import com.black.api.call.adapter.converter.request.body.HttpRequestBodyLogCreator
import com.black.api.call.adapter.converter.request.body.HttpRequestHeaderLogCreator
import com.black.api.call.adapter.converter.request.check.SensitiveApiRequestChecker
import okhttp3.Request
import okhttp3.RequestBody

/**
 * The creator class for HTTP request logs.
 */
class HttpRequestLogCreator(
    private val headerLogCreator: HttpRequestHeaderLogCreator = HttpRequestHeaderLogCreator(),
    private val bodyLogCreator: HttpRequestBodyLogCreator = HttpRequestBodyLogCreator(),
    private val sensitiveApiRequestChecker: SensitiveApiRequestChecker =
        SensitiveApiRequestChecker()
) {
    /**
     * Creates a [request] log message.
     */
    fun create(request: Request): String = StringBuilder()
        .append(REQUEST_START)
        .append(NEW_LINE)
        .append(URL_KEY)
        .append(request.url)
        .append(NEW_LINE)
        .append(METHOD_KEY)
        .append(request.method)
        .append(NEW_LINE)
        .append(HEADERS_KEY)
        .append(headerLogCreator.create(request.headers))
        .append(NEW_LINE)
        .appendBodyOrCensored(request.url.pathSegments, request.body)
        .append(NEW_LINE)
        .append(REQUEST_END)
        .toString()

    private fun StringBuilder.appendBodyOrCensored(
        urlPaths: List<String>,
        body: RequestBody?
    ): StringBuilder = if (sensitiveApiRequestChecker.isSensitiveApiRequest(urlPaths)) {
        append(CENSORED_SENSITIVE_BODY)
    } else {
        append(bodyLogCreator.create(body))
    }

    companion object {
        private const val REQUEST_START: String = "==========REQUEST START=========="
        private const val REQUEST_END: String = "==========REQUEST END=========="
        private const val URL_KEY: String = "URL: "
        private const val METHOD_KEY: String = "METHOD: "
        private const val HEADERS_KEY: String = "HEADERS: "
        private const val CENSORED_SENSITIVE_BODY: String = "BODY: CENSORED_SENSITIVE_BODY"
        private const val NEW_LINE: String = "\n"
    }
}
