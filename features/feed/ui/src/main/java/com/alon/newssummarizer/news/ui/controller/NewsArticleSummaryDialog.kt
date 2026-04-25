package com.alon.newssummarizer.news.ui.controller

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.ui.R
import com.alon.newssummarizer.news.ui.databinding.DialogNewsSummaryBinding
import com.alon.newssummarizer.news.ui.viewmodel.NewsArticleSummaryViewModel
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.migration.OptionalInject

/**
 * A dialog fragment that displays an AI-generated summary of a news article.
 *
 * This dialog leverages [NewsArticleSummaryViewModel] to fetch and manage the summary data.
 * It provides a clean, focused view of the summary content and handles error states
 * with a retry mechanism using a [Snackbar].
 */
@OptionalInject
@AndroidEntryPoint
class NewsArticleSummaryDialog : DialogFragment() {

    private var _binding: DialogNewsSummaryBinding? = null
    
    /**
     * Reference to the binding class for this dialog's layout.
     * Valid only between [onCreateView] and [onDestroyView].
     */
    private val binding get() = _binding!!
    
    private val viewModel: NewsArticleSummaryViewModel by viewModels()
    private var errorSnackbar: Snackbar? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogNewsSummaryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            // Update the UI with the latest summary state
            binding.summaryState = state

            // Handle errors by showing a snackbar if an error is present
            if (state.error != null) {
                handleArticleSummaryUpdateError(state.error)
            } else {
                errorSnackbar?.dismiss()
            }
        }

        binding.doneButton.setOnClickListener {
            this.dismiss()
        }

        binding.shareButton.setOnClickListener {
            val state = viewModel.uiState.value
            if (state != null && !state.loading && state.error == null) {
                shareSummary(state.title, state.summary)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // Fix: Make dialog window transparent to allow card corner radius to be visible
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        
        // Set dialog width to match parent for better readability on various screen sizes
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    override fun onDestroyView() {
        // Dismiss snackbar to ensure it doesn't hold onto the view hierarchy
        errorSnackbar?.dismiss()
        errorSnackbar = null
        super.onDestroyView()
        _binding = null
    }

    /**
     * Creates and starts a sharing intent for the article summary.
     */
    private fun shareSummary(title: String, summary: String) {
        val shareText = getString(R.string.share_article_summary_format, title, summary)
        val sendIntent: Intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, null)
        startActivity(shareIntent)
    }

    /**
     * Shows a [Snackbar] with an error message and a retry action for network-related errors.
     *
     * @param error The [NewsError] that occurred while fetching the summary.
     */
    private fun handleArticleSummaryUpdateError(error: NewsError) {
        val message = when(error) {
            is NewsError.RemoteServer -> getString(R.string.remote_server_error)
            is NewsError.DeviceConnection -> getString(R.string.device_connection_error)
            is NewsError.Internal -> getString(R.string.news_feature_error)
        }


        // Use Snackbar with INDEFINITE length so the user has time to read and act
        errorSnackbar = Snackbar.make(dialog?.window?.decorView ?: requireView(), message, Snackbar.LENGTH_INDEFINITE).apply {
            if (error is NewsError.RemoteServer || error is NewsError.DeviceConnection) {
                setAction(getString(R.string.button_retry)) {
                    viewModel.retryLoading()
                }
            }
            show()
        }
    }
}
