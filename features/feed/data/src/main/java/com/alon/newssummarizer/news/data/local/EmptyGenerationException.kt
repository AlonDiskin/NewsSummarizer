package com.alon.newssummarizer.news.data.local

/**
 * Exception thrown when the AI model fails to generate any text content.
 *
 * @param reason The reason provided by the generation model for the empty output (e.g., safety filters).
 */
class EmptyGenerationException(reason: String) : Exception(reason)
