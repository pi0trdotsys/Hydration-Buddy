package com.kropi.hydration.ui

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kropi.hydration.data.DayRecord
import com.kropi.hydration.data.WeeklySummary
import com.kropi.hydration.data.WeeklyTip
import com.kropi.hydration.data.formatMl
import com.kropi.hydration.testutil.english
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.LocalDate

/** Teksty podsumowania tygodnia (karta w Historii i niedzielne powiadomienie), tu po angielsku. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "en")
class WeeklyTextTest {
    @get:Rule val language = english()

    private val c: Context get() = ApplicationProvider.getApplicationContext()

    private val saturday = LocalDate.of(2026, 12, 5)

    private fun summary(
        trackedDays: Int = 7,
        daysOnGoal: Int = 4,
        avgMl: Int = 2000,
        prevAvgMl: Int? = null,
        bestDay: DayRecord? = null,
        regularityPct: Int? = null,
        tip: WeeklyTip = WeeklyTip.KeepGoing,
    ) = WeeklySummary(trackedDays, daysOnGoal, avgMl, prevAvgMl, bestDay, regularityPct, tip)

    @Test
    fun headlineCountsDaysOnGoal() {
        assertEquals("Your week: 4 of 7 days on goal", WeeklyText.headline(c, summary()))
    }

    @Test
    fun headlineNeverDividesByZeroTrackedDays() {
        assertEquals("Your week: 0 of 1 days on goal", WeeklyText.headline(c, summary(trackedDays = 0, daysOnGoal = 0)))
    }

    @Test
    fun averageWithoutComparisonIsPlain() {
        val plain = "${formatMl(2000)} a day on average"
        assertEquals(plain, WeeklyText.average(c, summary(prevAvgMl = null)))
        assertEquals(plain, WeeklyText.average(c, summary(prevAvgMl = 0)))
        assertEquals(plain, WeeklyText.average(c, summary(prevAvgMl = 2000)))
    }

    @Test
    fun averageMentionsGrowthAgainstThePreviousWeek() {
        val text = WeeklyText.average(c, summary(avgMl = 2000, prevAvgMl = 1600))
        assertTrue(text, text.startsWith("${formatMl(2000)} a day on average"))
        assertTrue(text, text.endsWith("25% more than the week before"))
    }

    @Test
    fun averageMentionsDropAgainstThePreviousWeekAsPositivePercent() {
        val text = WeeklyText.average(c, summary(avgMl = 2000, prevAvgMl = 2500))
        assertTrue(text, text.startsWith("${formatMl(2000)} a day on average"))
        assertTrue(text, text.endsWith("20% less than the week before"))
    }

    @Test
    fun bestDayNamesTheWeekdayAndAmount() {
        val day = DayRecord(saturday.toEpochDay(), 2600, 2000)
        assertEquals("Best day: Saturday, ${formatMl(2600)}", WeeklyText.best(c, day))
    }

    @Test
    fun regularityIsNullWithoutData() {
        assertNull(WeeklyText.regularity(c, summary(regularityPct = null)))
        assertEquals(
            "You drank steadily in 80% of two-hour windows",
            WeeklyText.regularity(c, summary(regularityPct = 80)),
        )
    }

    @Test
    fun tipsFillInTheirNumbers() {
        assertTrue(WeeklyText.tip(c, WeeklyTip.WeakBlock(14, 16)).contains("14:00 and 16:00"))
        assertTrue(WeeklyText.tip(c, WeeklyTip.LongGaps(160)).contains("2 h 40 min"))
        assertTrue(WeeklyText.tip(c, WeeklyTip.LateStart(545)).contains("9:05"))
        assertTrue(WeeklyText.tip(c, WeeklyTip.AlcoholDays(3)).contains("3 days"))
        assertTrue(WeeklyText.tip(c, WeeklyTip.CaffeineDays(2)).contains("2 days"))
    }

    @Test
    fun everyTipIsNonBlankAndDistinct() {
        val tips = listOf(
            WeeklyTip.GetStarted, WeeklyTip.WeakBlock(8, 10), WeeklyTip.LongGaps(180), WeeklyTip.LateStart(600),
            WeeklyTip.AlcoholDays(1), WeeklyTip.CaffeineDays(1), WeeklyTip.KeepGoing, WeeklyTip.MoreRegular,
        )
        val texts = tips.map { WeeklyText.tip(c, it) }
        assertTrue(texts.all { it.isNotBlank() })
        assertEquals(texts.size, texts.toSet().size)
    }

    @Test
    fun bodyListsAverageRegularityBestDayAndTipInOrder() {
        val best = DayRecord(saturday.toEpochDay(), 2600, 2000)
        val s = summary(bestDay = best, regularityPct = 75, tip = WeeklyTip.MoreRegular)
        val lines = WeeklyText.body(c, s).lines()
        assertEquals(4, lines.size)
        assertEquals(WeeklyText.average(c, s), lines[0])
        assertEquals(WeeklyText.regularity(c, s), lines[1])
        assertEquals(WeeklyText.best(c, best), lines[2])
        assertEquals(WeeklyText.tip(c, WeeklyTip.MoreRegular), lines[3])
    }

    @Test
    fun bodySkipsMissingRegularityAndBestDay() {
        val lines = WeeklyText.body(c, summary(tip = WeeklyTip.KeepGoing)).lines()
        assertEquals(2, lines.size)
        assertEquals(WeeklyText.tip(c, WeeklyTip.KeepGoing), lines[1])
    }
}
