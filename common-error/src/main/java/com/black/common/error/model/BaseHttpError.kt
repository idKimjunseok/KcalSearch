package com.black.common.error.model

import androidx.annotation.Keep

@Keep
data class BaseHttpError(
    val timestamp: Long = 0,
    val status: Int = -1,
    val error: String = "",
    val message: String = "",
    val path: String = "",
    val passObj: PassObject? = null
)
