package com.alon.newssummarizer.news.di

import com.google.ai.client.generativeai.GenerativeModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NewsGenAiModule {

    @Singleton
    @Provides
    fun provideAiModel(): GenerativeModel {
        return GenerativeModel(
            modelName = "gemini-2.5-flash-lite", // gemini-2.0-flash-001
            apiKey = BuildConfig.GEMINI_API_KEY
        )
    }
}