package com.black.kcalsearch

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BakingViewModel : ViewModel() {
    private val _uiState: MutableStateFlow<UiState> =
        MutableStateFlow(UiState.Initial)
    val uiState: StateFlow<UiState> =
        _uiState.asStateFlow()

    val generativeModel =
        Firebase
            .ai(backend = GenerativeBackend.googleAI())
            .generativeModel("gemini-2.5-flash")

    fun sendPrompt(
        bitmap: Bitmap,
        promptText: String,
    ) {
        _uiState.value = UiState.Loading

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val prompt =
                    content {
                        image(bitmap)
                        text(promptText)
                    }
                val response = generativeModel.generateContent(prompt)

                response.text?.let { outputContent ->
                    Log.e("BakingViewModel", "outputContent: $outputContent")

                    _uiState.value = UiState.Success(outputContent)
                }
            } catch (e: Exception) {
                Log.e("BakingViewModel", "Error: ${e.localizedMessage}")
                _uiState.value = UiState.Error(e.localizedMessage ?: "")
            }
        }
    }
}
