package com.kropi.hydration.ui

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

private fun context(): Context = ApplicationProvider.getApplicationContext()

/** Polska odmiana liczebników z zasobów plurals. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "pl")
class PolishPluralsTest {
    @Test
    fun daysUsePolishForms() {
        val c = context()
        assertEquals("1 dzień", c.daysText(1))
        assertEquals("2 dni", c.daysText(2))
        assertEquals("4 dni", c.daysText(4))
        assertEquals("5 dni", c.daysText(5))
        assertEquals("12 dni", c.daysText(12))
        assertEquals("22 dni", c.daysText(22))
        assertEquals("0 dni", c.daysText(0))
    }

    @Test
    fun entriesUsePolishForms() {
        val c = context()
        assertEquals("1 wpis", c.entriesText(1))
        assertEquals("2 wpisy", c.entriesText(2))
        assertEquals("5 wpisów", c.entriesText(5))
        assertEquals("12 wpisów", c.entriesText(12))
        assertEquals("22 wpisy", c.entriesText(22))
    }

    @Test
    fun timesUsePolishForms() {
        val c = context()
        assertEquals("1 raz", c.timesText(1))
        assertEquals("3 razy", c.timesText(3))
        assertEquals("7 razy", c.timesText(7))
    }

    @Test
    fun durationShowsMinutesBelowAnHourAndHoursWithMinutesAbove() {
        val c = context()
        assertEquals("0 min", c.durationText(0))
        assertEquals("35 min", c.durationText(35))
        assertEquals("59 min", c.durationText(59))
        assertEquals("1 h 0 min", c.durationText(60))
        assertEquals("2 h 40 min", c.durationText(160))
    }
}

/** Angielska odmiana: tylko liczba pojedyncza i mnoga. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "en")
class EnglishPluralsTest {
    @Test
    fun daysUseSingularAndPlural() {
        val c = context()
        assertEquals("1 day", c.daysText(1))
        assertEquals("2 days", c.daysText(2))
        assertEquals("0 days", c.daysText(0))
    }

    @Test
    fun entriesAndTimesUseSingularAndPlural() {
        val c = context()
        assertEquals("1 entry", c.entriesText(1))
        assertEquals("5 entries", c.entriesText(5))
        assertEquals("1 time", c.timesText(1))
        assertEquals("3 times", c.timesText(3))
    }

    @Test
    fun durationIsLanguageNeutral() {
        val c = context()
        assertEquals("35 min", c.durationText(35))
        assertEquals("2 h 40 min", c.durationText(160))
    }
}
