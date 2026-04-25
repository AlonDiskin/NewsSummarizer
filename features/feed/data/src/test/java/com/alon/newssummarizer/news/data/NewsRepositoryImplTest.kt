package com.alon.newssummarizer.news.data

import app.cash.turbine.test
import com.alon.newssummarizer.news.application.entities.NewsArticleEntity
import com.alon.newssummarizer.news.application.entities.NewsArticleSummaryEntity
import com.alon.newssummarizer.news.application.entities.NewsItemEntity
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.application.model.Result
import com.alon.newssummarizer.news.data.implementations.NewsRepositoryImpl
import com.alon.newssummarizer.news.data.local.ArticleSummarizer
import com.alon.newssummarizer.news.data.remote.RemoteNewsStore
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class NewsRepositoryImplTest {

    // Test subject
    private lateinit var repository: NewsRepositoryImpl

    // Collaborators
    private val newsStore: RemoteNewsStore = mockk()
    private val summarizer: ArticleSummarizer = mockk()

    @Before
    fun setUp() {
        repository = NewsRepositoryImpl(newsStore, summarizer)
    }

    @Test
    fun emitNewsItems_WhenStoreEmitsItems() = runTest {
        // Given
        val newsItems = mockk<List<NewsItemEntity>>()
        coEvery { newsStore.getNews() } returns flowOf(Result.Success(newsItems))

        // When & Then
        repository.getNews().test {
            assertThat(awaitItem()).isEqualTo(Result.Success(newsItems))
            awaitComplete()
        }
    }

    @Test
    fun returnArticle_WhenStoreReturnsArticle() = runTest {
        // Given
        val articleId = "id"
        val article = mockk<NewsArticleEntity>()
        coEvery { newsStore.getArticle(articleId) } returns Result.Success(article)

        // When
        val result = repository.getArticle(articleId)

        // Then
        assertThat(result).isEqualTo(Result.Success(article))
    }

    @Test
    fun returnArticleSummaryResult_WhenArticleLoadedSuccessfully() = runTest {
        // Given
        val articleId = "id"
        val article = NewsArticleEntity(articleId, "Title", "Content", "img_url", "Source", "article_url", 1000L)
        val expectedResult = mockk<Result.Success<NewsArticleSummaryEntity>>()
        
        coEvery { newsStore.getArticle(articleId) } returns Result.Success(article)
        coEvery { summarizer.generate(article) } returns expectedResult

        // When
        val result = repository.getArticleSummary(articleId)

        // Then
        assertThat(result).isEqualTo(expectedResult)
    }

    @Test
    fun returnError_WhenArticleLoadingFails() = runTest {
        // Given
        val articleId = "id"
        val error = NewsError.DeviceConnection
        coEvery { newsStore.getArticle(articleId) } returns Result.Failure(error)

        // When
        val result = repository.getArticleSummary(articleId)

        // Then
        assertThat(result).isEqualTo(Result.Failure(error))
    }
}