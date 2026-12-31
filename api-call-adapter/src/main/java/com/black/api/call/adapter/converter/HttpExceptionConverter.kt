package com.black.api.call.adapter.converter

import com.black.common.error.model.BaseHttpError
import com.black.common.error.model.BaseHttpException
import com.black.common.error.model.PassObject
import com.google.gson.Gson
import okhttp3.Request
import retrofit2.HttpException
import timber.log.Timber

class HttpExceptionConverter(
    private val logCreator: HttpLogCreator = HttpLogCreator(),
    private val gson: Gson
) {
    fun covert(request: Request, t: Throwable): Throwable {
        if (t !is HttpException) return t

        var logMessage: String
        var errorMessage: String
        var passObj: PassObject? = null

        try {
            val error = t.toError()
            logMessage = logCreator.create(request, error)
            errorMessage = error.message
            passObj = error.passObj
        } catch (ignored: Exception) {
            logMessage = t.message ?: t.message()
            errorMessage = logMessage

            Timber.tag(TAG).e("intercept code=${t.code()}, message=$errorMessage")
        }

        return BaseHttpException(t.code(), logMessage, errorMessage, passObj)
    }

    private fun HttpException.toError(): BaseHttpError = try {
        val charStream = response()?.errorBody()?.charStream()
        gson.fromJson(charStream, BaseHttpError::class.java)
    } catch (e: Exception) {
        Timber.tag(TAG).e("toError code=${code()}, message=${e.message}")
        toDefaultError()
    }

    private fun HttpException.toDefaultError(): BaseHttpError =
        BaseHttpError(status = code(), message = message())

    companion object {
        private const val TAG: String = "BaseHttpException"
    }
}
