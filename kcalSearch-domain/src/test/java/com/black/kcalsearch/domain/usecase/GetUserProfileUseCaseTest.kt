package com.black.kcalsearch.domain.usecase

import com.black.kcalsearch.domain.model.Gender
import com.black.kcalsearch.domain.model.UserProfile
import com.black.kcalsearch.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class GetUserProfileUseCaseTest {
    private lateinit var repository: UserProfileRepository
    private lateinit var useCase: GetUserProfileUseCase

    @Before
    fun setUp() {
        repository = mock()
        useCase = GetUserProfileUseCase(repository)
    }

    @Test
    fun `invoke emits profile from repository`() =
        runTest {
            val profile =
                UserProfile(
                    nickname = "black",
                    age = 30,
                    gender = Gender.MALE,
                    heightCm = 175f,
                    weightKg = 70f,
                )
            whenever(repository.getProfile()).thenReturn(flowOf(profile))

            val result = useCase().first()

            assertEquals(profile, result)
        }

    @Test
    fun `invoke emits null when no profile is saved`() =
        runTest {
            whenever(repository.getProfile()).thenReturn(flowOf(null))

            val result = useCase().first()

            assertEquals(null, result)
        }
}
