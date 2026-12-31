package com.black.kcalsearch.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.black.kcalsearch.domain.repository.OnboardingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class OnboardingRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : OnboardingRepository {

    override fun hasSeenOnboarding(): Flow<Boolean> =
        dataStore.data.map { it[KEY_SEEN] ?: false }

    override suspend fun markOnboardingSeen() {
        dataStore.edit { it[KEY_SEEN] = true }
    }

    companion object {
        private val KEY_SEEN = booleanPreferencesKey("onboarding_seen")
    }
}
