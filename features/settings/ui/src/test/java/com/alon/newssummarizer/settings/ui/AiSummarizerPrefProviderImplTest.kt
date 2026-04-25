package com.alon.newssummarizer.settings.ui

import androidx.preference.PreferenceManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AiSummarizerPrefProviderImplTest {

    // Test subject
    private lateinit var provider: AiSummarizerPrefProviderImpl

    // Collaborators
    private val prefs = PreferenceManager.getDefaultSharedPreferences(
        ApplicationProvider.getApplicationContext()
    )
    private val prefKey = "ai_summarizer_key"

    @Before
    fun setUp() {
        provider = AiSummarizerPrefProviderImpl(prefKey, prefs)
    }

    @Test
    fun emitPrefCurrentValueAndUpcomingUpdates() = runTest {
        // Given
        val initialValue = false
        val updateValue = true
        prefs.edit().putBoolean(prefKey, initialValue).commit()

        // When
        provider.enabled().test {
            // Then
            assertThat(awaitItem()).isEqualTo(initialValue)

            // When
            prefs.edit().putBoolean(prefKey, updateValue).commit()

            // Then
            assertThat(awaitItem()).isEqualTo(updateValue)
        }
    }
}