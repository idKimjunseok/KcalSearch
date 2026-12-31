package com.black.api.call.adapter.converter.request.check

/**
 * The checker class that the API request is sensitive or not.
 */
class SensitiveApiRequestChecker {
    /**
     * Checks if [urlPaths] consist of sensitive API request or not.
     */
    fun isSensitiveApiRequest(urlPaths: List<String>): Boolean =
        urlPaths.joinToString(separator = "/") in SENSITIVE_API_PATHS

    companion object {
        private val SENSITIVE_API_PATHS: Set<String> = setOf("user/login/idpw")
    }
}
