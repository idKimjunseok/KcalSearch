package com.black.kcalsearch.ui.viewmodel

import com.black.kcalsearch.domain.model.DetectedFoodItem
import com.black.kcalsearch.domain.model.FoodRecord
import com.black.kcalsearch.domain.model.Macros
import com.black.kcalsearch.domain.model.MealType
import com.black.kcalsearch.domain.repository.FoodRecordRepository
import com.black.kcalsearch.domain.usecase.SaveFoodRecordUseCase
import com.google.common.truth.Truth.assertThat
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class MeasureViewModelTest {
    private val repository = mockk<FoodRecordRepository>(relaxed = true)
    private val date = LocalDate.of(2026, 1, 7)
    private val items = listOf(DetectedFoodItem("rice", 0.9f, "", 300f, Macros(60f, 5f, 1f)))
    private lateinit var viewModel: MeasureViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        every { repository.getByDate(2026, 1, 7) } returns
            flowOf(listOf(record(MealType.LUNCH), record(MealType.LUNCH), record(MealType.DINNER)))
        viewModel =
            MeasureViewModel(SaveFoodRecordUseCase(repository), repository, mockk(relaxed = true))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `replacing a meal with records waits for confirmation`() {
        viewModel.save(items, MealType.LUNCH, date, imageUri = null, replaceExisting = true)

        assertThat(viewModel.replaceRequest.value?.existingCount).isEqualTo(2)
        assertThat(viewModel.saveState.value).isEqualTo(SaveState.Idle)
        verifySaved(MealType.LUNCH, replaceExisting = true, times = 0)

        viewModel.confirmReplace()

        assertThat(viewModel.replaceRequest.value).isNull()
        assertThat(viewModel.saveState.value).isEqualTo(SaveState.Success)
        verifySaved(MealType.LUNCH, replaceExisting = true, times = 1)
    }

    @Test
    fun `cancelling keeps the existing records`() {
        viewModel.save(items, MealType.LUNCH, date, imageUri = null, replaceExisting = true)
        viewModel.cancelReplace()
        viewModel.confirmReplace()

        assertThat(viewModel.replaceRequest.value).isNull()
        coVerify(exactly = 0) {
            repository.save(any(), any(), any(), any(), any(), any(), any())
        }
    }

    @Test
    fun `an empty meal or a normal save is stored without asking`() {
        viewModel.save(items, MealType.SNACK, date, imageUri = null, replaceExisting = true)
        verifySaved(MealType.SNACK, replaceExisting = false, times = 1)

        viewModel.save(items, MealType.LUNCH, date, imageUri = null, replaceExisting = false)
        verifySaved(MealType.LUNCH, replaceExisting = false, times = 1)
        assertThat(viewModel.replaceRequest.value).isNull()
    }

    private fun verifySaved(
        mealType: MealType,
        replaceExisting: Boolean,
        times: Int,
    ) = coVerify(exactly = times) {
        repository.save(items, mealType, 2026, 1, 7, null, replaceExisting)
    }

    private fun record(mealType: MealType) =
        FoodRecord(
            id = 0,
            mealType = mealType,
            foodName = "old",
            calories = 100,
            fat = 0f,
            carbohydrate = 0f,
            protein = 0f,
            year = 2026,
            month = 1,
            day = 7,
        )
}
