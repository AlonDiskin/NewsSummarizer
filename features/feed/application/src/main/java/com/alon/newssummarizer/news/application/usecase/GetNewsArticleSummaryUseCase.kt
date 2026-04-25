package com.alon.newssummarizer.news.application.usecase

import com.alon.newssummarizer.news.application.entities.NewsArticleSummaryEntity
import com.alon.newssummarizer.news.application.interfaces.NewsRepository
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.application.model.Result
import javax.inject.Inject

/**
 * Use case responsible for retrieving a summarized version of a specific news article.
 *
 * This use case handles the request for an AI-generated summary by delegating the 
 * orchestration of fetching and summarization to the [NewsRepository].
 *
 * @property newsRepository Repository used to fetch and summarize article content.
 */
class GetNewsArticleSummaryUseCase @Inject constructor(private val newsRepository: NewsRepository) {

    /**
     * Executes the use case to fetch an article summary.
     *
     * @param id The unique identifier of the article to summarize.
     * @return A [Result] containing the [NewsArticleSummaryEntity] on success, or a [NewsError].
     */
    suspend fun execute(id: String): Result<NewsArticleSummaryEntity, NewsError> {
        return newsRepository.getArticleSummary(id)
    }
}