package com.black.kcalsearch.ui.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.viewModelScope
import com.black.kcalsearch.domain.usecase.AnalyzeFoodWithBitmapUseCase
import com.black.kcalsearch.ui.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import javax.inject.Inject

@HiltViewModel
class BakingViewModel @Inject constructor(
    private val analyzeFoodWithBitmapUseCase: AnalyzeFoodWithBitmapUseCase
) : BaseViewModel() {
    private val _uiState: MutableStateFlow<UiState> =
        MutableStateFlow(UiState.Initial)
    val uiState: StateFlow<UiState> =
        _uiState.asStateFlow()

    fun analyzeFood(bitmap: Bitmap) {
        _uiState.value = UiState.Loading

        viewModelScope.launch(exceptionHandler) {
            try {
                val bytes = ByteArrayOutputStream().also { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                }.toByteArray()
                val result = analyzeFoodWithBitmapUseCase(bytes)
                _uiState.value = UiState.Success(result.toString())
            } catch (e: Exception) {
                Log.e("BakingViewModel", "Error: ${e.localizedMessage}")
                _uiState.value = UiState.Error(e.localizedMessage ?: "")
            }
        }
    }
}