package com.black.kcalsearch.domain.usecase

import com.black.kcalsearch.domain.model.FoodImageSource
import com.black.kcalsearch.domain.repository.NutritionRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class AnalyzeFoodWithUriUseCaseTest {
    private lateinit var repository: NutritionRepository
    private lateinit var useCase: AnalyzeFoodWithUriUseCase

    @Before
    fun setUp() {
        repository = mock()
        useCase = AnalyzeFoodWithUriUseCase(repository)
    }

    @Test
    fun `invoke wraps uri string into FromUri and delegates to repository`() =
        runTest {
            val uriString = "content://media/food.jpg"
            val expected = fakeCalorieResult()
            whenever(repository.analyzeFood(eq(FoodImageSource.FromUri(uriString))))
                .thenReturn(expected)

            val result = useCase(uriString)

            assertEquals(expected, result)
        }
}
