package com.black.api.call.adapter.convertor.request.body

import com.black.api.call.adapter.converter.request.body.HttpRequestBodyLogCreator
import com.black.api.call.adapter.converter.request.check.HttpRequestBodyPlainTextChecker
import java.nio.charset.Charset
import kotlin.test.assertEquals
import okhttp3.FormBody
import okhttp3.Headers
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okio.Buffer
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockedConstruction
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoRule
import org.mockito.kotlin.any
import org.mockito.kotlin.argThat
import org.mockito.kotlin.doNothing
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.mockito.quality.Strictness
import org.robolectric.RobolectricTestRunner

/**
 * The unit test class of the [HttpRequestBodyLogCreator].
 */
@RunWith(RobolectricTestRunner::class)
class HttpRequestBodyLogCreatorTest {
    @get:Rule
    val mockitoRule: MockitoRule = MockitoJUnit.rule().strictness(Strictness.STRICT_STUBS)

    @Mock
    private lateinit var plainTextChecker: HttpRequestBodyPlainTextChecker

    private lateinit var bufferConstruction: MockedConstruction<Buffer>

    private lateinit var logCreator: HttpRequestBodyLogCreator

    @Before
    fun setUp() {
        bufferConstruction = Mockito.mockConstruction(Buffer::class.java) { mock, _ ->
            val jsonText = """
               { "name": "jongmin-kim" }
            """.trimIndent()
            whenever(mock.readString(any())).doReturn(jsonText)
        }

        logCreator = HttpRequestBodyLogCreator(plainTextChecker)
    }

    @After
    fun tearDown() = bufferConstruction.close()

    @Test
    fun `Test create if body is null`() {
        val logMessage = logCreator.create(body = null)

        assertEquals(expected = "", logMessage)
    }

    @Test
    fun `Test create if body is multipart body`() {
        val headers = mock<Headers> {
            whenever(mock.toString()).doReturn(t = "charset=utf-8")
        }
        val charset = mock<Charset>()
        val contentType = mock<MediaType> {
            whenever(mock.charset(any())).doReturn(charset)
        }
        val body = mock<RequestBody> {
            doNothing().whenever(mock).writeTo(any())
            whenever(mock.contentType()).doReturn(contentType)
        }
        val part = mock<MultipartBody.Part> {
            whenever(mock.body).doReturn(body)
            whenever(mock.headers).doReturn(headers)
        }
        val multipartBody = mock<MultipartBody> {
            whenever(mock.parts).doReturn(listOf(part))
        }
        whenever(plainTextChecker.isPlainText(any())).doReturn(t = false)

        val logMessage = logCreator.create(multipartBody)

        val expected = """
            TYPE: MULTIPART
            ==========PART START==========
            HEADERS: charset=utf-8
            BODY: NON_TEXT
            ==========PART END==========
        """.trimIndent()
        assertEquals(expected, logMessage)

        val buffer = bufferConstruction.constructed().first()
        verify(multipartBody).parts
        verify(part).body
        verify(part).headers
        verify(body).writeTo(eq(buffer))
        verify(body).contentType()
        verify(contentType).charset(argThat { name() == "UTF-8" })
        verify(plainTextChecker).isPlainText(eq(buffer))
    }

    @Test
    fun `Test create if body is form body`() {
        val charset = mock<Charset>()
        val contentType = mock<MediaType> {
            whenever(mock.charset(any())).doReturn(charset)
        }
        val formBody = mock<FormBody> {
            doNothing().whenever(mock).writeTo(any())
            whenever(mock.contentType()).doReturn(contentType)
        }
        whenever(plainTextChecker.isPlainText(any())).doReturn(t = true)

        val logMessage = logCreator.create(formBody)

        val expected = """
            TYPE: DEFAULT
            HEADERS: 
            BODY: { "name": "jongmin-kim" }
        """.trimIndent()
        assertEquals(expected, logMessage)

        val buffer = bufferConstruction.constructed().first()
        verify(formBody).writeTo(eq(buffer))
        verify(formBody).contentType()
        verify(contentType).charset(argThat { name() == "UTF-8" })
        verify(plainTextChecker).isPlainText(eq(buffer))
    }
}
