package com.black.kcalsearch.ui.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.black.kcalsearch.domain.usecase.SendFeedbackUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

const val FEEDBACK_MIN_LENGTH = 30

@Immutable
data class FeedbackUiState(
    val message: String = "",
    val isSending: Boolean = false,
    val sendError: String? = null,
    val sendSuccess: Boolean = false,
) {
    val canSend: Boolean
        get() = message.length >= FEEDBACK_MIN_LENGTH && !isSending
}

@HiltViewModel
class FeedbackViewModel
    @Inject
    constructor(
        private val sendFeedbackUseCase: SendFeedbackUseCase,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(FeedbackUiState())
        val uiState: StateFlow<FeedbackUiState> = _uiState.asStateFlow()

        fun updateMessage(message: String) {
            _uiState.update { it.copy(message = message) }
        }

        fun send() {
            val message = _uiState.value.message
            if (message.length < FEEDBACK_MIN_LENGTH) return

            _uiState.update { it.copy(isSending = true, sendError = null) }
            viewModelScope.launch {
                val result = runCatching { sendFeedbackUseCase(message) }
                _uiState.update {
                    if (result.isSuccess) {
                        it.copy(isSending = false, sendSuccess = true)
                    } else {
                        it.copy(
                            isSending = false,
                            sendError = result.exceptionOrNull()?.localizedMessage,
                        )
                    }
                }
            }
        }
    }
