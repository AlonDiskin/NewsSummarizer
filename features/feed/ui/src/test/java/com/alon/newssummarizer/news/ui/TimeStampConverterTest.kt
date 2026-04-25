package com.alon.newssummarizer.news.ui

import android.text.format.DateUtils
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.alon.newssummarizer.news.ui.viewmodel.TimeStampConverter
import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.slot
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.LooperMode

@RunWith(AndroidJUnit4::class)
@LooperMode(LooperMode.Mode.PAUSED)
class TimeStampConverterTest {

    private lateinit var converter: TimeStampConverter

    @Before
    fun setUp() {
        converter = TimeStampConverter()
    }

    @Test
    fun `should convert stamp`() {
        // Given
        val stamp = 1234L
        val relativeTime = "converted"
        val stampSlot = slot<Long>()
        val resolutionSlot = slot<Long>()

        mockkStatic(DateUtils::class)

        every {
            DateUtils.getRelativeTimeSpanString(
                capture(stampSlot),
                any<Long>(), capture(resolutionSlot)
            )
        } returns relativeTime

        // When
        val actual = converter.toRelativeString(stamp)

        // Then
        assertThat(stampSlot.captured).isEqualTo(stamp)
        assertThat(resolutionSlot.captured).isEqualTo(DateUtils.MINUTE_IN_MILLIS)
        assertThat(actual).isEqualTo(relativeTime)
    }
}