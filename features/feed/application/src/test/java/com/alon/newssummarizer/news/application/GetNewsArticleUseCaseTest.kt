package com.alon.newssummarizer.news.application

import com.alon.newssummarizer.news.application.entities.NewsArticleEntity
import com.alon.newssummarizer.news.application.interfaces.NewsRepository
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.application.model.Result
import com.alon.newssummarizer.news.application.usecase.GetNewsArticleUseCase
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class GetNewsArticleUseCaseTest {

    private lateinit var useCase: GetNewsArticleUseCase
    private val repository: NewsRepository = mockk()

    @Before
    fun setUp() {
        useCase = GetNewsArticleUseCase(repository)
    }

    @Test
    fun returnArticle_WhenRepositoryLoadsArticleSuccessfully() = runTest {
        // Given
        val id = "article_id"
        val article = mockk<NewsArticleEntity>()
        coEvery { repository.getArticle(id) } returns Result.Success(article)

        // When
        val result = useCase.execute(id)

        // Then
        assertThat(result).isEqualTo(Result.Success(article))
    }

    @Test
    fun returnError_WhenRepositoryFailsToLoadArticle() = runTest {
        // Given
        val id = "error_id"
        val error = NewsError.RemoteServer
        coEvery { repository.getArticle(id) } returns Result.Failure(error)

        // When
        val result = useCase.execute(id)

        // Then
        assertThat(result).isEqualTo(Result.Failure(error))
    }
}