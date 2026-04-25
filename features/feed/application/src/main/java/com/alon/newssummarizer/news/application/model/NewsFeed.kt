package com.alon.newssummarizer.news.application.model

import com.alon.newssummarizer.news.application.entities.NewsItemEntity

/**
 * Data class representing the combined news feed state.
 *
 * It contains the list of news items to be displayed and the current configuration
 * for AI-powered summarization features.
 *
 * @property items The list of news items in the feed.
 * @property enableAiSummarization Indicates if AI summarization features should be enabled for the user.
 */
data class NewsFeed(val items: List<NewsItemEntity>, val enableAiSummarization: Boolean)
