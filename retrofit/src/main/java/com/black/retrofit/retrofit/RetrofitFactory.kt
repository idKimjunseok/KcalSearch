package com.black.retrofit.retrofit

import com.black.api.call.adapter.coroutine.CoroutineErrorHandlingCallAdapterFactory
import com.black.gson.skipDeserializeNull
import com.black.retrofit.client.OkHttpClientProvider
import com.black.retrofit.model.RetrofitKey
import com.black.retrofit.urlprovider.UrlProvider
import com.google.gson.Gson
import okhttp3.HttpUrl.Companion.toHttpUrl
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RetrofitFactory @Inject constructor(
    private val clientProvider: OkHttpClientProvider,
    private val urlProvider: UrlProvider
) {
    private val retrofitMap: MutableMap<RetrofitKey, Retrofit> = mutableMapOf()
    private val defaultGson: Gson = Gson().skipDeserializeNull()

    fun build(baseUrl: String = urlProvider.getApiUrl(), gson: Gson = defaultGson): Retrofit =
        retrofitMap.getOrPut(RetrofitKey(baseUrl, isCoroutine = true, gson)) {
            Retrofit.Builder()
                .baseUrl(baseUrl.toHttpUrl())
                .client(clientProvider.get())
                .addConverterFactory(GsonConverterFactory.create(gson))
                .addCallAdapterFactory(CoroutineErrorHandlingCallAdapterFactory(gson))
                .build()
        }
}
