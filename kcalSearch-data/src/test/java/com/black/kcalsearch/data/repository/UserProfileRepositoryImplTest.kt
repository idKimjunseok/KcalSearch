package com.black.kcalsearch.data.repository

import com.black.kcalsearch.data.api.KcalSearchApi
import com.black.kcalsearch.data.model.DailyCaloriesRecommendationDto
import com.black.kcalsearch.database.dao.UserProfileDao
import com.black.kcalsearch.database.entity.UserProfileEntity
import com.black.kcalsearch.domain.model.Gender
import com.black.kcalsearch.domain.model.UserProfile
import com.black.kcalsearch.database.entity.Gender as DbGender
import com.black.kcalsearch.database.entity.SnsType as DbSnsType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class UserProfileRepositoryImplTest {
    private lateinit var dao: UserProfileDao
    private lateinit var api: KcalSearchApi
    private lateinit var repository: UserProfileRepositoryImpl

    @Before
    fun setUp() {
        dao = mock()
        api = mock()
        repository = UserProfileRepositoryImpl(dao, api)
    }

    @Test
    fun `getProfile maps entity to domain`() =
        runTest {
            val entity =
                UserProfileEntity(
                    nickname = "black",
                    snsType = DbSnsType.NONE,
                    age = 30,
                    gender = DbGender.MALE,
                    heightCm = 175f,
                    weightKg = 70f,
                    dailyCaloriesKcal = 2000,
                )
            whenever(dao.getProfile()).thenReturn(flowOf(entity))

            val result = repository.getProfile().first()

            assertEquals(
                UserProfile(
                    nickname = "black",
                    age = 30,
                    gender = Gender.MALE,
                    heightCm = 175f,
                    weightKg = 70f,
                    dailyCaloriesKcal = 2000,
                ),
                result,
            )
        }

    @Test
    fun `getProfile emits null when no entity is saved`() =
        runTest {
            whenever(dao.getProfile()).thenReturn(flowOf(null))

            val result = repository.getProfile().first()

            assertNull(result)
        }

    @Test
    fun `save preserves existing dailyCaloriesKcal when profile has none`() =
        runTest {
            val existing =
                UserProfileEntity(
                    nickname = "old",
                    snsType = DbSnsType.NONE,
                    age = 20,
                    gender = DbGender.FEMALE,
                    dailyCaloriesKcal = 1800,
                )
            whenever(dao.getProfileOnce()).thenReturn(existing)
            val profile =
                UserProfile(
                    nickname = "black",
                    age = 30,
                    gender = Gender.MALE,
                    heightCm = 175f,
                    weightKg = 70f,
                    dailyCaloriesKcal = null,
                )

            repository.save(profile)

            verify(dao).upsert(
                UserProfileEntity(
                    id = 1L,
                    nickname = "black",
                    snsType = DbSnsType.NONE,
                    age = 30,
                    gender = DbGender.MALE,
                    heightCm = 175f,
                    weightKg = 70f,
                    dailyCaloriesKcal = 1800,
                ),
            )
        }

    @Test
    fun `save overrides existing dailyCaloriesKcal when profile provides one`() =
        runTest {
            whenever(dao.getProfileOnce()).thenReturn(null)
            val profile =
                UserProfile(
                    nickname = "black",
                    age = 30,
                    gender = Gender.FEMALE,
                    heightCm = null,
                    weightKg = null,
                    dailyCaloriesKcal = 2200,
                )

            repository.save(profile)

            verify(dao).upsert(
                UserProfileEntity(
                    id = 1L,
                    nickname = "black",
                    snsType = DbSnsType.NONE,
                    age = 30,
                    gender = DbGender.FEMALE,
                    heightCm = null,
                    weightKg = null,
                    dailyCaloriesKcal = 2200,
                ),
            )
        }

    @Test
    fun `refreshRecommendedDailyCalories fetches from api and updates dao`() =
        runTest {
            val profile =
                UserProfile(
                    nickname = "black",
                    age = 30,
                    gender = Gender.MALE,
                    heightCm = 175f,
                    weightKg = 70f,
                )
            whenever(
                api.recommendDailyCalories(
                    age = eq(30),
                    gender = eq("MALE"),
                    weightKg = eq(70f),
                    heightCm = eq(175f),
                ),
            ).thenReturn(DailyCaloriesRecommendationDto(dailyCaloriesKcal = 2150.7))

            repository.refreshRecommendedDailyCalories(profile)

            verify(dao).updateDailyCaloriesKcal(2150)
        }
}
