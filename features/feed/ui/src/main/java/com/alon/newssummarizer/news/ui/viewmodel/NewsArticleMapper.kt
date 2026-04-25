package com.alon.newssummarizer.news.ui.viewmodel

import com.alon.newssummarizer.news.application.entities.NewsArticleEntity
import com.alon.newssummarizer.news.ui.model.NewsArticleUiState
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NewsArticleMapper @Inject constructor(
    private val dateConverter: TimeStampConverter
) {

    fun map(article: NewsArticleEntity): NewsArticleUiState {
        return NewsArticleUiState(
            article.id,
            article.title,
            article.content,
            article.imageUrl,
            article.source,
            article.url,
            dateConverter.toRelativeString(article.published)
        )
    }
}