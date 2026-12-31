package com.black.kcalsearch.data.api

import com.black.kcalsearch.data.model.CalorieResultDto
import com.black.kcalsearch.data.model.DailyCaloriesRecommendationDto
import com.black.kcalsearch.data.model.FeedbackRequestDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

internal interface KcalSearchApi {
    /** 이미지 파일 전송 분석 */
    @Multipart
    @POST("/v1/analyze-food")
    suspend fun analyzeImage(
        @Part image: MultipartBody.Part,
    ): CalorieResultDto

    /** 텍스트(음식명) 전송 분석 */
    @GET("v1/analyze-food-text")
    suspend fun analyzeFoodText(
        @Query("text") text: String,
    ): CalorieResultDto

    /** 일일 권장 칼로리 조회 */
    @GET("v1/recommend-daily-calories")
    suspend fun recommendDailyCalories(
        @Query("age") age: Int,
        @Query("gender") gender: String,
        @Query("weightKg") weightKg: Float? = null,
        @Query("heightCm") heightCm: Float? = null,
    ): DailyCaloriesRecommendationDto

    /** 피드백 전송 */
    @POST("v1/feedback")
    suspend fun sendFeedback(
        @Body request: FeedbackRequestDto,
    )
}
