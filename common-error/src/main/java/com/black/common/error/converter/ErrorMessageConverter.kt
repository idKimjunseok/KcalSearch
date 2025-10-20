package com.black.common.error.converter

interface ErrorMessageConverter {
    fun convert(throwable: Throwable): String
}
