package com.alon.newssummarizer.news.di

import com.alon.newssummarizer.news.application.interfaces.NewsRepository
import com.alon.newssummarizer.news.data.implementations.NewsRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NewsDataModule {

    @Singleton
    @Binds
    abstract fun bindNewsRepository(impl: NewsRepositoryImpl): NewsRepository

}