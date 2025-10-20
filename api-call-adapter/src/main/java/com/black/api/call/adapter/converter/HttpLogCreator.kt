package com.black.api.call.adapter.converter

import com.black.api.call.adapter.converter.request.HttpRequestLogCreator
import com.black.api.call.adapter.converter.response.HttpResponseLogCreator
import com.black.common.error.model.BaseHttpError
import okhttp3.Request

/**
 * The creator class for HTTP logs.
 */
class HttpLogCreator @JvmOverloads constructor(
    private val requestLogCreator: HttpRequestLogCreator = HttpRequestLogCreator(),
    private val responseLogCreator: HttpResponseLogCreator = HttpResponseLogCreator()
) {
    /**
     * Creates a log message which contains the [request] and the [response].
     */
    fun create(request: Request, response: BaseHttpError): String = StringBuilder()
        .append(NEW_LINE)
        .append(requestLogCreator.create(request))
        .append(NEW_LINE)
        .append(responseLogCreator.create(response))
        .append(NEW_LINE)
        .toString()

    companion object {
        private const val NEW_LINE: String = "\n"
    }
}
