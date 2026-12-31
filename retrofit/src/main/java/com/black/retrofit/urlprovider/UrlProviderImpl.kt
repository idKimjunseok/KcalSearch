package com.black.retrofit.urlprovider

internal class UrlProviderImpl : UrlProvider {
    override fun getApiUrl(): String = BASE_URL

    companion object {
        private const val BASE_URL = "https://ai-nutrition-server-production-618a.up.railway.app/"
    }
}
