package com.alon.newssummarizer.news.data.remote

import com.alon.newssummarizer.news.application.entities.NewsArticleEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FeedlyEntryMapper @Inject constructor() {

    fun map(entryResponse: FeedlyEntryResponse): NewsArticleEntity {
        return NewsArticleEntity(
            entryResponse.id,
            entryResponse.title,
            HtmlCleaner.clean(entryResponse.content.content),
            entryResponse.visual?.url ?: "",
            entryResponse.origin.title,
            entryResponse.originId,
            entryResponse.published
        )
    }
}