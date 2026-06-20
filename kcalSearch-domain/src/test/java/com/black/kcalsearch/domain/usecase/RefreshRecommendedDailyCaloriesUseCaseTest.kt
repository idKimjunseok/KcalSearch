package com.black.kcalsearch.domain.usecase

import com.black.kcalsearch.domain.model.Gender
import com.black.kcalsearch.domain.model.UserProfile
import com.black.kcalsearch.domain.repository.UserProfileRepository
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class RefreshRecommendedDailyCaloriesUseCaseTest {
    private lateinit var repository: UserProfileRepository
    private lateinit var useCase: RefreshRecommendedDailyCaloriesUseCase

    @Before
    fun setUp() {
        repository = mock()
        useCase = RefreshRecommendedDailyCaloriesUseCase(repository)
    }

    @Test
    fun `invoke delegates profile to repository`() =
        runTest {
            val profile =
                UserProfile(
                    nickname = "black",
                    age = 30,
                    gender = Gender.MALE,
                    heightCm = 175f,
                    weightKg = 70f,
                )

            useCase(profile)

            verify(repository).refreshRecommendedDailyCalories(profile)
        }
}
