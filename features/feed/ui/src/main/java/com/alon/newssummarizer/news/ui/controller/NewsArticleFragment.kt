package com.alon.newssummarizer.news.ui.controller

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.ui.R
import com.alon.newssummarizer.news.ui.databinding.FragmentNewsArticleBinding
import com.alon.newssummarizer.news.ui.viewmodel.NewsArticleViewModel
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment responsible for displaying the full content of a news article.
 *
 * This fragment observes the [NewsArticleViewModel] to update its UI with article details,
 * handling loading and error states appropriately using Data Binding and a [Snackbar].
 */
@AndroidEntryPoint
class NewsArticleFragment : Fragment() {

    private var _binding: FragmentNewsArticleBinding? = null
    
    /**
     * Reference to the binding class for this fragment's layout.
     * Valid only between [onCreateView] and [onDestroyView].
     */
    private val binding get() = _binding!!
    
    private val viewModel: NewsArticleViewModel by viewModels()
    private var errorSnackbar: Snackbar? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNewsArticleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            // Update the UI with the new data
            binding.newsArticle = state

            // Handle errors
            if (state.error != null) {
                handleNewsUpdateError(state.error)
            } else {
                errorSnackbar?.dismiss()
            }
        }

        binding.shareButton.setOnClickListener {
            val state = viewModel.uiState.value
            if (state != null && !state.loading && state.error == null) {
                shareArticle(state.title, state.url)
            }
        }

        binding.viewSourceButton.setOnClickListener {
            val state = viewModel.uiState.value
            if (state != null && !state.loading && state.error == null) {
                openArticleInBrowser(state.url)
            }
        }
    }

    override fun onDestroyView() {
        // Dismiss snackbar to ensure it doesn't hold onto the view hierarchy
        errorSnackbar?.dismiss()
        errorSnackbar = null
        super.onDestroyView()
        _binding = null
    }

    /**
     * Starts a sharing intent for the article.
     */
    private fun shareArticle(title: String, url: String) {
        val shareText = getString(R.string.share_article_format, url)
        val sendIntent: Intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            putExtra(Intent.EXTRA_SUBJECT, title)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, null)
        startActivity(shareIntent)
    }

    /**
     * Opens the article URL in a web browser.
     */
    private fun openArticleInBrowser(url: String) {
        if (url.isNotEmpty()) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        }
    }

    /**
     * Shows a [Snackbar] with an error message and a retry action for network-related errors.
     *
     * @param error The [NewsError] that occurred.
     */
    private fun handleNewsUpdateError(error: NewsError) {
        val message = when(error) {
            is NewsError.RemoteServer -> getString(R.string.remote_server_error)
            is NewsError.DeviceConnection -> getString(R.string.device_connection_error)
            is NewsError.Internal -> getString(R.string.news_feature_error)
        }

        errorSnackbar = Snackbar.make(binding.root, message, Snackbar.LENGTH_INDEFINITE).apply {
            if (error is NewsError.RemoteServer || error is NewsError.DeviceConnection) {
                setAction(getString(R.string.button_retry)) {
                    viewModel.retryLoading()
                }
            }
            show()
        }
    }
}
