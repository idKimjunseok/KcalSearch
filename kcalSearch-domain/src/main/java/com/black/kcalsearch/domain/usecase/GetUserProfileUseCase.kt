package com.black.kcalsearch.domain.usecase

import com.black.kcalsearch.domain.model.UserProfile
import com.black.kcalsearch.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetUserProfileUseCase @Inject constructor(
    private val repository: UserProfileRepository,
) {
    operator fun invoke(): Flow<UserProfile?> = repository.getProfile()
}
