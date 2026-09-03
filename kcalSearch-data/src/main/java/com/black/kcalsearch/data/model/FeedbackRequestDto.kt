package com.black.kcalsearch.data.model

import com.google.gson.annotations.SerializedName

internal data class FeedbackRequestDto(
    @SerializedName("message") val message: String,
)
