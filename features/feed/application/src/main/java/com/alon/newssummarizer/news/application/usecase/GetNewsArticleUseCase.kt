package com.alon.newssummarizer.news.application.usecase

import com.alon.newssummarizer.news.application.entities.NewsArticleEntity
import com.alon.newssummarizer.news.application.interfaces.NewsRepository
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.application.model.Result
import javax.inject.Inject

/**
 * Use case responsible for retrieving the full content of a specific news article.
 *
 * This use case coordinates the retrieval of detailed article information through 
 * the [NewsRepository].
 *
 * @property newsRepository Repository used to fetch article data.
 */
class GetNewsArticleUseCase @Inject constructor(private val newsRepository: NewsRepository) {

    /**
     * Executes the use case to fetch a full article.
     *
     * @param id The unique identifier of the article to retrieve.
     * @return A [Result] containing the [NewsArticleEntity] on success, or a [NewsError].
     */
    suspend fun execute(id: String): Result<NewsArticleEntity, NewsError> {
        return newsRepository.getArticle(id)
    }
}