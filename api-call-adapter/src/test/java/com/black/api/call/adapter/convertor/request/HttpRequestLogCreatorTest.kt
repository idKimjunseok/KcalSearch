package com.black.api.call.adapter.convertor.request

import com.black.api.call.adapter.converter.request.HttpRequestLogCreator
import com.black.api.call.adapter.converter.request.body.HttpRequestBodyLogCreator
import com.black.api.call.adapter.converter.request.body.HttpRequestHeaderLogCreator
import com.black.api.call.adapter.converter.request.check.SensitiveApiRequestChecker
import kotlin.test.assertEquals
import okhttp3.Headers
import okhttp3.HttpUrl
import okhttp3.Request
import okhttp3.RequestBody
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers.anyList
import org.mockito.Mock
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoRule
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.mockito.quality.Strictness
import org.robolectric.RobolectricTestRunner

/**
 * The unit test class of the [HttpRequestLogCreator].
 */
@RunWith(RobolectricTestRunner::class)
class HttpRequestLogCreatorTest {
    @get:Rule
    val mockitoRule: MockitoRule = MockitoJUnit.rule().strictness(Strictness.STRICT_STUBS)

    @Mock
    private lateinit var headerLogCreator: HttpRequestHeaderLogCreator

    @Mock
    private lateinit var bodyLogCreator: HttpRequestBodyLogCreator

    @Mock
    private lateinit var sensitiveApiRequestChecker: SensitiveApiRequestChecker

    private lateinit var logCreator: HttpRequestLogCreator

    @Before
    fun setUp() {
        logCreator = HttpRequestLogCreator(
            headerLogCreator,
            bodyLogCreator,
            sensitiveApiRequestChecker
        )
    }

    @Test
    fun `Test create if sensitive request`() {
        val url = mock<HttpUrl> {
            whenever(mock.toString()).doReturn(t = "https://dapi.kakao.com/v2/search/")
        }
        val headers = mock<Headers>()
        val request = mock<Request> {
            whenever(mock.url).doReturn(url)
            whenever(mock.method).doReturn(t = "POST")
            whenever(mock.headers).doReturn(headers)
        }
        whenever(headerLogCreator.create(any())).doReturn(t = "")
        whenever(sensitiveApiRequestChecker.isSensitiveApiRequest(anyList())).doReturn(t = true)

        val logMessage = logCreator.create(request)

        val expected = """
            ==========REQUEST START==========
            URL: https://dev-api.grip.show/user/login/idpw
            METHOD: POST
            HEADERS: 
            BODY: CENSORED_SENSITIVE_BODY
            ==========REQUEST END==========
        """.trimIndent()
        assertEquals(expected, logMessage)
        verify(request, times(numInvocations = 2)).url
        verify(request).headers
        verify(request).method
    }

    @Test
    fun `Test create if not sensitive request`() {
        val url = mock<HttpUrl> {
            whenever(mock.toString()).doReturn(t = "https://dev-api.grip.show/user/personal/info")
        }
        val headers = mock<Headers>()
        val body = mock<RequestBody>()
        val request = mock<Request> {
            whenever(mock.url).doReturn(url)
            whenever(mock.method).doReturn(t = "GET")
            whenever(mock.headers).doReturn(headers)
            whenever(mock.body).doReturn(body)
        }
        whenever(headerLogCreator.create(any())).doReturn(t = "")
        whenever(sensitiveApiRequestChecker.isSensitiveApiRequest(anyList())).doReturn(
            t = false
        )
        whenever(bodyLogCreator.create(anyOrNull())).doReturn(t = "BODY: REQUEST_BODY")

        val logMessage = logCreator.create(request)

        val expected = """
            ==========REQUEST START==========
            URL: https://dev-api.grip.show/user/personal/info
            METHOD: GET
            HEADERS: 
            BODY: REQUEST_BODY
            ==========REQUEST END==========
        """.trimIndent()
        assertEquals(expected, logMessage)
        verify(request, times(numInvocations = 2)).url
        verify(request).method
        verify(request).headers
        verify(bodyLogCreator).create(eq(body))
    }
}
