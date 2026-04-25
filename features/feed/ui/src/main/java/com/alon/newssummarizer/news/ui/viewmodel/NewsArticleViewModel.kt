package com.alon.newssummarizer.news.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alon.newssummarizer.news.application.entities.NewsArticleEntity
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.application.model.Result
import com.alon.newssummarizer.news.application.usecase.GetNewsArticleUseCase
import com.alon.newssummarizer.news.ui.model.NewsArticleUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel responsible for managing the state and logic of the news article detail screen.
 *
 * This class handles the retrieval of a specific news article by its ID, using [GetNewsArticleUseCase].
 * It manages the [uiState] to reflect loading, success, and error states, and retrieves the
 * article ID from the [SavedStateHandle] provided by the Navigation component.
 *
 * @property getNewsArticleUseCase Use case for fetching the detailed article content.
 * @property stateHandle Handle to saved state, used here to retrieve the passed article ID.
 * @property articleMapper Mapper used to convert domain article models into [NewsArticleUiState].
 */
@HiltViewModel
class NewsArticleViewModel @Inject constructor(
    private val getNewsArticleUseCase: GetNewsArticleUseCase,
    private val stateHandle: SavedStateHandle,
    private val articleMapper: NewsArticleMapper
) : ViewModel() {

    companion object {
        /**
         * Key for retrieving the article ID from the navigation arguments.
         */
        const val KEY_ARTICLE_ID = "article_id"
    }

    private val _uiState = MutableLiveData(NewsArticleUiState(loading = true))

    /**
     * Observable UI state representing the current status of article loading and the content itself.
     */
    val uiState: LiveData<NewsArticleUiState> = _uiState

    init {
        loadArticle()
    }

    /**
     * Re-attempts to load the article content.
     */
    fun retryLoading() {
        _uiState.value = NewsArticleUiState(loading = true)
        loadArticle()
    }

    /**
     * Internal method to perform the article retrieval.
     * Updates the [_uiState] based on the result of the [getNewsArticleUseCase].
     */
    private fun loadArticle() {
        viewModelScope.launch {
            val articleId = stateHandle.get<String>(KEY_ARTICLE_ID)

            if (articleId != null) {
                val result = getNewsArticleUseCase.execute(articleId)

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
     * Handles a successful article retrieval by mapping it to the UI state.
     */
    private fun handleLoadingSuccess(article: NewsArticleEntity) {
        _uiState.value = articleMapper.map(article)
    }

    /**
     * Handles article retrieval failure by updating the UI state with the error.
     */
    private fun handleLoadingError(error: NewsError) {
        _uiState.value = NewsArticleUiState(error = error)
    }

}
