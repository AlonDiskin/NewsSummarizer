package com.alon.newssummarizer.news.ui.controller

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.ui.R
import com.alon.newssummarizer.news.ui.databinding.FragmentNewsFeedBinding
import com.alon.newssummarizer.news.ui.model.NewsItemUiState
import com.alon.newssummarizer.news.ui.viewmodel.NewsArticleSummaryViewModel
import com.alon.newssummarizer.news.ui.viewmodel.NewsArticleViewModel
import com.alon.newssummarizer.news.ui.viewmodel.NewsFeedViewModel
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.migration.OptionalInject
import kotlin.getValue

/**
 * Fragment responsible for displaying the main news feed.
 *
 * This fragment manages the [RecyclerView] that displays news items, handles user
 * interactions for viewing articles and generating summaries, and observes the
 * [NewsFeedViewModel] to update the UI state.
 */
@OptionalInject
@AndroidEntryPoint
class NewsFeedFragment : Fragment() {

    private var _binding: FragmentNewsFeedBinding? = null
    
    /**
     * Reference to the binding class for this fragment's layout.
     * Valid only between [onCreateView] and [onDestroyView].
     */
    private val binding get() = _binding!!
    
    private val viewModel: NewsFeedViewModel by viewModels()
    private var errorSnackbar: Snackbar? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNewsFeedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup news items adapter
        val adapter = NewsAdapter(
            onNewsItemClick = ::handleNewsItemClick,
            onSummarizeClick = ::handleNewsItemSummarizeClick
        )
        binding.newsRecyclerView.adapter = adapter

        // Observe view model state
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            // Update the adapter with the new data
            adapter.submitList(state.items)
            adapter.updateSummarizationState(state.isSummarizationEnabled)

            // Show or hide loading indicator based on the state
            binding.loadingIndicator.visibility = if (state.isLoading) View.VISIBLE else View.GONE

            // Handle errors
            if (state.error != null) {
                handleNewsUpdateError(state.error)
            } else {
                errorSnackbar?.dismiss()
            }
        }
    }

    override fun onDestroyView() {
        // 1. Dismiss snackbar to ensure it doesn't hold onto the view hierarchy
        errorSnackbar?.dismiss()
        errorSnackbar = null
        
        // 2. Explicitly clear the adapter to break the view -> fragment cycle immediately
        binding.newsRecyclerView.adapter = null
        
        super.onDestroyView()
        
        // 3. Clear the binding reference
        _binding = null
    }

    /**
     * Handles clicks on a news item by opening the article detail screen.
     */
    private fun handleNewsItemClick(item: NewsItemUiState) {
        openNewsArticle(item.id)
    }

    /**
     * Handles clicks on the AI summary button by opening the summary dialog.
     */
    private fun handleNewsItemSummarizeClick(item: NewsItemUiState) {
        openNewsArticleSummary(item.id)
    }

    /**
     * Navigates to the article summary dialog for the given [articleId].
     */
    private fun openNewsArticleSummary(articleId: String) {
        val bundle = bundleOf(NewsArticleSummaryViewModel.KEY_ARTICLE_ID to articleId)
        findNavController().navigate(R.id.action_newsFeedFragment_to_newsArticleSummaryDialog, bundle)
    }

    /**
     * Navigates to the article detail screen for the given [articleId].
     */
    private fun openNewsArticle(articleId: String) {
        val bundle = bundleOf(NewsArticleViewModel.KEY_ARTICLE_ID to articleId)
        findNavController().navigate(R.id.action_newsFeedFragment_to_newsArticleFragment, bundle)
    }

    /**
     * Shows a [Snackbar] with an error message and a retry action for network-related errors.
     * The snackbar remains visible until dismissed by the user or an action is performed.
     */
    private fun handleNewsUpdateError(error: NewsError) {
        val message = when(error) {
            is NewsError.RemoteServer -> getString(R.string.remote_server_error)
            is NewsError.DeviceConnection -> getString(R.string.device_connection_error)
            is NewsError.Internal -> getString(R.string.news_feature_error)
        }

        // Use LENGTH_INDEFINITE to make it permanent until dismissed
        errorSnackbar = Snackbar.make(binding.root, message, Snackbar.LENGTH_INDEFINITE).apply {
            if (error is NewsError.RemoteServer || error is NewsError.DeviceConnection) {
                setAction(getString(R.string.button_retry)) {
                    viewModel.refreshFeed()
                }
            }
            show()
        }
    }
}
