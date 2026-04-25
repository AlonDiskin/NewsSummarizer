package com.alon.newssummarizer.news.ui.model

import com.alon.newssummarizer.news.application.model.NewsError

/**
 * UI state representation for the news feed screen.
 *
 * @property items The list of news items to be displayed in the feed.
 * @property isSummarizationEnabled Indicates whether AI summarization features are globally enabled for news items.
 * @property isLoading Indicates if the news feed is currently being fetched or refreshed.
 * @property error Represents any error encountered during the loading process, or null if no error exists.
 */
data class NewsFeedUiState(val items: List<NewsItemUiState> = emptyList(),
                           val isSummarizationEnabled: Boolean = false,
                           val isLoading: Boolean = false,
                           val error: NewsError? = null)
