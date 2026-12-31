package com.black.retrofit.model

import com.google.gson.Gson

internal data class RetrofitKey(val baseUrl: String, val isCoroutine: Boolean, val gson: Gson)
