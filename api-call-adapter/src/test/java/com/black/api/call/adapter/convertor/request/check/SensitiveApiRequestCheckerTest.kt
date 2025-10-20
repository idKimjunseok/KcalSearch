package com.black.api.call.adapter.convertor.request.check

import com.black.api.call.adapter.converter.request.check.SensitiveApiRequestChecker
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoRule
import org.mockito.quality.Strictness
import org.robolectric.RobolectricTestRunner

/**
 * The unit test class of the [SensitiveApiRequestChecker].
 */
@RunWith(RobolectricTestRunner::class)
class SensitiveApiRequestCheckerTest {
    @get:Rule
    val mockitoRule: MockitoRule = MockitoJUnit.rule().strictness(Strictness.STRICT_STUBS)

    private lateinit var sensitiveApiRequestChecker: SensitiveApiRequestChecker

    @Before
    fun setUp() {
        sensitiveApiRequestChecker = SensitiveApiRequestChecker()
    }

    @Test
    fun `Test isSensitiveApiRequest with sensitive API paths`() {
        val isSensitive =
            sensitiveApiRequestChecker.isSensitiveApiRequest(listOf("user", "login", "idpw"))

        assertTrue(isSensitive)
    }

    @Test
    fun `Test isSensitiveApiRequest with not sensitive API paths`() {
        val isSensitive =
            sensitiveApiRequestChecker.isSensitiveApiRequest(listOf("sns", "userinfo"))

        assertFalse(isSensitive)
    }
}
