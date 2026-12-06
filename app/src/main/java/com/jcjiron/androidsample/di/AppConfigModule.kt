package com.jcjiron.androidsample.di

import com.jcjiron.androidsample.AppConfig
import com.jcjiron.androidsample.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Le dice a Hilt cómo crear `AppConfig`: con la URL y el modo debug del build type. */
@Module
@InstallIn(SingletonComponent::class)
object AppConfigModule {

    @Provides
    @Singleton
    fun provideAppConfig() = AppConfig(
        baseUrl = BuildConfig.BASE_URL,
        isDebug = BuildConfig.DEBUG,
    )
}
