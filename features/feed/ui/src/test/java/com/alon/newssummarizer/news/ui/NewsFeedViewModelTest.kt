package com.alon.newssummarizer.news.ui

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.application.model.NewsFeed
import com.alon.newssummarizer.news.application.model.Result
import com.alon.newssummarizer.news.application.usecase.GetNewsFeedUseCase
import com.alon.newssummarizer.news.ui.model.NewsFeedUiState
import com.alon.newssummarizer.news.ui.viewmodel.NewsFeedMapper
import com.alon.newssummarizer.news.ui.viewmodel.NewsFeedViewModel
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NewsFeedViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    // Test subject
    private lateinit var viewModel: NewsFeedViewModel

    // Collaborators
    private val newsFeedUseCase: GetNewsFeedUseCase = mockk()
    private val feedMapper: NewsFeedMapper = mockk()

    // Stubs
    private val feedFlow = MutableSharedFlow<Result<NewsFeed, NewsError>>()

    @Before
    fun setUp() {
        // Set test dispatcher for Main to ensure viewModelScope works synchronously
        Dispatchers.setMain(UnconfinedTestDispatcher())
        
        // Stub mocks
        coEvery { newsFeedUseCase.execute() } returns feedFlow

        // Init test subject
        viewModel = NewsFeedViewModel(newsFeedUseCase, feedMapper)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `subscribe to feed updates when created`() = runTest{
        // Then
        coVerify(exactly = 1) { newsFeedUseCase.execute() }
        assertThat(viewModel.uiState.value).isEqualTo(NewsFeedUiState(isLoading = true))
    }

    @Test
    fun `update ui state accordingly when feed updated successfully`() = runTest{
        // Given
        val feed = mockk<NewsFeed>()
        val result = Result.Success(feed)
        val uiState = NewsFeedUiState(isLoading = false)

        every { feedMapper.map(feed) } returns uiState

        // When
        feedFlow.emit(result)
        runCurrent()

        // Then
        assertThat(viewModel.uiState.value).isEqualTo(uiState)
    }

    @Test
    fun `update ui state accordingly when feed update with error`() = runTest{
        // Given
        val error = NewsError.DeviceConnection
        val result = Result.Failure(error)
        val expectedState = NewsFeedUiState(error = error)

        // When
        feedFlow.emit(result)
        runCurrent()

        // Then
        assertThat(viewModel.uiState.value).isEqualTo(expectedState)
    }

    @Test
    fun `refresh request should trigger ui state update and feed update`() = runTest{
        // When
        viewModel.refreshFeed()
        runCurrent()

        // Then
        // Verify loading state is set
        assertThat(viewModel.uiState.value?.isLoading).isTrue()
        
        // Verify that it triggers a new execution (Total 2: 1 from init, 1 from refreshFeed)
        coVerify(exactly = 2) { newsFeedUseCase.execute() }
    }
}
