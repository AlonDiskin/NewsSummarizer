package com.alon.newssummarizer.news.data.remote

import com.alon.newssummarizer.news.application.entities.NewsItemEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FeedlyFeedMapper @Inject constructor() {

    fun map(feedlyFeedResponse: FeedlyFeedResponse): List<NewsItemEntity> {
        return feedlyFeedResponse.items
            .map { item ->
                NewsItemEntity(
                    item.id,
                    item.title,
                    item.visual?.url ?: "",
                    item.origin.title,
                    item.published
                )
            }
    }
}