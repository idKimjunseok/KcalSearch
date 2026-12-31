package com.black.common.error.model

import androidx.annotation.Keep

@Keep
data class PassObject(
    val userId: String,
    val restorePageUrl: String?,
    val maskedEmail: String?,
    val maskedPhoneNumber: String?,
    val condition: Int?
)
