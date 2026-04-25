package com.alon.newssummarizer.news.ui

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.SavedStateHandle
import com.alon.newssummarizer.news.application.entities.NewsArticleSummaryEntity
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.application.model.Result
import com.alon.newssummarizer.news.application.usecase.GetNewsArticleSummaryUseCase
import com.alon.newssummarizer.news.ui.model.NewsArticleSummaryUiState
import com.alon.newssummarizer.news.ui.viewmodel.NewsArticleSummaryMapper
import com.alon.newssummarizer.news.ui.viewmodel.NewsArticleSummaryViewModel
import com.google.common.truth.Truth.assertThat
import io.mockk.called
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.setMain
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NewsArticleSummaryViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    // Test subject
    private lateinit var viewModel:NewsArticleSummaryViewModel

    // Collaborators
    private val getNewsArticleSummaryUseCase: GetNewsArticleSummaryUseCase = mockk()
    private val stateHandle: SavedStateHandle = mockk()
    private val articleSummaryMapper: NewsArticleSummaryMapper = mockk()

    // Stab data
    private val id = "id"
    private val articleSummary = mockk<NewsArticleSummaryEntity>()
    private val articleSummaryUiState = NewsArticleSummaryUiState(
        id,
        "title",
        "summary",
        "source",
        "published"
    )

    @Before
    fun setUp() {
        // Set test dispatcher for Main to ensure viewModelScope works synchronously
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @Test
    fun `load article summary when created`() {
        // Given
        every { stateHandle.get<String>(NewsArticleSummaryViewModel.KEY_ARTICLE_ID) } returns id
        coEvery { getNewsArticleSummaryUseCase.execute(id) } returns Result.Success(articleSummary)
        every { articleSummaryMapper.map(articleSummary) } returns articleSummaryUiState

        // When
        viewModel = NewsArticleSummaryViewModel(
            getNewsArticleSummaryUseCase,
            stateHandle, articleSummaryMapper
        )

        // Then
        assertThat(viewModel.uiState.value).isEqualTo(articleSummaryUiState)
    }

    @Test
    fun `do not load summary when created and article id missing`() {
        // Given
        every { stateHandle.get<String>(NewsArticleSummaryViewModel.KEY_ARTICLE_ID) } returns null

        // When
        viewModel = NewsArticleSummaryViewModel(
            getNewsArticleSummaryUseCase,
            stateHandle, articleSummaryMapper
        )

        // Then
        verify { getNewsArticleSummaryUseCase wasNot called }
        verify { articleSummaryMapper wasNot called }
    }

    @Test
    fun `update ui when article summary loading fail`() {
        // Given
        val error = NewsError.DeviceConnection
        val expectedState = NewsArticleSummaryUiState(error = error)

        every { stateHandle.get<String>(NewsArticleSummaryViewModel.KEY_ARTICLE_ID) } returns id
        coEvery { getNewsArticleSummaryUseCase.execute(id) } returns Result.Failure(error)

        // When
        viewModel = NewsArticleSummaryViewModel(
            getNewsArticleSummaryUseCase,
            stateHandle, articleSummaryMapper
        )

        // Then
        assertThat(viewModel.uiState.value).isEqualTo(expectedState)
    }

    @Test
    fun `reload article summary when loading retry is requested`() {
        // Given
        every { stateHandle.get<String>(NewsArticleSummaryViewModel.KEY_ARTICLE_ID) } returns id
        coEvery { getNewsArticleSummaryUseCase.execute(id) } returns Result.Success(articleSummary)
        every { articleSummaryMapper.map(articleSummary) } returns articleSummaryUiState

        viewModel = NewsArticleSummaryViewModel(
            getNewsArticleSummaryUseCase,
            stateHandle, articleSummaryMapper
        )

        // When
        viewModel.retryLoading()

        // Then
        assertThat(viewModel.uiState.value).isEqualTo(articleSummaryUiState)
        coVerify(exactly = 2) { getNewsArticleSummaryUseCase.execute(id) }
        coVerify(exactly = 2) { articleSummaryMapper.map(articleSummary) }
    }
}