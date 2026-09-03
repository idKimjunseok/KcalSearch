package com.black.kcalsearch.data.repository

import com.black.kcalsearch.data.api.KcalSearchApi
import com.black.kcalsearch.data.model.FeedbackRequestDto
import com.black.kcalsearch.domain.repository.FeedbackRepository
import javax.inject.Inject

internal class FeedbackRepositoryImpl
    @Inject
    constructor(
        private val api: KcalSearchApi,
    ) : FeedbackRepository {
        override suspend fun send(message: String) {
            api.sendFeedback(FeedbackRequestDto(message = message))
        }
    }
