package com.alon.newssummarizer.news.data.implementations

import com.alon.newssummarizer.news.application.entities.NewsArticleEntity
import com.alon.newssummarizer.news.application.entities.NewsArticleSummaryEntity
import com.alon.newssummarizer.news.application.entities.NewsItemEntity
import com.alon.newssummarizer.news.application.interfaces.NewsRepository
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.application.model.Result
import com.alon.newssummarizer.news.data.local.ArticleSummarizer
import com.alon.newssummarizer.news.data.remote.RemoteNewsStore
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Implementation of [NewsRepository] that coordinates news data from remote and local sources.
 *
 * This class provides a concrete implementation of the news data contract by delegating 
 * network operations to [RemoteNewsStore] and leveraging [ArticleSummarizer] for 
 * generating AI-powered article summaries.
 *
 * @property newsStore The remote data source for fetching feeds and articles.
 * @property summarizer The engine used to process article content into summaries.
 */
class NewsRepositoryImpl @Inject constructor(private val newsStore: RemoteNewsStore,
                                             private val summarizer: ArticleSummarizer)
    : NewsRepository {

    /**
     * Delegates the news feed retrieval to the remote data store.
     */
    override fun getNews(): Flow<Result<List<NewsItemEntity>, NewsError>> {
        return newsStore.getNews()
    }

    /**
     * Delegates the article retrieval to the remote data store.
     */
    override suspend fun getArticle(id: String): Result<NewsArticleEntity, NewsError> {
        return newsStore.getArticle(id)
    }

    /**
     * Orchestrates the loading and summarization of an article.
     *
     * This implementation first retrieves the full article content from the [newsStore].
     * If successful, it passes the article to the [summarizer] to generate
     * an AI summary.
     */
    override suspend fun getArticleSummary(id: String): Result<NewsArticleSummaryEntity, NewsError> {
        return when(val articleResult = newsStore.getArticle(id)) {
            is Result.Success -> summarizer.generate(articleResult.data)
            is Result.Failure -> articleResult
        }
    }
}