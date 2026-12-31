package com.black.common.error.module

import android.content.Context
import com.black.common.error.converter.ErrorMessageConverter
import com.black.common.error.converter.ErrorMessageConverterImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal class ErrorModule {
    @Provides
    @Singleton
    fun provideErrorMessageConverter(
        @ApplicationContext context: Context
    ): ErrorMessageConverter = ErrorMessageConverterImpl(context)
}
