package com.black.kcalsearch.data.model

import com.google.gson.annotations.SerializedName

internal data class MacrosDto(
    @SerializedName("carbohydrateG") val carbohydrateG: Float?,
    @SerializedName("proteinG") val proteinG: Float?,
    @SerializedName("fatG") val fatG: Float?,
)
