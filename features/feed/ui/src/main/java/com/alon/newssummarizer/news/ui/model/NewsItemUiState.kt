package com.alon.newssummarizer.news.ui.model

/**
 * UI state representation of a single news item in the list.
 *
 * This class is designed for data binding in layout files and holds pre-formatted 
 * strings and URLs ready for direct display.
 *
 * @property id Unique identifier for the news item.
 * @property title The headline of the news item.
 * @property imageUrl The URL of the image associated with the news item.
 * @property source The name of the news source or publisher.
 * @property published A formatted string representing the publication date (e.g., "2 hours ago").
 */
data class NewsItemUiState(val id: String,
                           val title: String,
                           val imageUrl: String,
                           val source: String,
                           val published: String)