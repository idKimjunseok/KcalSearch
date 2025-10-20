package com.black.api.call.adapter.convertor.response

import com.black.api.call.adapter.converter.response.HttpResponseLogCreator
import com.black.common.error.model.BaseHttpError
import com.google.gson.Gson
import kotlin.test.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoRule
import org.mockito.quality.Strictness
import org.robolectric.RobolectricTestRunner

/**
 * The unit test class of the [HttpResponseLogCreator].
 */
@RunWith(RobolectricTestRunner::class)
class HttpResponseLogCreatorTest {
    @get:Rule
    val mockitoRule: MockitoRule = MockitoJUnit.rule().strictness(Strictness.STRICT_STUBS)

    private lateinit var logCreator: HttpResponseLogCreator

    @Before
    fun setUp() {
        logCreator = HttpResponseLogCreator(Gson())
    }

    @Test
    fun `Test create`() {
        val response = BaseHttpError(
            timestamp = 1_663_055_793_523L,
            status = 500,
            error = "Internal Server Error",
            message = "The server has encountered a situation it does not know how to handle.",
            path = "user/login/idpw"
        )

        val logMessage = logCreator.create(response)

        val bodyJsonText = """
            |{
                |"timestamp":1663055793523,
                |"status":500,
                |"error":"Internal Server Error",
                |"message":"The server has encountered a situation it does not know how to handle.",
                |"path":"user/login/idpw"
            |}
        """.trimMargin().replace(oldValue = "\n", newValue = "")
        val expected = """
            ==========RESPONSE START==========
            BODY: $bodyJsonText
            ==========RESPONSE END==========
        """.trimIndent()
        assertEquals(expected, logMessage)
    }
}
