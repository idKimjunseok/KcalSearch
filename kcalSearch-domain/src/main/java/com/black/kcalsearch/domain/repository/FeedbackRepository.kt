package com.black.kcalsearch.domain.repository

interface FeedbackRepository {
    suspend fun send(message: String)
}
