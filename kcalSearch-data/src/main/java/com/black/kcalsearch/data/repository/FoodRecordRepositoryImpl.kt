package com.black.kcalsearch.data.repository

import com.black.kcalsearch.data.image.FoodImageStore
import com.black.kcalsearch.database.dao.FoodRecordDao
import com.black.kcalsearch.database.entity.FoodRecordEntity
import com.black.kcalsearch.domain.model.DetectedFoodItem
import com.black.kcalsearch.domain.model.FoodRecord
import com.black.kcalsearch.domain.repository.FoodRecordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import kotlin.math.roundToInt
import com.black.kcalsearch.database.entity.DayOfWeek as DbDayOfWeek
import com.black.kcalsearch.database.entity.MealType as DbMealType
import com.black.kcalsearch.domain.model.MealType as DomainMealType

internal class FoodRecordRepositoryImpl
    @Inject
    constructor(
        private val dao: FoodRecordDao,
        private val imageStore: FoodImageStore,
    ) : FoodRecordRepository {
        override suspend fun save(
            items: List<DetectedFoodItem>,
            mealType: DomainMealType,
            year: Int,
            month: Int,
            day: Int,
            imageUri: String?,
            replaceExisting: Boolean,
        ) {
            val dbMealType = DbMealType.valueOf(mealType.name)
            val dbDayOfWeek = LocalDate.of(year, month, day).dayOfWeek.toDbDayOfWeek()
            val imagePath = imageUri?.let { imageStore.save(it) }
            val records =
                items.map { item ->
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
                    )
                }

            if (replaceExisting) {
                val replaced = dao.replaceMeal(year, month, day, dbMealType, records)
                imageStore.delete(replaced.mapNotNull { it.imagePath }.distinct())
            } else {
                dao.insertAll(records)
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
    }
