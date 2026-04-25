package com.alon.newssummarizer.news.ui.viewmodel

import android.text.format.DateUtils
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Utility class for converting timestamps into human-readable relative time strings.
 */
@Singleton
class TimeStampConverter @Inject constructor() {

    /**
     * Converts a millisecond timestamp into a relative time string (e.g., "2 hours ago").
     *
     * @param stamp The publication timestamp in milliseconds.
     * @return A string representing the time elapsed since the given timestamp.
     */
    fun toRelativeString(stamp: Long): String {
        return DateUtils.getRelativeTimeSpanString(
            stamp,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS
        ).toString()
    }
}