package com.black.kcalsearch.data.di

import com.black.kcalsearch.data.api.KcalSearchApi
import com.black.retrofit.retrofit.RetrofitFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    internal fun provideKcalSearchApi(retrofitFactory: RetrofitFactory): KcalSearchApi {
        return retrofitFactory.build()
            .create(KcalSearchApi::class.java)
    }
}
