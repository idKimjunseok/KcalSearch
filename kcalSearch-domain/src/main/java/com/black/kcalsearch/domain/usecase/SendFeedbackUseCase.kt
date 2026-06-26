package com.black.kcalsearch.domain.usecase

import com.black.kcalsearch.domain.repository.FeedbackRepository
import javax.inject.Inject

class SendFeedbackUseCase @Inject constructor(
    private val repository: FeedbackRepository,
) {
    suspend operator fun invoke(message: String) = repository.send(message)
}
