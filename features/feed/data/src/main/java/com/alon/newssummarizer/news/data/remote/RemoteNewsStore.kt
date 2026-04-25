package com.alon.newssummarizer.news.data.remote

import com.alon.newssummarizer.news.application.entities.NewsArticleEntity
import com.alon.newssummarizer.news.application.entities.NewsItemEntity
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.application.model.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Remote data store responsible for fetching and mapping news content from the network.
 *
 * This class handles the orchestration between network requests, data mapping,
 * and error handling. It ensures that all operations are executed on the
 * provided [ioDispatcher] to keep the caller's thread unblocked.
 *
 * @property api The network service used to perform API calls.
 * @property networkErrorHandler Mapper for converting network exceptions into domain-specific [NewsError]s.
 * @property feedMapper Mapper to convert raw feed responses into lists of [NewsItemEntity] entities.
 * @property entryMapper Mapper to convert raw entry responses into [NewsArticleEntity] entities.
 * @property ioDispatcher The coroutine dispatcher used for network and mapping operations.
 */
@Singleton
class RemoteNewsStore @Inject constructor(private val api: FeedlyApi,
                                          private val networkErrorHandler: NetworkErrorHandler,
                                          private val feedMapper: FeedlyFeedMapper,
                                          private val entryMapper: FeedlyEntryMapper,
                                          private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO) {

    /**
     * Fetches a stream of technical news items from the remote source.
     *
     * This method returns a cold [Flow] that:
     * 1. Performs the network request to fetch the tech news feed.
     * 2. Maps the response to a list of [NewsItemEntity]s on success.
     * 3. Catches any exceptions and converts them to a [Result.Failure] using [networkErrorHandler].
     *
     * @return A [Flow] emitting a [Result] containing either a list of [NewsItemEntity]s or a [NewsError].
     */
    fun getNews(): Flow<Result<List<NewsItemEntity>, NewsError>> = flow<Result<List<NewsItemEntity>, NewsError>> {
        try {
            val response = api.getTechNewsFeed(TECH_NEWS_FEED,FEEDLY_FEED_SIZE)
            emit(Result.Success(feedMapper.map(response)))

        } catch (error: Exception) {
            emit(Result.Failure(networkErrorHandler.handle(error)))
        }
    }.flowOn(ioDispatcher)

    /**
     * Fetches detailed information for a specific news article by its unique identifier.
     *
     * This is a suspend function that performs a one-shot network request.
     *
     * @param id The unique identifier of the article to retrieve.
     * @return A [Result] containing the [NewsArticleEntity] on success, or a [NewsError]
     * if the request fails or the API returns an empty response.
     */
    suspend fun getArticle(id: String): Result<NewsArticleEntity, NewsError> = withContext(ioDispatcher) {
        try {
            val response = api.getEntry(id)

            if (response.isEmpty()) {
                Result.Failure(NewsError.Internal(EmptyApiResponseException()))
            } else {
                Result.Success(entryMapper.map(response.first()))
            }
        } catch (error: Exception) {
            Result.Failure(networkErrorHandler.handle(error))
        }
    }
}
