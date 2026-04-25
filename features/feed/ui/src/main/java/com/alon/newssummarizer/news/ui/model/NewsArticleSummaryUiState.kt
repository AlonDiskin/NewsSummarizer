package com.alon.newssummarizer.news.ui.model

import com.alon.newssummarizer.news.application.model.NewsError

/**
 * UI state representation of a news article summary.
 *
 * This class is designed for data binding in a [NewsArticleSummaryDialog] and holds
 * pre-formatted strings ready for direct display.
 *
 * @property id Unique identifier for the news article.
 * @property title The headline of the article.
 * @property summary The AI-generated summary text.
 * @property source The name of the news source or publisher.
 * @property published A formatted string representing the publication date.
 * @property loading Whether the summary is currently being fetched or generated.
 * @property error The error encountered during the summary generation process, if any.
 */
data class NewsArticleSummaryUiState(
    val id: String = "",
    val title: String = "",
    val summary: String = "",
    val source: String = "",
    val published: String = "",
    val loading: Boolean = false,
    val error: NewsError? = null
)
