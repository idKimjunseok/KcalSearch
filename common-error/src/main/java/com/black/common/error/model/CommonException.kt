package com.black.common.error.model

data class CommonException(override val message: String) : RuntimeException(message)
