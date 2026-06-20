package com.black.kcalsearch.data.repository

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import java.io.ByteArrayInputStream
import java.io.File
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
class FoodRecordRepositoryImplTest {
    private lateinit var dao: FoodRecordDao
    private lateinit var context: Context
    private lateinit var repository: FoodRecordRepositoryImpl

    @Before
    fun setUp() {
        dao = mock()
        context = mock()
        repository = FoodRecordRepositoryImpl(dao, context)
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

            verify(dao).insert(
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
            )
        }

    @Test
    fun `save copies image to internal storage and stores its path`() =
        runTest {
            val filesDir = createTempFilesDir()
            whenever(context.filesDir).thenReturn(filesDir)
            val resolver = mock<ContentResolver>()
            whenever(context.contentResolver).thenReturn(resolver)
            val uri = Uri.parse("content://media/external/images/1")
            val inputStream = ByteArrayInputStream(byteArrayOf(1, 2, 3))
            whenever(resolver.openInputStream(uri)).thenReturn(inputStream)
            val captor = argumentCaptor<FoodRecordEntity>()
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

            repository.save(items, MealType.LUNCH, 2026, 6, 21, imageUri = uri.toString())

            verify(dao).insert(captor.capture())
            val savedPath = captor.firstValue.imagePath
            assertNotNull(savedPath)
            assertEquals(byteArrayOf(1, 2, 3).toList(), File(savedPath!!).readBytes().toList())
        }

    @Test
    fun `save stores null imagePath when image copy throws`() =
        runTest {
            val filesDir = createTempFilesDir()
            whenever(context.filesDir).thenReturn(filesDir)
            val resolver = mock<ContentResolver>()
            whenever(context.contentResolver).thenReturn(resolver)
            val uri = Uri.parse("content://media/external/images/missing")
            val exception = SecurityException("no permission")
            whenever(resolver.openInputStream(uri)).thenThrow(exception)
            val captor = argumentCaptor<FoodRecordEntity>()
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

            repository.save(items, MealType.LUNCH, 2026, 6, 21, imageUri = uri.toString())

            verify(dao).insert(captor.capture())
            assertNotNull(captor.firstValue.foodName)
            assertNull(captor.firstValue.imagePath)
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

private fun createTempFilesDir(): File =
    File.createTempFile("food_record_test", "").also {
        it.delete()
        it.mkdirs()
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
