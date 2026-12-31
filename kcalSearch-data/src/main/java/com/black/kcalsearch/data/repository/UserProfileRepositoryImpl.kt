package com.black.kcalsearch.data.repository

import com.black.kcalsearch.data.api.KcalSearchApi
import com.black.kcalsearch.database.dao.UserProfileDao
import com.black.kcalsearch.database.entity.UserProfileEntity
import com.black.kcalsearch.domain.model.UserProfile
import com.black.kcalsearch.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import com.black.kcalsearch.database.entity.Gender as DbGender
import com.black.kcalsearch.database.entity.SnsType as DbSnsType
import com.black.kcalsearch.domain.model.Gender as DomainGender

internal class UserProfileRepositoryImpl
    @Inject
    constructor(
        private val dao: UserProfileDao,
        private val api: KcalSearchApi,
    ) : UserProfileRepository {
        override fun getProfile(): Flow<UserProfile?> =
            dao.getProfile().map { entity -> entity?.toDomain() }

        override suspend fun save(profile: UserProfile) {
            val currentDailyCaloriesKcal = dao.getProfileOnce()?.dailyCaloriesKcal
            dao.upsert(
                profile.toEntity(
                    dailyCaloriesKcal = profile.dailyCaloriesKcal ?: currentDailyCaloriesKcal,
                ),
            )
        }

        override suspend fun refreshRecommendedDailyCalories(profile: UserProfile) {
            val dailyCaloriesKcal =
                api
                    .recommendDailyCalories(
                        age = profile.age,
                        gender = profile.gender.name,
                        weightKg = profile.weightKg,
                        heightCm = profile.heightCm,
                    ).dailyCaloriesKcal
                    .toInt()
            dao.updateDailyCaloriesKcal(dailyCaloriesKcal)
        }

        // ── 변환 ────────────────────────────────────────────────────────────────

        private fun UserProfileEntity.toDomain() =
            UserProfile(
                nickname = nickname,
                age = age,
                gender = DomainGender.valueOf(gender.name),
                heightCm = heightCm,
                weightKg = weightKg,
                dailyCaloriesKcal = dailyCaloriesKcal,
            )

        private fun UserProfile.toEntity(dailyCaloriesKcal: Int?) =
            UserProfileEntity(
                id = 1L,
                nickname = nickname,
                snsType = DbSnsType.NONE,
                age = age,
                gender = DbGender.valueOf(gender.name),
                heightCm = heightCm,
                weightKg = weightKg,
                dailyCaloriesKcal = dailyCaloriesKcal,
            )
    }
