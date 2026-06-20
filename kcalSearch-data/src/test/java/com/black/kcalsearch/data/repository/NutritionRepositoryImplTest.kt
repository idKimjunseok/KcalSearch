package com.black.kcalsearch.data.repository

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import com.black.kcalsearch.data.api.KcalSearchApi
import com.black.kcalsearch.data.model.CalorieResultDto
import com.black.kcalsearch.domain.model.FoodImageSource
import kotlinx.coroutines.test.runTest
import okhttp3.MultipartBody
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import java.io.ByteArrayInputStream

@RunWith(RobolectricTestRunner::class)
class NutritionRepositoryImplTest {
    private lateinit var context: Context
    private lateinit var api: KcalSearchApi
    private lateinit var repository: NutritionRepositoryImpl

    @Before
    fun setUp() {
        context = mock()
        api = mock()
        repository = NutritionRepositoryImpl(context, api)
    }

    @Test
    fun `analyzeFoodFromText delegates to api and maps result`() =
        runTest {
            whenever(api.analyzeFoodText("kimchi")).thenReturn(fakeCalorieResultDto())

            val result = repository.analyzeFoodFromText("kimchi")

            assertEquals("req-1", result.requestId)
        }

    @Test
    fun `analyzeFood with FromBitmap sends bytes as multipart with given filename and mime`() =
        runTest {
            val bytes = byteArrayOf(1, 2, 3, 4)
            val captor = argumentCaptor<MultipartBody.Part>()
            whenever(api.analyzeImage(captor.capture())).thenReturn(fakeCalorieResultDto())

            repository.analyzeFood(
                FoodImageSource.FromBitmap(bytes, mimeType = "image/png", filename = "snack.png"),
            )

            val part = captor.firstValue
            val contentDisposition = part.headers?.get("Content-Disposition").orEmpty()
            assertTrue(contentDisposition.contains("snack.png"))
            assertEquals("image/png", part.body.contentType().toString())
            val buffer = Buffer()
            part.body.writeTo(buffer)
            assertEquals(bytes.toList(), buffer.readByteArray().toList())
        }

    @Test
    fun `analyzeFood with FromUri reads bytes and mime from content resolver`() =
        runTest {
            val resolver = mock<ContentResolver>()
            whenever(context.contentResolver).thenReturn(resolver)
            val uri = Uri.parse("content://media/external/images/1")
            val bytes = byteArrayOf(5, 6, 7)
            whenever(resolver.getType(uri)).thenReturn("image/jpeg")
            whenever(resolver.openInputStream(uri)).thenReturn(ByteArrayInputStream(bytes))
            whenever(resolver.query(eq(uri), any(), any(), any(), any())).thenReturn(null)
            whenever(api.analyzeImage(any())).thenReturn(fakeCalorieResultDto())

            val result = repository.analyzeFood(FoodImageSource.FromUri(uri.toString()))

            assertEquals("req-1", result.requestId)
            verify(resolver).openInputStream(uri)
        }
}

private fun fakeCalorieResultDto(): CalorieResultDto =
    CalorieResultDto(
        requestId = "req-1",
        analyzedAt = "2026-06-21T00:00:00Z",
        imageReceived = true,
        imageSizeBytes = null,
        message = "ok",
        geminiItems = emptyList(),
        claudeItems = emptyList(),
        geminiTotalCaloriesKcal = 0.0,
        claudeTotalCaloriesKcal = 0.0,
        disclaimer = "disclaimer",
    )
