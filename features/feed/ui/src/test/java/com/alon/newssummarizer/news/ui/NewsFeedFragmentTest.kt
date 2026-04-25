package com.alon.newssummarizer.news.ui

import android.content.Context
import android.os.Looper
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelLazy
import androidx.navigation.Navigation
import androidx.navigation.testing.TestNavHostController
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.Visibility
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isEnabled
import androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.ui.controller.NewsFeedFragment
import com.alon.newssummarizer.news.ui.model.NewsFeedUiState
import com.alon.newssummarizer.news.ui.model.NewsItemUiState
import com.alon.newssummarizer.news.ui.viewmodel.NewsFeedViewModel
import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.verify
import org.hamcrest.CoreMatchers.allOf
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows
import org.robolectric.annotation.LooperMode

@RunWith(AndroidJUnit4::class)
@LooperMode(LooperMode.Mode.PAUSED)
class NewsFeedFragmentTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    // Activity scenario to host fragment under test.
    private lateinit var scenario: ActivityScenario<HiltTestActivity>

    // Collaborators
    private val viewModel: NewsFeedViewModel = mockk()

    // Stubs
    private val uiState = MutableLiveData(NewsFeedUiState(isLoading = true))

    @Before
    fun setUp() {
        // Stub view model creation with test mock
        mockkConstructor(ViewModelLazy::class)
        every { anyConstructed<ViewModelLazy<ViewModel>>().value } returns viewModel

        // Stub mocked view model
        every { viewModel.uiState } returns uiState

        // Launch fragment under test
        scenario = launchFragmentInHiltContainer<NewsFeedFragment>()
        Shadows.shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun `show loading indicator while feed is loading`() {
        // Given

        // Then
        onView(withId(R.id.loading_indicator))
            .check(matches(isDisplayed()))
    }

    @Test
    fun `show news items when feed is loaded`() {
        // Given
        val state = NewsFeedUiState(
            items = listOf(
                NewsItemUiState(
                    "1",
                    "title_1",
                    "",
                    "source_1",
                    "published_1"
                )
            ),
            isSummarizationEnabled = true
        )

        // When
        uiState.value = state
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        Thread.sleep(1000)

        // Then
        onView(withId(R.id.news_title))
            .check(
                matches(
                    allOf(
                        withText(state.items[0].title),
                        isDisplayed()
                    )
                )
            )
        onView(withId(R.id.news_source))
            .check(
                matches(
                    allOf(
                        withText(state.items[0].source),
                        isDisplayed()
                    )
                )
            )
        onView(withId(R.id.news_date))
            .check(
                matches(
                    allOf(
                        withText(state.items[0].published),
                        isDisplayed()
                    )
                )
            )
        onView(withId(R.id.ai_summary_button))
            .check(matches(isEnabled()))
        onView(withId(R.id.loading_indicator))
            .check(matches(withEffectiveVisibility(Visibility.GONE)))
    }

    @Test
    fun `show error message with retry option when summary loading fail due to device connection error`() {
        // Given
        val error = NewsError.DeviceConnection
        val expectedErrorMessage = ApplicationProvider.getApplicationContext<Context>()
            .getString(R.string.device_connection_error)
        val expectedRetryButton = ApplicationProvider.getApplicationContext<Context>()
            .getString(R.string.button_retry)

        every { viewModel.refreshFeed() } returns Unit

        // When
        uiState.value = NewsFeedUiState(error = error)
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Then
        onView(withText(expectedErrorMessage))
            .check(matches(isDisplayed()))

        // When
        onView(withText(expectedRetryButton))
            .perform(click())
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Then
        verify(exactly = 1) { viewModel.refreshFeed() }
    }

    @Test
    fun `show error message with retry option when summary loading fail due to remote server error`() {
        // Given
        val error = NewsError.RemoteServer
        val expectedErrorMessage = ApplicationProvider.getApplicationContext<Context>()
            .getString(R.string.remote_server_error)
        val expectedRetryButton = ApplicationProvider.getApplicationContext<Context>()
            .getString(R.string.button_retry)

        every { viewModel.refreshFeed() } returns Unit

        // When
        uiState.value = NewsFeedUiState(error = error)
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Then
        onView(withText(expectedErrorMessage))
            .check(matches(isDisplayed()))

        // When
        onView(withText(expectedRetryButton))
            .perform(click())
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Then
        verify(exactly = 1) { viewModel.refreshFeed() }
    }

    @Test
    fun `show error message when summary loading fail due to internal feature error`() {
        // Given
        val error = NewsError.Internal(mockk())
        val expectedErrorMessage = ApplicationProvider.getApplicationContext<Context>()
            .getString(R.string.news_feature_error)

        // When
        uiState.value = NewsFeedUiState(error = error)
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Then
        onView(withText(expectedErrorMessage))
            .check(matches(isDisplayed()))
    }

    @Test
    fun `open article summary screen when user select to view news item summary`() {
        // Given
        val state = NewsFeedUiState(
            items = listOf(
                NewsItemUiState(
                    "1",
                    "title_1",
                    "",
                    "source_1",
                    "published_1"
                )
            ),
            isSummarizationEnabled = true
        )
        val context = ApplicationProvider.getApplicationContext<Context>()
        val navController = TestNavHostController(context)
        uiState.value = state

        scenario.onActivity { activity ->
            // Set the graph on the TestNavHostController
            val fragment = activity.supportFragmentManager.fragments.first()!!
            navController.setGraph(R.navigation.news_nav_graph)
            navController.setCurrentDestination(R.id.newsFeedFragment)

            // Make the NavController available via the findNavController() APIs
            Navigation.setViewNavController(fragment.requireView(), navController)
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // When
        onView(withId(R.id.ai_summary_button))
            .perform(click())
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Then
        assertThat(navController.currentDestination?.id).isEqualTo(R.id.newsArticleSummaryDialog)
    }

    @Test
    fun `open article detail screen when user select to view news item article`() {
        // Given
        val state = NewsFeedUiState(
            items = listOf(
                NewsItemUiState(
                    "1",
                    "title_1",
                    "",
                    "source_1",
                    "published_1"
                )
            ),
            isSummarizationEnabled = true
        )
        val context = ApplicationProvider.getApplicationContext<Context>()
        val navController = TestNavHostController(context)
        uiState.value = state

        scenario.onActivity { activity ->
            // Set the graph on the TestNavHostController
            val fragment = activity.supportFragmentManager.fragments.first()!!
            navController.setGraph(R.navigation.news_nav_graph)
            navController.setCurrentDestination(R.id.newsFeedFragment)

            // Make the NavController available via the findNavController() APIs
            Navigation.setViewNavController(fragment.requireView(), navController)
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // When
        onView(withId(R.id.background_card))
            .perform(click())
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Then
        assertThat(navController.currentDestination?.id).isEqualTo(R.id.newsArticleFragment)
    }
}