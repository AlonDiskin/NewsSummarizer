package com.alon.newssummarizer.news.data.local

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Builder class for constructing the prompt used for AI-based article summarization.
 * 
 * This class encapsulates the instructions provided to the AI model to ensure
 * consistent and high-quality summary outputs.
 */
@Singleton
class SummaryPromptBuilder @Inject constructor() {

    companion object {
        /**
         * The instruction header prepended to the article content.
         */
        const val INTRO = """"
            I am providing a news article in HTML format. 
            1. Ignore all HTML tags and attributes.
            2. Summarize the actual text content into a bulleted list.           
            3. Use no more then 5 bullet points.
            4. Provide the output in plain text.

            Article Content:           
            """
    }

    /**
     * Combines the prompt instructions with the provided [article] text.
     * 
     * @param article The raw article content to be summarized.
     * @return A fully constructed prompt string ready for the AI model.
     */
    fun create(article: String): String {
        return (INTRO + article).trimIndent()
    }
}
