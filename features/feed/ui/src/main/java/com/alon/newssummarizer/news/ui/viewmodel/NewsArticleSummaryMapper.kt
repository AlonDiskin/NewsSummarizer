package com.alon.newssummarizer.news.ui.viewmodel

import com.alon.newssummarizer.news.application.entities.NewsArticleSummaryEntity
import com.alon.newssummarizer.news.ui.model.NewsArticleSummaryUiState
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NewsArticleSummaryMapper @Inject constructor(
    private val dateConverter: TimeStampConverter
) {

    fun map(summary: NewsArticleSummaryEntity): NewsArticleSummaryUiState {
        return NewsArticleSummaryUiState(
            summary.id,
            summary.title,
            summary.summary,
            summary.source,
            dateConverter.toRelativeString(summary.published)
        )
    }
}