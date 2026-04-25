package com.alon.newssummarizer.news.application.entities

/**
 * Domain entity representing a summarized version of a news article.
 *
 * @property id Unique identifier for the news article.
 * @property title The headline of the article.
 * @property summary The AI-generated summary content.
 * @property source The name of the original news source.
 * @property published The publication timestamp in milliseconds.
 */
data class NewsArticleSummaryEntity(val id: String,
                                    val title: String,
                                    val summary: String,
                                    val source: String,
                                    val published: Long)