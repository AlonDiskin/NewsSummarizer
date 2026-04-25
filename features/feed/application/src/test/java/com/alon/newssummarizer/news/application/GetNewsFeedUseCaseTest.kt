package com.alon.newssummarizer.news.application

import app.cash.turbine.test
import com.alon.newssummarizer.news.application.entities.NewsItemEntity
import com.alon.newssummarizer.news.application.interfaces.NewsRepository
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.application.model.NewsFeed
import com.alon.newssummarizer.news.application.model.Result
import com.alon.newssummarizer.news.application.usecase.GetNewsFeedUseCase
import com.alon.newssummarizer.settings.api.AiSummarizerPrefProvider
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class GetNewsFeedUseCaseTest {

    // Test subject
    private lateinit var useCase: GetNewsFeedUseCase

    // Collaborators
    private val newsRepository: NewsRepository = mockk()
    private val prefProvider: AiSummarizerPrefProvider = mockk()

    @Before
    fun setUp() {
        useCase = GetNewsFeedUseCase(newsRepository, prefProvider)
    }

    @Test
    fun generateNewsFeed_WhenNewsItemsLoaded_AndPrefProvided() = runTest {
        // Given
        val newsItems = mockk<List<NewsItemEntity>>()
        val prefValue = true
        val expectedResult = Result.Success(NewsFeed(newsItems, prefValue))

        coEvery { newsRepository.getNews() } returns flowOf(Result.Success(newsItems))
        coEvery { prefProvider.enabled() } returns flowOf(prefValue)

        // When
        val actualResult = useCase.execute().first()

        // Then
        assertThat(actualResult).isEqualTo(expectedResult)
    }

    @Test
    fun updateNewsFeed_WhenPrefUpdated_AndFeedGenerated() = runTest {
        // Given
        val newsItems = mockk<List<NewsItemEntity>>()
        val initValue = true
        val updateValue = false
        val expectedInitial = Result.Success(NewsFeed(newsItems, initValue))
        val expectedUpdated = Result.Success(NewsFeed(newsItems, updateValue))
        val prefProviderFlow = MutableStateFlow(initValue)

        coEvery { newsRepository.getNews() } returns flowOf(Result.Success(newsItems))
        coEvery { prefProvider.enabled() } returns prefProviderFlow

        // When
        useCase.execute().test {
            // Then
            assertThat(awaitItem()).isEqualTo(expectedInitial)

            // When
            prefProviderFlow.emit(updateValue)

            // Then
            assertThat(awaitItem()).isEqualTo(expectedUpdated)
        }
    }

    @Test
    fun returnError_WhenRepositoryFailToLoadNewsItems() = runTest {
        // Given
        val error = mockk<NewsError>()
        val errorResult = Result.Failure(error)

        coEvery { newsRepository.getNews() } returns flowOf(errorResult)
        coEvery { prefProvider.enabled() } returns flowOf(false)

        // When
        val actualResult = useCase.execute().first()

        // Then
        assertThat(actualResult).isEqualTo(errorResult)
    }
}