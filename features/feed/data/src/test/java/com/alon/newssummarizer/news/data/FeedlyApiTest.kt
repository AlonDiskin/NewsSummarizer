package com.alon.newssummarizer.news.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.alon.newssummarizer.news.data.remote.FEEDLY_FEED_SIZE
import com.alon.newssummarizer.news.data.remote.FeedlyApi
import com.alon.newssummarizer.news.data.remote.FeedlyEntryResponse
import com.alon.newssummarizer.news.data.remote.FeedlyFeedResponse
import com.alon.newssummarizer.news.data.remote.TECH_NEWS_FEED
import com.google.common.truth.Truth.assertThat
import com.google.gson.Gson
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File

@RunWith(AndroidJUnit4::class)
class FeedlyApiTest {

    // System under test
    private lateinit var api: FeedlyApi

    // Collaborator
    private val server = MockWebServer()

    @Before
    fun setUp() {
        // Start mocked web server
        server.start()

        // Init feedly api client
        val logging = HttpLoggingInterceptor()
        logging.level = HttpLoggingInterceptor.Level.BASIC
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
        api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()
            .create(FeedlyApi::class.java)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun getNewsFeedFromServerAndMapResponse() = runTest {
        // Test case fixture
        val dispatcher = object : Dispatcher() {
            val feedResourcePath = "feedly_news_feed.json"
            val expectedFeedId = "feed/http://theverge.com/rss/index.xml"
            val expectedSize = "20"

            override fun dispatch(request: RecordedRequest): MockResponse {
                val feedPath = "/streams/contents"

                return when(request.requestUrl?.toUri()?.path) {
                    feedPath -> {
                        if (
                            request.requestUrl!!.queryParameter("streamId") == expectedFeedId &&
                            request.requestUrl!!.queryParameter("count") == expectedSize
                        ) {
                            MockResponse()
                                .setBody(getJsonFromResource(feedResourcePath))
                                .setResponseCode(200)
                        } else {
                            MockResponse().setResponseCode(404)
                        }
                    }

                    else -> MockResponse().setResponseCode(404)
                }
            }
        }

        // Given remote api server is running and api client is initialized
        server.dispatcher = dispatcher

        // When api client sends get request to server for existing feed items
        val response = api.getTechNewsFeed(TECH_NEWS_FEED, FEEDLY_FEED_SIZE)

        // Then api should map server response to expected data model
        val gson = Gson()
        val serverJson = getJsonFromResource(dispatcher.feedResourcePath)
        val expectedApiResponse = gson.fromJson(serverJson, FeedlyFeedResponse::class.java)

        assertThat(response).isEqualTo(expectedApiResponse)
    }

    @Test
    fun getNewsEntryFromServerAndMapResponse() = runTest {
        // Test case fixture
        val dispatcher = object : Dispatcher() {
            val entryResourcePath = "feedly_news_entry.json"
            val expectedEntryId = "jF8788AjyYTDSGnr0rgzJ1ivOGtuQxU9kz47w6Gbeng=_19cec7447bd:8fde6e:7d8a2c4"

            override fun dispatch(request: RecordedRequest): MockResponse {
                val entryPath = "/entries/$expectedEntryId"

                return when(request.requestUrl?.toUri()?.path) {
                    entryPath -> MockResponse()
                            .setBody(getJsonFromResource(entryResourcePath))
                            .setResponseCode(200)

                    else -> MockResponse().setResponseCode(404)
                }
            }
        }

        // Given remote api server is running and api client is initialized
        server.dispatcher = dispatcher

        // When api client sends get request to server for existing feed entry
        val response = api.getEntry(dispatcher.expectedEntryId)

        // Then api should map server response to expected data model
        val gson = Gson()
        val serverJson = getJsonFromResource(dispatcher.entryResourcePath)
        val expectedApiResponse = gson.fromJson(serverJson, Array<FeedlyEntryResponse>::class.java).toList()

        assertThat(response).isEqualTo(expectedApiResponse)
    }

    private fun getJsonFromResource(resource: String): String {
        val topLevelClass = object : Any() {}.javaClass.enclosingClass!!
        val jsonResource = topLevelClass.classLoader!! // javaClass.classLoader
            .getResource(resource)

        return File(jsonResource.toURI()).readText()
    }
}