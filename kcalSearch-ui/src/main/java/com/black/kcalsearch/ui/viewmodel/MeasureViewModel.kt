package com.black.kcalsearch.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.black.kcalsearch.domain.model.DetectedFoodItem
import com.black.kcalsearch.domain.model.MealType
import com.black.kcalsearch.domain.usecase.SaveFoodRecordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SaveState {
    object Idle : SaveState

    object Saving : SaveState

    object Success : SaveState

    data class Error(
        val message: String,
    ) : SaveState
}

@HiltViewModel
class MeasureViewModel
    @Inject
    constructor(
        private val saveFoodRecordUseCase: SaveFoodRecordUseCase,
    ) : ViewModel() {
        private val _saveState: MutableStateFlow<SaveState> = MutableStateFlow(SaveState.Idle)
        val saveState: StateFlow<SaveState> = _saveState.asStateFlow()

        fun save(
            items: List<DetectedFoodItem>,
            mealType: MealType,
            year: Int,
            month: Int,
            day: Int,
        ) {
            if (items.isEmpty()) return
            _saveState.value = SaveState.Saving
            viewModelScope.launch {
                runCatching {
                    saveFoodRecordUseCase(items, mealType, year, month, day)
                }.onSuccess {
                    _saveState.value = SaveState.Success
                }.onFailure { e ->
                    _saveState.value = SaveState.Error(e.localizedMessage ?: "저장에 실패했습니다.")
                }
            }
        }

        fun resetSaveState() {
            _saveState.value = SaveState.Idle
        }
    }
