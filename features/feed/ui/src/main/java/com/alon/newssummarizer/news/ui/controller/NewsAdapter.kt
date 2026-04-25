package com.alon.newssummarizer.news.ui.controller

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.alon.newssummarizer.news.ui.databinding.ItemNewsBinding
import com.alon.newssummarizer.news.ui.model.NewsItemUiState

/**
 * [androidx.recyclerview.widget.ListAdapter] for displaying a list of news items.
 *
 * @property isSummarizationEnabled Whether the AI summarization feature is active globally.
 * @property onNewsItemClick Callback triggered when a news item is clicked.
 * @property onSummarizeClick Callback triggered when the AI summary button is clicked.
 */
class NewsAdapter(
    private var isSummarizationEnabled: Boolean = false,
    private val onNewsItemClick: (NewsItemUiState) -> Unit,
    private val onSummarizeClick: (NewsItemUiState) -> Unit
) : ListAdapter<NewsItemUiState, NewsAdapter.NewsViewHolder>(NewsDiffCallback()) {

    /**
     * Updates the global summarization state and refreshes the list.
     */
    fun updateSummarizationState(enabled: Boolean) {
        isSummarizationEnabled = enabled
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewsViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        val binding = ItemNewsBinding.inflate(layoutInflater, parent, false)
        return NewsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NewsViewHolder, position: Int) {
        holder.bind(getItem(position), isSummarizationEnabled)
    }

    inner class NewsViewHolder(private val binding: ItemNewsBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onNewsItemClick(getItem(position))
                }
            }
            binding.aiSummaryButton.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onSummarizeClick(getItem(position))
                }
            }
        }

        fun bind(
            item: NewsItemUiState,
            summarizationEnabled: Boolean
        ) {
            binding.newsItem = item
            binding.isSummarizationEnabled = summarizationEnabled
            binding.executePendingBindings()
        }
    }

    private class NewsDiffCallback : DiffUtil.ItemCallback<NewsItemUiState>() {
        override fun areItemsTheSame(oldItem: NewsItemUiState, newItem: NewsItemUiState): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: NewsItemUiState, newItem: NewsItemUiState): Boolean {
            return oldItem == newItem
        }
    }
}