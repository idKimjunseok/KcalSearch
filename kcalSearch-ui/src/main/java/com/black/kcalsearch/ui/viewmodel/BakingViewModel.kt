package com.black.kcalsearch.ui.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.viewModelScope
import com.black.kcalsearch.domain.model.CalorieResult
import com.black.kcalsearch.domain.usecase.AnalyzeFoodWithBitmapUseCase
import com.black.kcalsearch.domain.usecase.AnalyzeFoodWithTextUseCase
import com.black.kcalsearch.domain.usecase.AnalyzeFoodWithUriUseCase
import com.black.kcalsearch.ui.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import javax.inject.Inject

@HiltViewModel
class BakingViewModel
    @Inject
    constructor(
        private val analyzeFoodWithBitmapUseCase: AnalyzeFoodWithBitmapUseCase,
        private val analyzeFoodWithUriUseCase: AnalyzeFoodWithUriUseCase,
        private val analyzeFoodWithTextUseCase: AnalyzeFoodWithTextUseCase,
    ) : BaseViewModel() {
        private val _uiState: MutableStateFlow<UiState> = MutableStateFlow(UiState.Initial)
        val uiState: StateFlow<UiState> = _uiState.asStateFlow()

        // 구조화된 분석 결과 (이미지·URI·텍스트 분석 공통)
        private val _analyzeResult: MutableStateFlow<CalorieResult?> = MutableStateFlow(null)
        val analyzeResult: StateFlow<CalorieResult?> = _analyzeResult.asStateFlow()

        // ── Bitmap 경로 (BakingScreen 호환) ──────────────────────────────────────

        fun analyzeFood(bitmap: Bitmap) {
            _uiState.value = UiState.Loading
            viewModelScope.launch(exceptionHandler) {
                try {
                    val bytes =
                        ByteArrayOutputStream()
                            .also { out ->
                                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                            }.toByteArray()
                    val result = analyzeFoodWithBitmapUseCase(bytes)
                    _analyzeResult.value = result
                    _uiState.value = UiState.Success(result.message)
                } catch (e: Exception) {
                    Log.e("BakingViewModel", "analyzeFood(bitmap) error: ${e.localizedMessage}")
                    _uiState.value = UiState.Error(e.localizedMessage)
                }
            }
        }

        // ── URI 경로 (갤러리 선택) ────────────────────────────────────────────────

        fun analyzeFoodFromUri(uriString: String) {
            _uiState.value = UiState.Loading
            viewModelScope.launch(exceptionHandler) {
                try {
                    val result = analyzeFoodWithUriUseCase(uriString)
                    _analyzeResult.value = result
                    _uiState.value = UiState.Success(result.message)
                } catch (e: Exception) {
                    Log.e("BakingViewModel", "analyzeFoodFromUri error: ${e.localizedMessage}")
                    _uiState.value = UiState.Error(e.localizedMessage)
                }
            }
        }

        // ── 텍스트 경로 (음식명 직접 입력) ───────────────────────────────────────

        fun analyzeFoodFromText(foodName: String) {
            if (foodName.isBlank()) return
            _uiState.value = UiState.Loading
            viewModelScope.launch(exceptionHandler) {
                try {
                    val result = analyzeFoodWithTextUseCase(foodName)
                    _analyzeResult.value = result
                    _uiState.value = UiState.Success(result.message)
                } catch (e: Exception) {
                    Log.e("BakingViewModel", "analyzeFoodFromText error: ${e.localizedMessage}")
                    _uiState.value = UiState.Error(e.localizedMessage)
                }
            }
        }

        // ── 상태 초기화 ───────────────────────────────────────────────────────────

        fun resetState() {
            _uiState.value = UiState.Initial
            _analyzeResult.value = null
        }
    }
