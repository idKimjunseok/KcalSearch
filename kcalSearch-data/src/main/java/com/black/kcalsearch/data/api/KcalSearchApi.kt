package com.black.kcalsearch.data.api

import com.black.kcalsearch.data.model.CalorieResultDto
import okhttp3.MultipartBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface KcalSearchApi {
    @Multipart
    @POST("/v1/analyze-food")
    suspend fun analyzeImage(
        @Part image: MultipartBody.Part
    ): CalorieResultDto
}
