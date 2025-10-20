package com.black.common.error.converter

import android.content.Context
import com.black.common.error.model.BaseHttpException
import com.black.common.error.model.CommonException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException

internal class ErrorMessageConverterImpl(private val context: Context) : ErrorMessageConverter {
    override fun convert(throwable: Throwable): String = when (throwable) {
        is UnknownHostException,
        is NoRouteToHostException,
        is SocketTimeoutException,
        is ConnectException,
        is SSLHandshakeException -> "No Network Connection"


        is BaseHttpException -> throwable.getDisplayMessage(context)

        is CommonException -> throwable.message

        else -> "Unexpected error occurred"
    }
}
