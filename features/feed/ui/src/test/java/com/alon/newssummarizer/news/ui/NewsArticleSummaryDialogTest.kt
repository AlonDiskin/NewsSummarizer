package com.alon.newssummarizer.news.ui

import android.content.Context
import android.content.Intent
import android.os.Looper
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelLazy
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra
import androidx.test.espresso.intent.matcher.IntentMatchers.hasType
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isEnabled
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.alon.newssummarizer.news.application.model.NewsError
import com.alon.newssummarizer.news.ui.controller.NewsArticleSummaryDialog
import com.alon.newssummarizer.news.ui.model.NewsArticleSummaryUiState
import com.alon.newssummarizer.news.ui.viewmodel.NewsArticleSummaryViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.verify
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.not
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows
import org.robolectric.annotation.LooperMode

@RunWith(AndroidJUnit4::class)
@LooperMode(LooperMode.Mode.PAUSED)
class NewsArticleSummaryDialogTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    // Activity scenario to host dialog under test.
    private lateinit var scenario: ActivityScenario<HiltTestActivity>

    // Collaborators
    private val viewModel: NewsArticleSummaryViewModel = mockk()

    // Stub data
    private val uiState = MutableLiveData(NewsArticleSummaryUiState(loading = true))

    @Before
    fun setUp() {
        Intents.init()
        // Stub view model creation with test mock
        mockkConstructor(ViewModelLazy::class)
        every { anyConstructed<ViewModelLazy<ViewModel>>().value } returns viewModel

        // Stub mocked view model
        every { viewModel.uiState } returns uiState

        // Launch dialog under test host
        scenario = ActivityScenario.launch(HiltTestActivity::class.java)
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Launch dialog under test
        scenario.onActivity { activity ->
            val dialog = NewsArticleSummaryDialog()
            dialog.show(activity.supportFragmentManager,"summary dialog")
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle()
    }

    @After
    fun tearDown() {
        Intents.release()
    }

    @Test
    fun `show progress indicator while summary is loaded`() {
        // Given

        // Then
        onView(withId(R.id.loading_indicator))
            .inRoot(isDialog())
            .check(matches(isDisplayed()))
    }

    @Test
    fun `show summary when its loaded`() {
        // Given
        val summary = NewsArticleSummaryUiState(
            "id",
            "title",
            "summary",
            "source",
            "published"
        )

        // When
        uiState.value = summary
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Then
        onView(withId(R.id.loading_indicator))
            .inRoot(isDialog())
            .check(matches(not(isDisplayed())))
        onView(withId(R.id.article_title))
            .inRoot(isDialog())
            .check(matches(
                allOf(
                    isDisplayed(),
                    withText(summary.title)
                )
            ))
        onView(withId(R.id.article_metadata))
            .inRoot(isDialog())
            .check(matches(
                allOf(
                    isDisplayed(),
                    withText(summary.source + " • " + summary.published)
                )
            ))
        onView(withId(R.id.summary_text))
            .inRoot(isDialog())
            .check(matches(
                allOf(
                    isDisplayed(),
                    withText(summary.summary)
                )
            ))
    }

    @Test
    fun `show error message with retry option when summary loading fail due to device connection error`() {
        // Given
        val error = NewsError.DeviceConnection
        val expectedErrorMessage = ApplicationProvider.getApplicationContext<Context>()
            .getString(R.string.device_connection_error)
        val expectedRetryAction = ApplicationProvider.getApplicationContext<Context>()
            .getString(R.string.button_retry)

        every { viewModel.retryLoading() } returns Unit

        // When
        uiState.value = NewsArticleSummaryUiState(error = error)
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Then
        onView(withText(expectedErrorMessage))
            .inRoot(isDialog())
            .check(matches(isDisplayed()))

        // When
        onView(withText(expectedRetryAction))
            .inRoot(isDialog())
            .perform(click())
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Then
        verify(exactly = 1) { viewModel.retryLoading() }
    }

    @Test
    fun `show error message with retry option when summary loading fail due to remote server error`() {
        // Given
        val error = NewsError.RemoteServer
        val expectedErrorMessage = ApplicationProvider.getApplicationContext<Context>()
            .getString(R.string.remote_server_error)
        val expectedRetryAction = ApplicationProvider.getApplicationContext<Context>()
            .getString(R.string.button_retry)

        every { viewModel.retryLoading() } returns Unit

        // When
        uiState.value = NewsArticleSummaryUiState(error = error)
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Then
        onView(withText(expectedErrorMessage))
            .inRoot(isDialog())
            .check(matches(isDisplayed()))

        // When
        onView(withText(expectedRetryAction))
            .inRoot(isDialog())
            .perform(click())
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Then
        verify(exactly = 1) { viewModel.retryLoading() }
    }

    @Test
    fun `show error message when summary loading fail due to internal feature error`() {
        // Given
        val error = NewsError.Internal(mockk())
        val expectedErrorMessage = ApplicationProvider.getApplicationContext<Context>()
            .getString(R.string.news_feature_error)

        // When
        uiState.value = NewsArticleSummaryUiState(error = error)
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Then
        onView(withText(expectedErrorMessage))
            .inRoot(isDialog())
            .check(matches(isDisplayed()))
    }

    @Test
    fun `share button is disabled when summary is loading`() {
        // Given
        uiState.value = NewsArticleSummaryUiState(loading = true)
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Then
        onView(withId(R.id.share_button))
            .inRoot(isDialog())
            .check(matches(not(isEnabled())))
    }

    @Test
    fun `share button is enabled when summary is loaded`() {
        // Given
        uiState.value = NewsArticleSummaryUiState(loading = false, title = "Title", summary = "Summary")
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Then
        onView(withId(R.id.share_button))
            .inRoot(isDialog())
            .check(matches(isEnabled()))
    }

    @Test
    fun `clicking share button starts sharing intent with correct content`() {
        // Given
        val title = "Test Article"
        val summary = "This is a test summary."
        uiState.value = NewsArticleSummaryUiState(loading = false, title = title, summary = summary)
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // When
        onView(withId(R.id.share_button))
            .inRoot(isDialog())
            .perform(click())
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Then
        intended(allOf(
            hasAction(Intent.ACTION_CHOOSER),
            hasExtra(Intent.EXTRA_INTENT, allOf(
                hasAction(Intent.ACTION_SEND),
                hasType("text/plain")
            ))
        ))
    }
}