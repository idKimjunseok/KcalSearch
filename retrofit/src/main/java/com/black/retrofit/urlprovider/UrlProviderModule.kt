package com.black.retrofit.urlprovider

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal class UrlProviderModule {
    @Singleton
    @Provides
    fun provideUrlProvider(): UrlProvider = UrlProviderImpl()
}
