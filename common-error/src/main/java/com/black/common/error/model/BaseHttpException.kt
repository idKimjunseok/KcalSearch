package com.black.common.error.model

import android.content.Context

data class BaseHttpException(
    val responseCode: Int,
    val logMessage: String = "",
    private val displayMessage: String = "",
    val passObject: PassObject? = null
) : RuntimeException(logMessage) {
    fun getDisplayMessage(context: Context): String =
        displayMessage.ifBlank { "No Network Connection" }
}
