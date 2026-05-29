package com.black.kcalsearch.domain.usecase

import com.black.kcalsearch.domain.model.FoodRecord
import com.black.kcalsearch.domain.repository.FoodRecordRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class GetTodayFoodRecordsUseCase @Inject constructor(
    private val repository: FoodRecordRepository,
) {
    operator fun invoke(): Flow<List<FoodRecord>> {
        val today = LocalDate.now()
        return repository.getByDate(today.year, today.monthValue, today.dayOfMonth)
    }
}
