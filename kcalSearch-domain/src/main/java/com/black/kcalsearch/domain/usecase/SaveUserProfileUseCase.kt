package com.black.kcalsearch.domain.usecase

import com.black.kcalsearch.domain.model.UserProfile
import com.black.kcalsearch.domain.repository.UserProfileRepository
import javax.inject.Inject

class SaveUserProfileUseCase @Inject constructor(
    private val repository: UserProfileRepository,
) {
    suspend operator fun invoke(profile: UserProfile) = repository.save(profile)
}
