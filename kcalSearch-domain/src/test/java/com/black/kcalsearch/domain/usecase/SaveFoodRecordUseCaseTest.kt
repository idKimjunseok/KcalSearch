package com.black.kcalsearch.domain.usecase

import com.black.kcalsearch.domain.model.DetectedFoodItem
import com.black.kcalsearch.domain.model.Macros
import com.black.kcalsearch.domain.model.MealType
import com.black.kcalsearch.domain.repository.FoodRecordRepository
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class SaveFoodRecordUseCaseTest {
    private lateinit var repository: FoodRecordRepository
    private lateinit var useCase: SaveFoodRecordUseCase

    @Before
    fun setUp() {
        repository = mock()
        useCase = SaveFoodRecordUseCase(repository)
    }

    @Test
    fun `invoke delegates items and date to repository`() =
        runTest {
            val items =
                listOf(
                    DetectedFoodItem(
                        foodName = "rice",
                        confidence = 0.9f,
                        portionDescription = "1 bowl",
                        caloriesKcal = 300f,
                        macros = Macros(carbohydrateG = 60f, proteinG = 5f, fatG = 1f),
                    ),
                )

            useCase(
                items,
                MealType.LUNCH,
                2026,
                6,
                21,
                imageUri = "content://image",
                replaceExisting = true,
            )

            verify(repository).save(items, MealType.LUNCH, 2026, 6, 21, "content://image", true)
        }

    @Test
    fun `invoke adds records without an image by default`() =
        runTest {
            val items = emptyList<DetectedFoodItem>()

            useCase(items, MealType.SNACK, 2026, 6, 21)

            verify(repository).save(items, MealType.SNACK, 2026, 6, 21, null, false)
        }
}
