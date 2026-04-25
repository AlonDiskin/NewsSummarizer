package com.alon.newssummarizer.news.application.entities

/**
 * Domain entity representing a summary of a news item for list displays.
 *
 * @property id Unique identifier for the news item.
 * @property title The headline of the news item.
 * @property imageUrl URL to the main visual representation of the news item.
 * @property source The name of the original news source.
 * @property published The publication timestamp in milliseconds.
 */
data class NewsItemEntity(val id: String,
                          val title: String,
                          val imageUrl: String,
                          val source: String,
                          val published: Long)