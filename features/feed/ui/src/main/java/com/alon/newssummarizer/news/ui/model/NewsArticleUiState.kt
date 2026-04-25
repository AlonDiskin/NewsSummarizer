package com.alon.newssummarizer.news.ui.model

import com.alon.newssummarizer.news.application.model.NewsError

/**
 * UI state representation of a full news article.
 *
 * This class is designed for data binding in layout files and holds pre-formatted
 * strings and URLs ready for direct display.
 *
 * @property id Unique identifier for the news article.
 * @property title The headline of the article.
 * @property content The full body text of the article.
 * @property imageUrl The URL of the image associated with the article.
 * @property source The name of the news source or publisher.
 * @property url The URL to the original article source.
 * @property published A formatted string representing the publication date.
 * @property loading Whether the article is currently being loaded.
 * @property error Any error that occurred during loading.
 */
data class NewsArticleUiState(val id: String = "",
                              val title: String = "",
                              val content: String = "",
                              val imageUrl: String = "",
                              val source: String = "",
                              val url: String = "",
                              val published: String = "",
                              val loading: Boolean = false,
                              val error: NewsError? = null)
