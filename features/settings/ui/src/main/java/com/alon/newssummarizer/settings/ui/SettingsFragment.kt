package com.alon.newssummarizer.settings.ui

import android.os.Bundle
import androidx.preference.PreferenceFragmentCompat

/**
 * A fragment that provides a user interface for managing application settings.
 *
 * This fragment extends [PreferenceFragmentCompat] and automatically inflates its 
 * interface from an XML resource, allowing users to toggle features like 
 * AI summarization.
 */
class SettingsFragment : PreferenceFragmentCompat() {
    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.root_preferences, rootKey)
    }
}