package com.black.kcalsearch.data.mapper

import com.black.kcalsearch.data.model.CalorieResultDto
import com.black.kcalsearch.data.model.DetectedFoodItemDto
import com.black.kcalsearch.data.model.MacrosDto
import com.black.kcalsearch.domain.model.Macros
import org.junit.Assert.assertEquals
import org.junit.Test

class NutritionMapperTest {
    @Test
    fun `MacrosDto toDomain maps all fields`() {
        val dto = MacrosDto(carbohydrateG = 10f, proteinG = 20f, fatG = 5f)

        val domain = dto.toDomain()

        assertEquals(Macros(carbohydrateG = 10f, proteinG = 20f, fatG = 5f), domain)
    }

    @Test
    fun `MacrosDto toDomain defaults null fields to zero`() {
        val dto = MacrosDto(carbohydrateG = null, proteinG = null, fatG = null)

        val domain = dto.toDomain()

        assertEquals(Macros(carbohydrateG = 0f, proteinG = 0f, fatG = 0f), domain)
    }

    @Test
    fun `DetectedFoodItemDto toDomain maps all fields`() {
        val dto =
            DetectedFoodItemDto(
                foodName = "rice",
                confidence = 0.9f,
                portionDescription = "1 bowl",
                caloriesKcal = 300f,
                macros = MacrosDto(carbohydrateG = 60f, proteinG = 5f, fatG = 1f),
            )

        val domain = dto.toDomain()

        assertEquals("rice", domain.foodName)
        assertEquals(0.9f, domain.confidence)
        assertEquals("1 bowl", domain.portionDescription)
        assertEquals(300f, domain.caloriesKcal)
        assertEquals(Macros(carbohydrateG = 60f, proteinG = 5f, fatG = 1f), domain.macros)
    }

    @Test
    fun `DetectedFoodItemDto toDomain defaults null fields`() {
        val dto =
            DetectedFoodItemDto(
                foodName = null,
                confidence = null,
                portionDescription = null,
                caloriesKcal = null,
                macros = null,
            )

        val domain = dto.toDomain()

        assertEquals("", domain.foodName)
        assertEquals(0f, domain.confidence)
        assertEquals("", domain.portionDescription)
        assertEquals(0f, domain.caloriesKcal)
        assertEquals(Macros(carbohydrateG = 0f, proteinG = 0f, fatG = 0f), domain.macros)
    }

    @Test
    fun `CalorieResultDto toDomain maps all fields including nested items`() {
        val item =
            DetectedFoodItemDto(
                foodName = "kimchi",
                confidence = 0.8f,
                portionDescription = "1 serving",
                caloriesKcal = 50f,
                macros = MacrosDto(carbohydrateG = 5f, proteinG = 1f, fatG = 0.5f),
            )
        val dto =
            CalorieResultDto(
                requestId = "req-1",
                analyzedAt = "2026-06-21T00:00:00Z",
                imageReceived = true,
                imageSizeBytes = 1024,
                message = "ok",
                geminiItems = listOf(item),
                claudeItems = listOf(item),
                geminiTotalCaloriesKcal = 50.0,
                claudeTotalCaloriesKcal = 50.0,
                disclaimer = "disclaimer",
            )

        val domain = dto.toDomain()

        assertEquals("req-1", domain.requestId)
        assertEquals("2026-06-21T00:00:00Z", domain.analyzedAt)
        assertEquals(true, domain.imageReceived)
        assertEquals(1024, domain.imageSizeBytes)
        assertEquals("ok", domain.message)
        assertEquals(1, domain.geminiItems.size)
        assertEquals(1, domain.claudeItems.size)
        assertEquals(50.0, domain.geminiTotalCaloriesKcal, 0.0)
        assertEquals(50.0, domain.claudeTotalCaloriesKcal, 0.0)
        assertEquals("disclaimer", domain.disclaimer)
    }

    @Test
    fun `CalorieResultDto toDomain defaults all null fields`() {
        val dto =
            CalorieResultDto(
                requestId = null,
                analyzedAt = null,
                imageReceived = null,
                imageSizeBytes = null,
                message = null,
                geminiItems = null,
                claudeItems = null,
                geminiTotalCaloriesKcal = null,
                claudeTotalCaloriesKcal = null,
                disclaimer = null,
            )

        val domain = dto.toDomain()

        assertEquals("", domain.requestId)
        assertEquals("", domain.analyzedAt)
        assertEquals(false, domain.imageReceived)
        assertEquals(null, domain.imageSizeBytes)
        assertEquals("", domain.message)
        assertEquals(emptyList<Any>(), domain.geminiItems)
        assertEquals(emptyList<Any>(), domain.claudeItems)
        assertEquals(0.0, domain.geminiTotalCaloriesKcal, 0.0)
        assertEquals(0.0, domain.claudeTotalCaloriesKcal, 0.0)
        assertEquals("", domain.disclaimer)
    }
}
