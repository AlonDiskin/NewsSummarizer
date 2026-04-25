package com.alon.newssummarizer.news.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit API definition for the Feedly service.
 *
 * Provides methods to interact with Feedly's cloud endpoints for retrieving news feeds
 * and individual content entries.
 */
interface FeedlyApi {

    /**
     * Retrieves the contents of a specific news stream.
     *
     * @param streamId The unique identifier for the feed or category stream.
     * @param count The maximum number of items to return in the response.
     * @return A [FeedlyFeedResponse] containing the metadata and list of items for the requested stream.
     */
    @GET(FEEDLY_FEED_PATH)
    suspend fun getTechNewsFeed(
        @Query(FEEDLY_FEED_ID_PARAM) streamId: String,
        @Query(FEEDLY_FEED_SIZE_PARAM) count: Int
    ): FeedlyFeedResponse

    /**
     * Retrieves detailed content for a specific news entry.
     *
     * Note: The Feedly API returns entry details as a list, even when requesting a single ID.
     *
     * @param entryId The unique identifier of the entry to retrieve.
     * @return A list of [FeedlyEntryResponse] containing the entry's full content and metadata.
     */
    @GET(FEEDLY_ENTRY_PATH)
    suspend fun getEntry(
        @Path(FEEDLY_ENTRY_ID_PARAM) entryId: String
    ): List<FeedlyEntryResponse>
}
