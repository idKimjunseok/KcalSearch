package com.black.kcalsearch.data.repository

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import com.black.kcalsearch.data.api.KcalSearchApi
import com.black.kcalsearch.data.mapper.toDomain
import com.black.kcalsearch.domain.model.CalorieResult
import com.black.kcalsearch.domain.model.FoodImageSource
import com.black.kcalsearch.domain.repository.NutritionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

internal class NutritionRepositoryImpl
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val api: KcalSearchApi,
    ) : NutritionRepository {
        override suspend fun analyzeFoodFromText(foodName: String): CalorieResult =
            api.analyzeFoodText(foodName).toDomain()

        override suspend fun analyzeFood(source: FoodImageSource): CalorieResult {
            val (bytes, mime, filename) =
                when (source) {
                    is FoodImageSource.FromBitmap -> {
                        Triple(
                            source.bytes,
                            source.mimeType,
                            source.filename,
                        )
                    }

                    is FoodImageSource.FromUri -> {
                        uriToBytes(
                            context.contentResolver,
                            Uri.parse(source.uriString),
                        )
                    }
                }
            val part = bytesToMultipart("image", filename, mime, bytes)
            return api.analyzeImage(part).toDomain()
        }

        private fun uriToBytes(
            resolver: ContentResolver,
            uri: Uri,
        ): Triple<ByteArray, String, String> {
            val mime = resolver.getType(uri) ?: "application/octet-stream"
            val name =
                runCatching {
                    resolver.query(uri, arrayOf("_display_name"), null, null, null)?.use { c ->
                        val idx = c.getColumnIndex("_display_name")
                        if (idx >= 0 && c.moveToFirst()) c.getString(idx) else null
                    }
                }.getOrNull() ?: "food"

            val bytes =
                resolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: throw IllegalArgumentException("Uri InputStream을 열 수 없습니다: $uri")

            return Triple(bytes, mime, name)
        }

        private fun bytesToMultipart(
            fieldName: String,
            filename: String,
            mimeType: String,
            bytes: ByteArray,
        ): MultipartBody.Part {
            val body = bytes.toRequestBody(mimeType.toMediaType())
            return MultipartBody.Part.createFormData(fieldName, filename, body)
        }
    }
