package com.black.kcalsearch.di

import com.black.kcalsearch.BuildConfig
import com.black.retrofit.client.HttpLoggingEnabled
import com.black.retrofit.client.McpApiKey
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object ApiKeyModule {

    @Provides
    @McpApiKey
    fun provideMcpApiKey(): String = BuildConfig.mcpApiKey

    @Provides
    @HttpLoggingEnabled
    fun provideHttpLoggingEnabled(): Boolean = BuildConfig.DEBUG
}
