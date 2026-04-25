package com.alon.newssummarizer.news.data.remote

import com.alon.newssummarizer.news.application.model.NewsError
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NetworkErrorHandler @Inject constructor() {

    fun handle(error: Exception): NewsError {
        return when (error) {
            // Retrofit calls that return the body type throw either IOException for
            // network failures, or HttpException for any non-2xx HTTP status codes.
            // This code reports all errors to the UI
            is IOException -> NewsError.DeviceConnection
            is HttpException -> NewsError.RemoteServer
            else -> NewsError.Internal(error)
        }
    }
}