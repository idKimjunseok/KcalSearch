package com.black.kcalsearch.domain.usecase

import com.black.kcalsearch.domain.model.CalorieResult
import com.black.kcalsearch.domain.model.FoodImageSource
import com.black.kcalsearch.domain.repository.NutritionRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class AnalyzeFoodWithBitmapUseCaseTest {
    private lateinit var repository: NutritionRepository
    private lateinit var useCase: AnalyzeFoodWithBitmapUseCase

    @Before
    fun setUp() {
        repository = mock()
        useCase = AnalyzeFoodWithBitmapUseCase(repository)
    }

    @Test
    fun `invoke wraps bytes into FromBitmap and delegates to repository`() =
        runTest {
            val bytes = byteArrayOf(1, 2, 3)
            val expected = fakeCalorieResult()
            whenever(repository.analyzeFood(eq(FoodImageSource.FromBitmap(bytes))))
                .thenReturn(expected)

            val result = useCase(bytes)

            assertEquals(expected, result)
        }
}

internal fun fakeCalorieResult(): CalorieResult =
    CalorieResult(
        requestId = "request-id",
        analyzedAt = "2026-06-21T00:00:00Z",
        imageReceived = true,
        imageSizeBytes = 1024,
        message = "ok",
        geminiItems = emptyList(),
        claudeItems = emptyList(),
        geminiTotalCaloriesKcal = 0.0,
        claudeTotalCaloriesKcal = 0.0,
        disclaimer = "disclaimer",
    )
