package com.alon.newssummarizer.settings.ui

import android.content.SharedPreferences
import com.alon.newssummarizer.settings.api.AiSummarizerPrefProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of [AiSummarizerPrefProvider] that uses [SharedPreferences] to store and retrieve
 * user settings for AI summarization.
 *
 * This implementation uses a [callbackFlow] to observe changes to the preferences in real-time.
 *
 * @property prefKey The key used to store the AI summarization preference in [SharedPreferences].
 * @property prefs The [SharedPreferences] instance where the preference is stored.
 */
@Singleton
class AiSummarizerPrefProviderImpl @Inject constructor(private val prefKey: String,
                                                       private val prefs: SharedPreferences)
    : AiSummarizerPrefProvider {

    /**
     * Provides a continuous stream of the AI summarization enabled state from [SharedPreferences].
     *
     * The flow emits the initial value upon collection and then emits new values whenever
     * the preference associated with [prefKey] is updated.
     *
     * @return A [Flow] emitting the current and future states of the AI summarization preference.
     */
    override fun enabled(): Flow<Boolean> = callbackFlow {
        // create app prefs listener
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            // if change updated in ai summarizer pref, emit it
            if (prefKey == key) {
                trySend(prefs.getBoolean(key, false))
            }
        }
        // register listener
        prefs.registerOnSharedPreferenceChangeListener(listener)
        // emit current value
        trySend(prefs.getBoolean(prefKey, false))

        // unregister listener when flow is closed
        awaitClose {
            prefs.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }
}
