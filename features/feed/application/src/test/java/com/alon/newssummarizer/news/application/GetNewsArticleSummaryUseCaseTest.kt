package com.alon.newssummarizer.news.application

import com.alon.newssummarizer.news.application.entities.NewsArticleSummaryEntity
import com.alon.newssummarizer.news.application.interfaces.NewsRepository
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.application.model.Result
import com.alon.newssummarizer.news.application.usecase.GetNewsArticleSummaryUseCase
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class GetNewsArticleSummaryUseCaseTest {

    private lateinit var useCase: GetNewsArticleSummaryUseCase
    private val repository: NewsRepository = mockk()

    @Before
    fun setUp() {
        useCase = GetNewsArticleSummaryUseCase(repository)
    }

    @Test
    fun returnSummary_WhenRepositoryGeneratesSummarySuccessfully() = runTest {
        // Given
        val id = "article_id"
        val summary = mockk<NewsArticleSummaryEntity>()
        coEvery { repository.getArticleSummary(id) } returns Result.Success(summary)

        // When
        val result = useCase.execute(id)

        // Then
        assertThat(result).isEqualTo(Result.Success(summary))
    }

    @Test
    fun returnError_WhenRepositoryFailsToGenerateSummary() = runTest {
        // Given
        val id = "error_id"
        val error = NewsError.DeviceConnection
        coEvery { repository.getArticleSummary(id) } returns Result.Failure(error)

        // When
        val result = useCase.execute(id)

        // Then
        assertThat(result).isEqualTo(Result.Failure(error))
    }
}