package com.aman.ai_assistant.di

import com.aman.ai_assistant.BuildConfig
import com.aman.ai_assistant.data.remote.FastApiConfig
import com.aman.ai_assistant.data.repository.FastApiRepositoryImpl
import com.aman.ai_assistant.domain.repository.FastApiRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindFastApiRepository(
        repository: FastApiRepositoryImpl,
    ): FastApiRepository
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideFastApiConfig(): FastApiConfig {
        return FastApiConfig(baseUrl = BuildConfig.FASTAPI_BASE_URL)
    }
}
