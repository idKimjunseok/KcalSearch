package com.black.api.call.adapter.convertor.request.check

import com.black.api.call.adapter.converter.request.check.HttpRequestBodyPlainTextChecker
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import okio.Buffer
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoRule
import org.mockito.quality.Strictness
import org.robolectric.RobolectricTestRunner

/**
 * The unit test class of the [HttpRequestBodyPlainTextChecker].
 *
 * https://github.com/square/okhttp/blob/06644bb0507873e9a3b89d9107da537f1b140e91/okhttp-logging-interceptor/src/test/java/okhttp3/logging/HttpLoggingInterceptorTest.java#L648-L656
 */
@RunWith(RobolectricTestRunner::class)
class HttpRequestBodyPlainTextCheckerTest {
    @get:Rule
    val mockitoRule: MockitoRule = MockitoJUnit.rule().strictness(Strictness.STRICT_STUBS)

    private lateinit var plainTextChecker: HttpRequestBodyPlainTextChecker

    @Before
    fun setUp() {
        plainTextChecker = HttpRequestBodyPlainTextChecker()
    }

    @Test
    fun `Test isPlainText with plain text`() {
        val buffers = listOf(
            Buffer(),
            Buffer().writeUtf8(string = "abc"),
            Buffer().writeUtf8(string = "new\r\nlines"),
            Buffer().writeUtf8(string = "white\t space"),
            Buffer().writeByte(b = 0x80)
        )

        buffers.map(plainTextChecker::isPlainText).forEach(::assertTrue)
    }

    @Test
    fun `Test isPlainText with not plain text`() {
        val buffers = listOf(
            Buffer().writeByte(b = 0x00),
            Buffer().writeByte(b = 0xc0)
        )

        buffers.map(plainTextChecker::isPlainText).forEach(::assertFalse)
    }
}
