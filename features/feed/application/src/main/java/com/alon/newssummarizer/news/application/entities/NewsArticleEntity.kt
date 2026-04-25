package com.alon.newssummarizer.news.application.entities

/**
 * Domain entity representing the full content of a news article.
 *
 * @property id Unique identifier for the news article.
 * @property title The headline of the article.
 * @property content The main body text of the article.
 * @property imageUrl URL to the main visual representation of the article.
 * @property source The name of the original news source.
 * @property url The URL to the original article source.
 * @property published The publication timestamp in milliseconds.
 */
data class NewsArticleEntity(val id: String,
                             val title: String,
                             val content: String,
                             val imageUrl: String,
                             val source: String,
                             val url: String,
                             val published: Long)
