package com.black.api.call.adapter.converter.response

import com.black.common.error.model.BaseHttpError
import com.google.gson.Gson

/**
 * The creator class for HTTP response logs.
 */
class HttpResponseLogCreator(private val gson: Gson = Gson()) {
    /**
     * Creates a log message with the [response].
     */
    fun create(response: BaseHttpError): String = StringBuilder()
        .append(RESPONSE_START)
        .append(NEW_LINE)
        .append(BODY_KEY)
        .append(gson.toJson(response))
        .append(NEW_LINE)
        .append(RESPONSE_END)
        .toString()

    companion object {
        private const val BODY_KEY: String = "BODY: "
        private const val RESPONSE_START: String = "==========RESPONSE START=========="
        private const val RESPONSE_END: String = "==========RESPONSE END=========="
        private const val NEW_LINE: String = "\n"
    }
}
