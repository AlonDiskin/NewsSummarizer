package com.alon.newssummarizer.news.data

import app.cash.turbine.test
import com.alon.newssummarizer.news.application.entities.NewsArticleEntity
import com.alon.newssummarizer.news.application.entities.NewsItemEntity
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.application.model.Result
import com.alon.newssummarizer.news.data.remote.EmptyApiResponseException
import com.alon.newssummarizer.news.data.remote.FeedlyApi
import com.alon.newssummarizer.news.data.remote.FeedlyEntryMapper
import com.alon.newssummarizer.news.data.remote.FeedlyEntryResponse
import com.alon.newssummarizer.news.data.remote.FeedlyFeedMapper
import com.alon.newssummarizer.news.data.remote.FeedlyFeedResponse
import com.alon.newssummarizer.news.data.remote.FEEDLY_FEED_SIZE
import com.alon.newssummarizer.news.data.remote.NetworkErrorHandler
import com.alon.newssummarizer.news.data.remote.RemoteNewsStore
import com.alon.newssummarizer.news.data.remote.TECH_NEWS_FEED
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class RemoteNewsStoreTest {

    // Test subject
    private lateinit var remoteNewsStore: RemoteNewsStore

    // Collaborators
    private val api: FeedlyApi = mockk()
    private val networkErrorHandler: NetworkErrorHandler = mockk()
    private val feedMapper: FeedlyFeedMapper = mockk()
    private val entryMapper: FeedlyEntryMapper = mockk()
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        remoteNewsStore = RemoteNewsStore(
            api,
            networkErrorHandler,
            feedMapper,
            entryMapper,
            testDispatcher
        )
    }

    @Test
    fun loadNewsFromApi_AndReturnNewsItems() = runTest(testDispatcher) {
        // Given
        val feedlyResponse = mockk<FeedlyFeedResponse>()
        val newsItems = listOf(
            NewsItemEntity("1", "Title 1", "url1", "Source 1", 1000L),
            NewsItemEntity("2", "Title 2", "url2", "Source 2", 2000L)
        )

        coEvery { api.getTechNewsFeed(TECH_NEWS_FEED, FEEDLY_FEED_SIZE) } returns feedlyResponse
        every { feedMapper.map(feedlyResponse) } returns newsItems

        // When & Then
        remoteNewsStore.getNews().test {
            val result = awaitItem()
            assertThat(result).isInstanceOf(Result.Success::class.java)
            assertThat((result as Result.Success).data).isEqualTo(newsItems)
            awaitComplete()
        }
    }

    @Test
    fun returnNewsFeatureError_WhenApiLoadingNewsFail() = runTest(testDispatcher) {
        // Given
        val apiException = Exception("Network error")
        val expectedError = NewsError.DeviceConnection
        
        coEvery { api.getTechNewsFeed(TECH_NEWS_FEED, FEEDLY_FEED_SIZE) } throws apiException
        every { networkErrorHandler.handle(apiException) } returns expectedError

        // When & Then
        remoteNewsStore.getNews().test {
            val result = awaitItem()
            assertThat(result).isInstanceOf(Result.Failure::class.java)
            assertThat((result as Result.Failure).error).isEqualTo(expectedError)
            awaitComplete()
        }
    }

    @Test
    fun loadArticleFromApi_AndReturnNewsArticle() = runTest(testDispatcher) {
        // Given
        val articleId = "article_1"
        val entryResponse = mockk<FeedlyEntryResponse>()
        val expectedArticle = mockk<NewsArticleEntity>()

        coEvery { api.getEntry(articleId) } returns listOf(entryResponse)
        every { entryMapper.map(entryResponse) } returns expectedArticle

        // When
        val result = remoteNewsStore.getArticle(articleId)

        // Then
        assertThat(result).isInstanceOf(Result.Success::class.java)
        assertThat((result as Result.Success).data).isEqualTo(expectedArticle)
    }

    @Test
    fun returnInternalError_WhenApiReturnsEmptyArticleList() = runTest(testDispatcher) {
        // Given
        val articleId = "missing_id"
        coEvery { api.getEntry(articleId) } returns emptyList()

        // When
        val result = remoteNewsStore.getArticle(articleId)

        // Then
        assertThat(result).isInstanceOf(Result.Failure::class.java)
        val error = (result as Result.Failure).error
        assertThat(error).isInstanceOf(NewsError.Internal::class.java)
        assertThat((error as NewsError.Internal).error).isInstanceOf(EmptyApiResponseException::class.java)
    }

    @Test
    fun returnError_WhenApiLoadingArticleFail() = runTest(testDispatcher) {
        // Given
        val articleId = "error_id"
        val apiException = Exception("Forbidden")
        val expectedError = NewsError.RemoteServer
        
        coEvery { api.getEntry(articleId) } throws apiException
        every { networkErrorHandler.handle(apiException) } returns expectedError

        // When
        val result = remoteNewsStore.getArticle(articleId)

        // Then
        assertThat(result).isInstanceOf(Result.Failure::class.java)
        assertThat((result as Result.Failure).error).isEqualTo(expectedError)
    }
}