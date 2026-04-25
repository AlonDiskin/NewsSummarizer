package com.alon.newssummarizer.settings.di

import com.alon.newssummarizer.settings.api.AiSummarizerPrefProvider
import com.alon.newssummarizer.settings.ui.AiSummarizerPrefProviderImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SettingsApiModule {

    @Singleton
    @Binds
    abstract fun bindAiSummarizerPrefProvider(
        impl: AiSummarizerPrefProviderImpl
    ): AiSummarizerPrefProvider

}