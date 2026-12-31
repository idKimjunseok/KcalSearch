package com.black.api.call.adapter.convertor

import com.black.api.call.adapter.converter.HttpLogCreator
import com.black.api.call.adapter.converter.request.HttpRequestLogCreator
import com.black.api.call.adapter.converter.response.HttpResponseLogCreator
import com.black.common.error.model.BaseHttpError
import kotlin.test.assertEquals
import okhttp3.Request
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoRule
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.mockito.quality.Strictness
import org.robolectric.RobolectricTestRunner

/**
 * The unit test class of the [HttpLogCreator].
 */
@RunWith(RobolectricTestRunner::class)
class HttpLogCreatorTest {
    @get:Rule
    val mockitoRule: MockitoRule = MockitoJUnit.rule().strictness(Strictness.STRICT_STUBS)

    @Mock
    private lateinit var requestLogCreator: HttpRequestLogCreator

    @Mock
    private lateinit var responseLogCreator: HttpResponseLogCreator

    private lateinit var logCreator: HttpLogCreator

    @Before
    fun setUp() {
        logCreator = HttpLogCreator(requestLogCreator, responseLogCreator)
    }

    @Test
    fun `Test create`() {
        whenever(requestLogCreator.create(any())).doReturn(t = "REQUEST_LOG_MESSAGE")
        whenever(responseLogCreator.create(any())).doReturn(t = "RESPONSE_LOG_MESSAGE")

        val request = mock<Request>()
        val response = mock<BaseHttpError>()

        val logMessage = logCreator.create(request, response)

        assertEquals(expected = "\nREQUEST_LOG_MESSAGE\nRESPONSE_LOG_MESSAGE\n", logMessage)
        verify(requestLogCreator).create(eq(request))
        verify(responseLogCreator).create(eq(response))
    }
}
