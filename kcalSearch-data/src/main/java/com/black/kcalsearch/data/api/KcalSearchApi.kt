package com.black.kcalsearch.data.api

import com.black.kcalsearch.data.model.CalorieResultDto
import com.black.kcalsearch.data.model.TextAnalysisRequestDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface KcalSearchApi {

    /** 이미지 파일 전송 분석 */
    @Multipart
    @POST("/v1/analyze-food")
    suspend fun analyzeImage(
        @Part image: MultipartBody.Part,
    ): CalorieResultDto

    /** 텍스트(음식명) 전송 분석 */
    @POST("/v1/analyze-food-text")
    suspend fun analyzeText(
        @Body request: TextAnalysisRequestDto,
    ): CalorieResultDto
}
