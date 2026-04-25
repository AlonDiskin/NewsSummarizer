package com.alon.newssummarizer.news.data.local

import com.alon.newssummarizer.news.application.entities.NewsArticleEntity
import com.alon.newssummarizer.news.application.entities.NewsArticleSummaryEntity
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.application.model.Result
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Component responsible for generating concise summaries of news articles using generative AI.
 *
 * This class orchestrates the interaction with the [GenerativeModel] and handles the 
 * transformation of raw article text into summarized content. It ensures operations are 
 * executed on a background thread using the provided [dispatcher].
 *
 * @property model The AI model used for content generation.
 * @property promptBuilder Builder used to construct domain-specific prompts for the AI.
 * @property dispatcher The coroutine dispatcher for background processing (defaults to [Dispatchers.IO]).
 */
@Singleton
class ArticleSummarizer @Inject constructor(
    private val model: GenerativeModel,
    private val promptBuilder: SummaryPromptBuilder,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO) {

    /**
     * Generates a summary for the provided article content.
     *
     * This method is main-safe as it performs the generation process on the background [dispatcher].
     * It handles successful generation, empty responses, and potential runtime errors.
     *
     * @param article The raw text of the article to be summarized.
     * @return A [Result] containing [NewsArticleSummaryEntity] on success, or a [NewsError]
     * if the generation fails or returns no content.
     */
    suspend fun generate(article: NewsArticleEntity): Result<NewsArticleSummaryEntity, NewsError> = withContext(dispatcher) {
        try {
            val response = model.generateContent(promptBuilder.create(article.content))
            val summary = response.text

            when {
                summary != null -> Result.Success(
                    NewsArticleSummaryEntity(
                        article.id,
                        article.title,
                        summary,
                        article.source,
                        article.published
                    )
                )
                else -> Result.Failure(
                    NewsError.Internal(
                        EmptyGenerationException(
                            response.candidates.firstOrNull()?.finishReason?.name ?: "No reason provided"
                        )
                    )
                )
            }
        } catch (error: Throwable) {
            Result.Failure(NewsError.Internal(error))
        }
    }
}
