package com.black.kcalsearch.ui.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.black.kcalsearch.domain.model.Gender
import com.black.kcalsearch.domain.model.UserProfile
import com.black.kcalsearch.domain.usecase.GetUserProfileUseCase
import com.black.kcalsearch.domain.usecase.RefreshRecommendedDailyCaloriesUseCase
import com.black.kcalsearch.domain.usecase.SaveUserProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

@Immutable
data class MyInfoUiState(
    val isLoading: Boolean = true,
    val profile: UserProfile? = null,
    val isSaving: Boolean = false,
    val saveError: String? = null,
)

@HiltViewModel
class UserProfileViewModel @Inject constructor(
    private val getProfileUseCase: GetUserProfileUseCase,
    private val saveProfileUseCase: SaveUserProfileUseCase,
    private val refreshRecommendedDailyCaloriesUseCase: RefreshRecommendedDailyCaloriesUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyInfoUiState())
    val uiState: StateFlow<MyInfoUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getProfileUseCase().collect { profile ->
                _uiState.update { it.copy(isLoading = false, profile = profile) }
            }
        }
    }

    fun save(
        nickname: String,
        age: Int,
        gender: Gender,
        heightCm: Float?,
        weightKg: Float?,
    ) {
        _uiState.update { it.copy(isSaving = true, saveError = null) }
        viewModelScope.launch {
            val profile = UserProfile(
                nickname = nickname,
                age      = age,
                gender   = gender,
                heightCm = heightCm,
                weightKg = weightKg,
                dailyCaloriesKcal = _uiState.value.profile?.dailyCaloriesKcal,
            )

            // 1단계: DB 저장 — 취소 가능, UI 즉시 반응
            val saveResult = runCatching { saveProfileUseCase(profile) }
            if (saveResult.isFailure) {
                _uiState.update {
                    it.copy(isSaving = false, saveError = saveResult.exceptionOrNull()?.localizedMessage)
                }
                return@launch
            }
            _uiState.update { it.copy(isSaving = false) }

            // 2단계: 권장 칼로리 API — NonCancellable로 화면 종료에도 살아남음
            withContext(NonCancellable) {
                runCatching { refreshRecommendedDailyCaloriesUseCase(profile) }
                    .onFailure {
                        Timber.tag(TAG).e(it, "Failed to refresh recommended daily calories")
                    }
            }
        }
    }

    fun clearSaveError() {
        _uiState.update { it.copy(saveError = null) }
    }

    private companion object {
        const val TAG = "UserProfileViewModel"
    }
}
