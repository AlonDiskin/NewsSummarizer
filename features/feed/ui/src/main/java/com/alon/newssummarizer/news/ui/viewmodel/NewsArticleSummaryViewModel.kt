package com.alon.newssummarizer.news.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alon.newssummarizer.news.application.entities.NewsArticleSummaryEntity
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.application.model.Result
import com.alon.newssummarizer.news.application.usecase.GetNewsArticleSummaryUseCase
import com.alon.newssummarizer.news.ui.model.NewsArticleSummaryUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel responsible for managing the state and logic of the news article summary dialog.
 *
 * This class coordinates the AI summary generation through [GetNewsArticleSummaryUseCase].
 * It retrieves the target article ID from [SavedStateHandle] and manages the [uiState]
 * to represent loading, success, and error phases of the summarization process.
 *
 * @property getNewsArticleSummaryUseCase Use case for fetching the summarized article content.
 * @property stateHandle Handle to saved state, used to retrieve the passed article ID.
 * @property articleSummaryMapper Mapper used to convert domain summary models into [NewsArticleSummaryUiState].
 */
@HiltViewModel
class NewsArticleSummaryViewModel @Inject constructor(
    private val getNewsArticleSummaryUseCase: GetNewsArticleSummaryUseCase,
    private val stateHandle: SavedStateHandle,
    private val articleSummaryMapper: NewsArticleSummaryMapper
) : ViewModel() {

    companion object {
        /**
         * Key for retrieving the article ID from the navigation arguments.
         */
        const val KEY_ARTICLE_ID = "article_id"
    }

    private val _uiState = MutableLiveData(NewsArticleSummaryUiState(loading = true))

    /**
     * Observable UI state containing the generated summary, loading status, and any errors.
     */
    val uiState: LiveData<NewsArticleSummaryUiState> = _uiState

    init {
        loadSummary()
    }

    /**
     * Re-attempts to generate the article summary.
     */
    fun retryLoading() {
        _uiState.value = NewsArticleSummaryUiState(loading = true)
        loadSummary()
    }

    /**
     * Internal method to perform the summary retrieval.
     * Updates the [_uiState] based on the result of the [getNewsArticleSummaryUseCase].
     */
    private fun loadSummary() {
        viewModelScope.launch {
            val articleId = stateHandle.get<String>(KEY_ARTICLE_ID)
            if (articleId != null) {
                val result = getNewsArticleSummaryUseCase.execute(articleId)
                when(result) {
                    is Result.Success -> handleLoadingSuccess(result.data)
                    is Result.Failure -> {
                        handleLoadingError(result.error)
                    }
                }
            }
        }
    }

    /**
     * Handles successful summary generation by mapping the result to the UI state.
     */
    private fun handleLoadingSuccess(summary: NewsArticleSummaryEntity) {
        _uiState.value = articleSummaryMapper.map(summary)
    }

    /**
     * Handles failure in summary generation by updating the UI state with the error.
     */
    private fun handleLoadingError(error: NewsError) {
        _uiState.value = NewsArticleSummaryUiState(error = error)
    }
}
