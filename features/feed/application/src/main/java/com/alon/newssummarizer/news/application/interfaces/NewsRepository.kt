package com.alon.newssummarizer.news.application.interfaces

import com.alon.newssummarizer.news.application.entities.NewsArticleEntity
import com.alon.newssummarizer.news.application.entities.NewsArticleSummaryEntity
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.application.model.Result
import com.alon.newssummarizer.news.application.entities.NewsItemEntity
import kotlinx.coroutines.flow.Flow

/**
 * Interface defining the contract for accessing and managing news data.
 *
 * This repository acts as the single source of truth for news-related operations
 * in the domain layer. It abstracts the complexities of data fetching,
 * summarization, and error handling from the use cases.
 */
interface NewsRepository {

    /**
     * Provides a continuous stream of the latest news items.
     *
     * @return A cold [Flow] emitting a [Result] containing either a list of
     * [NewsItemEntity]s or a [NewsError].
     */
    fun getNews(): Flow<Result<List<NewsItemEntity>, NewsError>>

    /**
     * Retrieves the detailed content of a specific news article.
     *
     * @param id The unique identifier of the article to retrieve.
     * @return A [Result] containing the [NewsArticleEntity] on success, or a [NewsError].
     */
    suspend fun getArticle(id: String): Result<NewsArticleEntity, NewsError>

    /**
     * Retrieves a news article and produces a summarized version of its content.
     *
     * This operation typically combines fetching the article data and processing
     * it through a summarization engine.
     *
     * @param id The unique identifier of the article to summarize.
     * @return A [Result] containing the [NewsArticleSummaryEntity] on success, or a [NewsError].
     */
    suspend fun getArticleSummary(id: String): Result<NewsArticleSummaryEntity, NewsError>
}
