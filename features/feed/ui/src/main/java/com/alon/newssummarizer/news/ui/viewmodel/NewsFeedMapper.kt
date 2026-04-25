package com.alon.newssummarizer.news.ui.viewmodel

import com.alon.newssummarizer.news.application.model.NewsFeed
import com.alon.newssummarizer.news.ui.model.NewsFeedUiState
import com.alon.newssummarizer.news.ui.model.NewsItemUiState
import javax.inject.Inject

class NewsFeedMapper @Inject constructor(
    private val dateConverter: TimeStampConverter
) {

    fun map(newsFeed: NewsFeed): NewsFeedUiState {
        return NewsFeedUiState(
            newsFeed.items.map { item ->
                NewsItemUiState(
                    item.id,
                    item.title,
                    item.imageUrl,
                    item.source,
                    dateConverter.toRelativeString(item.published)
                )
            },
            newsFeed.enableAiSummarization
        )
    }
}