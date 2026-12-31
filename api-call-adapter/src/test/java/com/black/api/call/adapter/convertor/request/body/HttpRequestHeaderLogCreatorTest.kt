package com.black.api.call.adapter.convertor.request.body

import com.black.api.call.adapter.converter.request.body.HttpRequestHeaderLogCreator
import kotlin.test.assertEquals
import okhttp3.Headers
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoRule
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.mockito.quality.Strictness
import org.robolectric.RobolectricTestRunner

/**
 * The unit test class of the [HttpRequestHeaderLogCreator].
 */
@RunWith(RobolectricTestRunner::class)
class HttpRequestHeaderLogCreatorTest {
    @get:Rule
    val mockitoRule: MockitoRule = MockitoJUnit.rule().strictness(Strictness.STRICT_STUBS)

    private lateinit var logCreator: HttpRequestHeaderLogCreator

    @Before
    fun setUp() {
        logCreator = HttpRequestHeaderLogCreator()
    }

    @Test
    fun `Test create`() {
        val headers = mock<Headers> {
            whenever(mock.toString()).doReturn(t = "application/json")
        }

        val logMessage = logCreator.create(headers)

        assertEquals(expected = "application/json", logMessage)
    }
}
