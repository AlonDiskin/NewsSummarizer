package com.alon.newssummarizer.settings.api

import kotlinx.coroutines.flow.Flow

/**
 * Provider interface for accessing AI summarization user preferences.
 *
 * This interface allows components to observe changes in the user's preference 
 * regarding whether AI-generated summaries should be enabled or disabled.
 */
interface AiSummarizerPrefProvider {

    /**
     * Provides a continuous stream of the AI summarization enabled state.
     *
     * @return A [Flow] emitting `true` if AI summarization is enabled, `false` otherwise.
     */
    fun enabled(): Flow<Boolean>
}
