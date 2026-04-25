package com.alon.newssummarizer.news.application.model

/**
 * Sealed class representing potential errors that can occur in the news feature.
 */
sealed class NewsError {

    /**
     * Error indicating a problem with the device's internet connection.
     */
    object DeviceConnection : NewsError()

    /**
     * Error indicating that the remote news server returned an error or is unreachable.
     */
    object RemoteServer : NewsError()

    /**
     * Represents an internal or unexpected error, wrapping the original [Throwable].
     *
     * @property error The original exception that caused the internal error.
     */
    data class Internal(val error: Throwable) : NewsError()
}
