package com.black.kcalsearch.data.repository

import android.content.Context
import android.net.Uri
import com.black.kcalsearch.database.dao.FoodRecordDao
import com.black.kcalsearch.database.entity.FoodRecordEntity
import com.black.kcalsearch.domain.model.DetectedFoodItem
import com.black.kcalsearch.domain.model.FoodRecord
import com.black.kcalsearch.domain.repository.FoodRecordRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import kotlin.math.roundToInt
import com.black.kcalsearch.database.entity.DayOfWeek as DbDayOfWeek
import com.black.kcalsearch.database.entity.MealType as DbMealType
import com.black.kcalsearch.domain.model.MealType as DomainMealType

internal class FoodRecordRepositoryImpl
    @Inject
    constructor(
        private val dao: FoodRecordDao,
        @ApplicationContext private val context: Context,
    ) : FoodRecordRepository {
        override suspend fun save(
            items: List<DetectedFoodItem>,
            mealType: DomainMealType,
            year: Int,
            month: Int,
            day: Int,
            imageUri: String?,
        ) {
            val dbMealType = DbMealType.valueOf(mealType.name)
            val dbDayOfWeek = LocalDate.of(year, month, day).dayOfWeek.toDbDayOfWeek()
            val imagePath = imageUri?.let { copyImageToInternalStorage(it) }

            items.forEach { item ->
                dao.insert(
                    FoodRecordEntity(
                        mealType = dbMealType,
                        foodName = item.foodName,
                        calories = item.caloriesKcal.roundToInt(),
                        fat = item.macros.fatG,
                        carbohydrate = item.macros.carbohydrateG,
                        protein = item.macros.proteinG,
                        year = year,
                        month = month,
                        day = day,
                        dayOfWeek = dbDayOfWeek,
                        imagePath = imagePath,
                    ),
                )
            }
        }

        override fun getByDate(
            year: Int,
            month: Int,
            day: Int,
        ): Flow<List<FoodRecord>> =
            dao.getRecordsByDate(year, month, day).map { list -> list.map { it.toDomain() } }

        override fun getByDateRange(
            start: LocalDate,
            end: LocalDate,
        ): Flow<List<FoodRecord>> {
            val startInt = start.year * 10000 + start.monthValue * 100 + start.dayOfMonth
            val endInt = end.year * 10000 + end.monthValue * 100 + end.dayOfMonth
            return dao.getRecordsByDateRange(startInt, endInt).map { list ->
                list.map { it.toDomain() }
            }
        }

        /**
         * content:// or file:// URI를 앱 내부 저장소(filesDir/food_images/)에 복사한다.
         * 복사에 실패하면 null을 반환하고 저장은 이미지 없이 계속 진행한다.
         */
        private fun copyImageToInternalStorage(uriString: String): String? {
            return try {
                val uri = Uri.parse(uriString)
                val dir = File(context.filesDir, IMAGE_DIR).also { it.mkdirs() }
                val file = File(dir, "${UUID.randomUUID()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    file.outputStream().use { output -> input.copyTo(output) }
                }
                file.absolutePath
            } catch (e: Exception) {
                null
            }
        }

        private fun FoodRecordEntity.toDomain() =
            FoodRecord(
                id = id,
                mealType = DomainMealType.valueOf(mealType.name),
                foodName = foodName,
                calories = calories,
                fat = fat,
                carbohydrate = carbohydrate,
                protein = protein,
                year = year,
                month = month,
                day = day,
                imagePath = imagePath,
            )

        private fun java.time.DayOfWeek.toDbDayOfWeek(): DbDayOfWeek =
            when (this) {
                java.time.DayOfWeek.MONDAY -> DbDayOfWeek.MON
                java.time.DayOfWeek.TUESDAY -> DbDayOfWeek.TUE
                java.time.DayOfWeek.WEDNESDAY -> DbDayOfWeek.WED
                java.time.DayOfWeek.THURSDAY -> DbDayOfWeek.THU
                java.time.DayOfWeek.FRIDAY -> DbDayOfWeek.FRI
                java.time.DayOfWeek.SATURDAY -> DbDayOfWeek.SAT
                java.time.DayOfWeek.SUNDAY -> DbDayOfWeek.SUN
            }

        companion object {
            private const val IMAGE_DIR = "food_images"
        }
    }
