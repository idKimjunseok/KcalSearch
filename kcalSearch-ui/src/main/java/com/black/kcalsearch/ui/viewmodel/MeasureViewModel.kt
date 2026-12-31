package com.black.kcalsearch.ui.viewmodel

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.black.common.error.coroutine.runSuspendCatching
import com.black.kcalsearch.domain.model.DetectedFoodItem
import com.black.kcalsearch.domain.model.MealType
import com.black.kcalsearch.domain.repository.FoodRecordRepository
import com.black.kcalsearch.domain.usecase.SaveFoodRecordUseCase
import com.black.kcalsearch.ui.ads.InterstitialAdManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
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

data class SaveRequest(
    val items: List<DetectedFoodItem>,
    val mealType: MealType,
    val date: LocalDate,
    val imageUri: String?,
    /** 저장할 날짜·끼니에 이미 있어서 교체될 기록 수. */
    val existingCount: Int,
)

@HiltViewModel
class MeasureViewModel
    @Inject
    constructor(
        private val saveFoodRecordUseCase: SaveFoodRecordUseCase,
        private val foodRecordRepository: FoodRecordRepository,
        private val interstitialAdManager: InterstitialAdManager,
    ) : ViewModel() {
        private val _saveState: MutableStateFlow<SaveState> = MutableStateFlow(SaveState.Idle)
        val saveState: StateFlow<SaveState> = _saveState.asStateFlow()

        /** 기존 기록 교체 확인을 기다리는 저장 요청. null이면 확인창을 띄우지 않는다. */
        private val _replaceRequest: MutableStateFlow<SaveRequest?> = MutableStateFlow(null)
        val replaceRequest: StateFlow<SaveRequest?> = _replaceRequest.asStateFlow()

        /**
         * 음식 분석 API 응답을 기다리는 동안 노출할 전면 광고를 표시한다.
         * Activity는 표시 시점에만 전달받아 사용하고 보관하지 않는다.
         */
        fun showAnalysisWaitAd(activity: Activity) {
            interstitialAdManager.showAd(activity)
        }

        /** With [replaceExisting], asks first when that meal already has records on that date. */
        fun save(
            items: List<DetectedFoodItem>,
            mealType: MealType,
            date: LocalDate,
            imageUri: String?,
            replaceExisting: Boolean,
        ) {
            if (items.isEmpty()) return
            launchSaving {
                val existingCount = if (replaceExisting) countRecords(mealType, date) else 0
                val request = SaveRequest(items, mealType, date, imageUri, existingCount)
                if (existingCount > 0) {
                    _replaceRequest.value = request
                    SaveState.Idle
                } else {
                    persist(request)
                }
            }
        }

        fun confirmReplace() {
            val request = _replaceRequest.value ?: return
            _replaceRequest.value = null
            launchSaving { persist(request) }
        }

        fun cancelReplace() {
            _replaceRequest.value = null
        }

        fun resetSaveState() {
            _saveState.value = SaveState.Idle
        }

        private fun launchSaving(block: suspend () -> SaveState) {
            _saveState.value = SaveState.Saving
            viewModelScope.launch {
                _saveState.value =
                    runSuspendCatching { block() }
                        .getOrElse { SaveState.Error(it.localizedMessage) }
            }
        }

        private suspend fun countRecords(
            mealType: MealType,
            date: LocalDate,
        ): Int =
            foodRecordRepository
                .getByDate(date.year, date.monthValue, date.dayOfMonth)
                .first()
                .count { it.mealType == mealType }

        private suspend fun persist(request: SaveRequest): SaveState {
            saveFoodRecordUseCase(
                items = request.items,
                mealType = request.mealType,
                year = request.date.year,
                month = request.date.monthValue,
                day = request.date.dayOfMonth,
                imageUri = request.imageUri,
                replaceExisting = request.existingCount > 0,
            )
            return SaveState.Success
        }
    }
