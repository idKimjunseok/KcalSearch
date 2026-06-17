package com.black.kcalsearch.ui.viewmodel

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.black.kcalsearch.domain.model.DetectedFoodItem
import com.black.kcalsearch.domain.model.MealType
import com.black.kcalsearch.domain.usecase.SaveFoodRecordUseCase
import com.black.kcalsearch.ui.ads.InterstitialAdManager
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

    /**
     * message가 null이면 UI에서 기본 오류 메시지(R.string.error_save_failed_default)로 fallback.
     * ViewModel은 Context를 받지 않으므로 리소스 해석은 UI 책임.
     */
    data class Error(
        val message: String?,
    ) : SaveState
}

@HiltViewModel
class MeasureViewModel
    @Inject
    constructor(
        private val saveFoodRecordUseCase: SaveFoodRecordUseCase,
        private val interstitialAdManager: InterstitialAdManager,
    ) : ViewModel() {
        private val _saveState: MutableStateFlow<SaveState> = MutableStateFlow(SaveState.Idle)
        val saveState: StateFlow<SaveState> = _saveState.asStateFlow()

        /**
         * 음식 분석 API 응답을 기다리는 동안 노출할 전면 광고를 표시한다.
         * Activity는 표시 시점에만 전달받아 사용하고 보관하지 않는다.
         */
        fun showAnalysisWaitAd(activity: Activity) {
            interstitialAdManager.showAd(activity)
        }

        fun save(
            items: List<DetectedFoodItem>,
            mealType: MealType,
            year: Int,
            month: Int,
            day: Int,
            imageUri: String? = null,
        ) {
            if (items.isEmpty()) return
            _saveState.value = SaveState.Saving
            viewModelScope.launch {
                runCatching {
                    saveFoodRecordUseCase(items, mealType, year, month, day, imageUri)
                }.onSuccess {
                    _saveState.value = SaveState.Success
                }.onFailure { e ->
                    _saveState.value = SaveState.Error(e.localizedMessage)
                }
            }
        }

        fun resetSaveState() {
            _saveState.value = SaveState.Idle
        }
    }
