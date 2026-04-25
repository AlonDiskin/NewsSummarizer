package com.alon.newssummarizer.news.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.application.model.NewsFeed
import com.alon.newssummarizer.news.application.model.Result
import com.alon.newssummarizer.news.application.usecase.GetNewsFeedUseCase
import com.alon.newssummarizer.news.ui.model.NewsFeedUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel responsible for managing the state and logic of the news feed screen.
 *
 * This class orchestrates the retrieval of news data through [GetNewsFeedUseCase], 
 * transforms it into UI-ready state using [NewsFeedMapper], and exposes it via [uiState].
 * It ensures that the news feed is loaded upon initialization and provides a 
 * mechanism to manually refresh the content.
 *
 * @property newsFeedUseCase The use case for retrieving the combined news feed and preferences.
 * @property feedMapper Mapper used to convert domain models into [NewsFeedUiState].
 */
@HiltViewModel
class NewsFeedViewModel @Inject constructor(
    private val newsFeedUseCase: GetNewsFeedUseCase,
    private val feedMapper: NewsFeedMapper
) : ViewModel() {

    /**
     * Trigger for the news feed flow. Emitting to this flow restarts the data fetching process.
     */
    private val feedFlowTrigger = MutableSharedFlow<Unit>(replay = 0)

    /**
     * Internal state holder for the UI.
     */
    private val _uiState = MutableLiveData(generateLoadingState())

    /**
     * Observable UI state containing the news items, loading status, and any errors.
     */
    val uiState: LiveData<NewsFeedUiState> = _uiState

    init {
        viewModelScope.launch {
            feedFlowTrigger
                .onStart { emit(Unit) }
                .flatMapLatest { _ ->
                    newsFeedUseCase.execute()
                }
                .map { result ->
                    when(result) {
                        is Result.Success -> handleUpdateSuccess(result.data)
                        is Result.Failure -> handleUpdateError(result.error)
                    }
                }
                .collect {
                    println("Received UI state $it")
                    _uiState.value = it
                }
        }
    }

    /**
     * Manually triggers a refresh of the news feed.
     *
     * Resets the UI to a loading state and signals the underlying flow to re-fetch data.
     */
    fun refreshFeed() {
        _uiState.value = generateLoadingState()
        viewModelScope.launch {
            feedFlowTrigger.emit(Unit)
        }
    }

    /**
     * Maps a successful news feed result to a [NewsFeedUiState].
     */
    private fun handleUpdateSuccess(newsFeed: NewsFeed): NewsFeedUiState {
        return feedMapper.map(newsFeed)
    }

    /**
     * Creates an error UI state from a [NewsError].
     */
    private fun handleUpdateError(error: NewsError): NewsFeedUiState {
        // Here you might want to keep the current items if it's just a refresh fail
        // For now, we return the error state as you originally did
        return NewsFeedUiState(error = error)
    }

    /**
     * Creates a default UI state representing the loading phase.
     */
    private fun generateLoadingState(): NewsFeedUiState {
        return NewsFeedUiState(isLoading = true)
    }
}
