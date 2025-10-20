package com.black.api.call.adapter.converter.request.body

import okhttp3.Headers

/**
 * The creator class of the request header logs.
 */
class HttpRequestHeaderLogCreator {
    /**
     * Creates a log message with [headers].
     */
    fun create(headers: Headers): String = headers.toString()
}
