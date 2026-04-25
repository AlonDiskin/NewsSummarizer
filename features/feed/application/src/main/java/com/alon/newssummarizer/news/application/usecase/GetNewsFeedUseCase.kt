package com.alon.newssummarizer.news.application.usecase

import com.alon.newssummarizer.news.application.interfaces.NewsRepository
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.application.model.NewsFeed
import com.alon.newssummarizer.news.application.model.Result
import com.alon.newssummarizer.settings.api.AiSummarizerPrefProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/**
 * Use case responsible for providing the combined news feed and user preferences.
 *
 * This use case combines the stream of news items from the [NewsRepository] with 
 * the AI summarization preference from the [AiSummarizerPrefProvider] to produce 
 * a comprehensive [NewsFeed] for the UI.
 *
 * @property newsRepository Repository providing the news content stream.
 * @property prefProvider Provider for AI summarization user preferences.
 */
class GetNewsFeedUseCase @Inject constructor(private val newsRepository: NewsRepository,
                                             private val prefProvider: AiSummarizerPrefProvider) {

    /**
     * Executes the use case to observe the news feed.
     *
     * Combines multiple data streams into a single [Flow] of [NewsFeed] results.
     *
     * @return A [Flow] emitting [Result] with [NewsFeed] or [NewsError].
     */
    fun execute(): Flow<Result<NewsFeed, NewsError>> {
        return newsRepository.getNews().combine(prefProvider.enabled()) { result, enabled ->
            when(result) {
                is Result.Success ->
                    Result.Success(NewsFeed(result.data,
                    enabled))

                is Result.Failure -> Result.Failure(result.error)
            }
        }
    }
}