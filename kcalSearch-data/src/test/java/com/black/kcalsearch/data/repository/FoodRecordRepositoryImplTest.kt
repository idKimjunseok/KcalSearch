package com.black.kcalsearch.data.repository

import com.black.kcalsearch.data.image.FoodImageStore
import com.black.kcalsearch.database.dao.FoodRecordDao
import com.black.kcalsearch.database.entity.DayOfWeek as DbDayOfWeek
import com.black.kcalsearch.database.entity.FoodRecordEntity
import com.black.kcalsearch.database.entity.MealType as DbMealType
import com.black.kcalsearch.domain.model.DetectedFoodItem
import com.black.kcalsearch.domain.model.Macros
import com.black.kcalsearch.domain.model.MealType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.LocalDate

class FoodRecordRepositoryImplTest {
    private lateinit var dao: FoodRecordDao
    private lateinit var imageStore: FoodImageStore
    private lateinit var repository: FoodRecordRepositoryImpl

    @Before
    fun setUp() {
        dao = mock()
        imageStore = mock()
        repository = FoodRecordRepositoryImpl(dao, imageStore)
    }

    @Test
    fun `save inserts one entity per item without copying an image when imageUri is null`() =
        runTest {
            val items =
                listOf(
                    DetectedFoodItem(
                        foodName = "rice",
                        confidence = 0.9f,
                        portionDescription = "1 bowl",
                        caloriesKcal = 300.6f,
                        macros = Macros(carbohydrateG = 60f, proteinG = 5f, fatG = 1f),
                    ),
                )

            repository.save(items, MealType.LUNCH, 2026, 6, 21, imageUri = null)

            verify(dao).insertAll(
                listOf(
                    FoodRecordEntity(
                        mealType = DbMealType.LUNCH,
                        foodName = "rice",
                        calories = 301,
                        fat = 1f,
                        carbohydrate = 60f,
                        protein = 5f,
                        year = 2026,
                        month = 6,
                        day = 21,
                        dayOfWeek = LocalDate.of(2026, 6, 21).dayOfWeek.toDbDayOfWeekForTest(),
                        imagePath = null,
                    ),
                ),
            )
        }

    @Test
    fun `save stores the path of the saved image`() =
        runTest {
            whenever(imageStore.save("content://image")).thenReturn("/stored/image.jpg")
            val captor = argumentCaptor<List<FoodRecordEntity>>()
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

            repository.save(items, MealType.LUNCH, 2026, 6, 21, imageUri = "content://image")

            verify(dao).insertAll(captor.capture())
            assertEquals("/stored/image.jpg", captor.firstValue.single().imagePath)
        }

    @Test
    fun `save with replaceExisting swaps the meal and deletes its old images once`() =
        runTest {
            val old =
                FoodRecordEntity(
                    id = 1L,
                    mealType = DbMealType.LUNCH,
                    foodName = "old",
                    calories = 100,
                    fat = 1f,
                    carbohydrate = 1f,
                    protein = 1f,
                    year = 2026,
                    month = 6,
                    day = 21,
                    dayOfWeek = DbDayOfWeek.SUN,
                    imagePath = "/stored/old.jpg",
                )
            whenever(dao.replaceMeal(any(), any(), any(), any(), any()))
                .thenReturn(listOf(old, old.copy(id = 2L), old.copy(id = 3L, imagePath = null)))

            repository.save(
                emptyList(),
                MealType.LUNCH,
                2026,
                6,
                21,
                imageUri = null,
                replaceExisting = true,
            )

            verify(dao).replaceMeal(2026, 6, 21, DbMealType.LUNCH, emptyList())
            verify(dao, never()).insertAll(any())
            verify(imageStore).delete(listOf("/stored/old.jpg"))
        }

    @Test
    fun `getByDate maps entities to domain records`() =
        runTest {
            val entity =
                FoodRecordEntity(
                    id = 1L,
                    mealType = DbMealType.BREAKFAST,
                    foodName = "egg",
                    calories = 100,
                    fat = 5f,
                    carbohydrate = 1f,
                    protein = 10f,
                    year = 2026,
                    month = 6,
                    day = 21,
                    dayOfWeek = DbDayOfWeek.SUN,
                    imagePath = "/path/to/image.jpg",
                )
            whenever(dao.getRecordsByDate(2026, 6, 21)).thenReturn(flowOf(listOf(entity)))

            val result = repository.getByDate(2026, 6, 21).first()

            assertEquals(1, result.size)
            assertEquals(MealType.BREAKFAST, result.first().mealType)
            assertEquals("egg", result.first().foodName)
            assertEquals("/path/to/image.jpg", result.first().imagePath)
        }

    @Test
    fun `getByDateRange converts dates to yyyymmdd ints and maps entities`() =
        runTest {
            val entity =
                FoodRecordEntity(
                    id = 2L,
                    mealType = DbMealType.DINNER,
                    foodName = "soup",
                    calories = 200,
                    fat = 2f,
                    carbohydrate = 10f,
                    protein = 15f,
                    year = 2026,
                    month = 6,
                    day = 1,
                    dayOfWeek = DbDayOfWeek.MON,
                )
            whenever(dao.getRecordsByDateRange(20260527, 20260602))
                .thenReturn(flowOf(listOf(entity)))

            val result =
                repository
                    .getByDateRange(LocalDate.of(2026, 5, 27), LocalDate.of(2026, 6, 2))
                    .first()

            assertEquals(1, result.size)
            assertEquals("soup", result.first().foodName)
            verify(dao).getRecordsByDateRange(20260527, 20260602)
        }
}

private fun java.time.DayOfWeek.toDbDayOfWeekForTest(): DbDayOfWeek =
    when (this) {
        java.time.DayOfWeek.MONDAY -> DbDayOfWeek.MON
        java.time.DayOfWeek.TUESDAY -> DbDayOfWeek.TUE
        java.time.DayOfWeek.WEDNESDAY -> DbDayOfWeek.WED
        java.time.DayOfWeek.THURSDAY -> DbDayOfWeek.THU
        java.time.DayOfWeek.FRIDAY -> DbDayOfWeek.FRI
        java.time.DayOfWeek.SATURDAY -> DbDayOfWeek.SAT
        java.time.DayOfWeek.SUNDAY -> DbDayOfWeek.SUN
    }
