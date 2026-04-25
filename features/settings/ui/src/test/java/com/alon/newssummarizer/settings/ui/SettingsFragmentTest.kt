package com.alon.newssummarizer.settings.ui

import androidx.fragment.app.testing.FragmentScenario
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.preference.PreferenceManager
import androidx.preference.SwitchPreferenceCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsFragmentTest {

    // System under test
    private lateinit var scenario: FragmentScenario<SettingsFragment>

    // Collaborators
    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)

    @Before
    fun setUp() {
        scenario = launchFragmentInContainer<SettingsFragment>(
            themeResId = com.google.android.material.R.style.Theme_MaterialComponents_DayNight
        )

    }

    @Test
    fun aiSummarizerPrefShouldBeDisabled_AsDefault() {
        // Given

        // Then
        scenario.onFragment { fragment ->
            val key = fragment.getString(R.string.key_enable_ai_summarizer)
            val aiSwitch = fragment.findPreference<SwitchPreferenceCompat>(key)
            val expectedSummary = fragment.getString(R.string.ai_summarizer_summarization_is_disabled)
            val expectedToggle = false
            val expectedValue = false

            assertThat(aiSwitch?.isChecked).isEqualTo(expectedToggle)
            assertThat(prefs.getBoolean(key,expectedValue)).isEqualTo(expectedValue)
            onView(withText(expectedSummary))
                .check(matches(isDisplayed()))
        }
    }

    @Test
    fun showAiSummarizerPrefEnabledSummarization_WhenPrefEnabled() {
        // Given

        // Then
        scenario.onFragment { fragment ->
            val key = fragment.getString(R.string.key_enable_ai_summarizer)
            val aiSwitch = fragment.findPreference<SwitchPreferenceCompat>(key)
            val expectedSummary = fragment.getString(R.string.ai_summarizer_ai_summarization_enabled)

            // When
            aiSwitch!!.performClick()

            // Then
            onView(withText(expectedSummary))
                .check(matches(isDisplayed()))
        }
    }
}