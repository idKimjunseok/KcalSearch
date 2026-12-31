package com.black.api.call.adapter.convertor

import android.content.Context
import com.black.api.call.adapter.converter.HttpExceptionConverter
import com.black.api.call.adapter.converter.HttpLogCreator
import com.black.common.error.model.BaseHttpError
import com.black.common.error.model.BaseHttpException
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import java.io.Reader
import kotlin.test.assertEquals
import kotlin.test.assertIs
import okhttp3.Request
import okhttp3.ResponseBody
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoRule
import org.mockito.kotlin.any
import org.mockito.kotlin.argThat
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.mockito.quality.Strictness
import org.robolectric.RobolectricTestRunner
import retrofit2.Response

/**
 * The unit test class of the [HttpExceptionConverter].
 */
@RunWith(RobolectricTestRunner::class)
class HttpExceptionConverterTest {
    @get:Rule
    val mockitoRule: MockitoRule = MockitoJUnit.rule().strictness(Strictness.STRICT_STUBS)

    @Mock
    private lateinit var logCreator: HttpLogCreator

    @Mock
    private lateinit var gson: Gson

    private lateinit var converter: HttpExceptionConverter

    @Before
    fun setUp() {
        converter = HttpExceptionConverter(logCreator, gson)
    }

    @Test
    fun `Test convert if throwable isn't Retrofit2HttpException`() {
        val request = mock<Request>()
        val t = mock<Exception>()

        val throwable = converter.covert(request, t)

        assertEquals(t, throwable)
    }

    @Test
    fun `Test convert if throws JsonSyntaxException`() {
        val context = mock<Context>()
        val charStream = mock<Reader>()
        val errorBody = mock<ResponseBody> {
            whenever(mock.charStream()).doReturn(charStream)
        }
        val response = mock<Response<Any>> {
            whenever(mock.errorBody()).doReturn(errorBody)
        }
        val t = mock<retrofit2.HttpException> {
            whenever(mock.response()).doReturn(response)
            whenever(mock.code()).doReturn(t = 500)
            whenever(mock.message()).doReturn(t = "errorMessage")
        }
        whenever(gson.fromJson(any<Reader>(), any<Class<BaseHttpError>>()))
            .doThrow(JsonSyntaxException::class)
        whenever(logCreator.create(any(), any())).doReturn(t = "logMessage")
        val request = mock<Request>()

        val throwable = converter.covert(request, t)

        with(assertIs<BaseHttpException>(throwable)) {
            assertEquals(expected = 500, responseCode)
            assertEquals(expected = "logMessage", message)
            assertEquals(expected = "errorMessage", getDisplayMessage(context))
        }
        verify(t).response()
        verify(response).errorBody()
        verify(errorBody).charStream()
        verify(gson).fromJson(eq(charStream), eq(BaseHttpError::class.java))
        verify(t, times(numInvocations = 3)).code()
        verify(t).message()
        verify(logCreator).create(
            eq(request),
            argThat { status == 500 && message == "errorMessage" }
        )
    }

    @Test
    fun `Test convert if don't throw any exceptions`() {
        val context = mock<Context>()
        val charStream = mock<Reader>()
        val errorBody = mock<ResponseBody> {
            whenever(mock.charStream()).doReturn(charStream)
        }
        val response = mock<Response<Any>> {
            whenever(mock.errorBody()).doReturn(errorBody)
        }
        val t = mock<retrofit2.HttpException> {
            whenever(mock.response()).doReturn(response)
            whenever(mock.code()).doReturn(t = 500)
        }
        val gripHttpError = mock<BaseHttpError> {
            whenever(mock.message).doReturn("errorMessage")
        }
        whenever(gson.fromJson(any<Reader>(), any<Class<BaseHttpError>>())).doReturn(gripHttpError)
        whenever(logCreator.create(any(), any())).doReturn(t = "logMessage")
        val request = mock<Request>()

        val throwable = converter.covert(request, t)

        with(assertIs<BaseHttpException>(throwable)) {
            assertEquals(expected = 500, responseCode)
            assertEquals(expected = "logMessage", message)
            assertEquals(expected = "errorMessage", getDisplayMessage(context))
        }
        verify(t).response()
        verify(response).errorBody()
        verify(errorBody).charStream()
        verify(gson).fromJson(eq(charStream), eq(BaseHttpError::class.java))
        verify(logCreator).create(eq(request), eq(gripHttpError))
    }
}
