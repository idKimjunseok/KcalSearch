package com.black.kcalsearch.domain.usecase

import com.black.kcalsearch.domain.repository.NutritionRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class AnalyzeFoodWithTextUseCaseTest {
    private lateinit var repository: NutritionRepository
    private lateinit var useCase: AnalyzeFoodWithTextUseCase

    @Before
    fun setUp() {
        repository = mock()
        useCase = AnalyzeFoodWithTextUseCase(repository)
    }

    @Test
    fun `invoke delegates food name to repository`() =
        runTest {
            val expected = fakeCalorieResult()
            whenever(repository.analyzeFoodFromText("kimchi fried rice")).thenReturn(expected)

            val result = useCase("kimchi fried rice")

            assertEquals(expected, result)
        }
}
