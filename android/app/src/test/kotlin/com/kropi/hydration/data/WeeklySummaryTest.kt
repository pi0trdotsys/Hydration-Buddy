package com.kropi.hydration.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class WeeklySummaryTest {
    private val today = 1000L

    private fun intake(day: Long, hour: Int, ml: Int = 250, drink: Drink = Drink.WATER) =
        Intake(day * 100 + hour * 3 + (ml % 3), day, hour, 0, ml, drink, null, if (drink == Drink.ALCOHOL) 0 else ml)

    private fun record(day: Long, ml: Int, goal: Int = 2000) = DayRecord(day, ml, goal)

    /** Siedem zakończonych dni, każdego dnia pije się o podanych godzinach. */
    private fun week(hours: List<Int>, ml: Int = 250, drink: Drink = Drink.WATER): Pair<List<DayRecord>, List<Intake>> {
        val intakes = (1..7).flatMap { back -> hours.map { intake(today - back, it, ml, drink) } }
        val records = (1..14).map { back -> record(today - back, hours.size * ml) }
        return records to intakes
    }

    private fun summary(records: List<DayRecord>, intakes: List<Intake>) =
        WeeklySummaryCalculator.compute(records, intakes, today, 8, 22)

    @Test
    fun tooLittleDataMeansGetStarted() {
        val s = summary(listOf(record(today - 1, 1500)), listOf(intake(today - 1, 9)))
        assertEquals(1, s.trackedDays)
        assertEquals(WeeklyTip.GetStarted, s.tip)
    }

    @Test
    fun countsDaysOnGoalAndAverages() {
        val records = (1..7).map { record(today - it, if (it % 2 == 0) 2200 else 1000) }
        val s = summary(records, emptyList())
        assertEquals(7, s.trackedDays)
        assertEquals(3, s.daysOnGoal)
        assertEquals(2200, s.bestDay!!.ml)
        assertEquals((2200 * 3 + 1000 * 4) / 7, s.avgMl)
    }

    @Test
    fun emptyDaysAreNotCountedAsZero() {
        val s = summary(listOf(record(today - 1, 2000), record(today - 2, 0), record(today - 3, 2000), record(today - 4, 2000)), emptyList())
        assertEquals(3, s.trackedDays)
        assertEquals(2000, s.avgMl)
    }

    /** Niedziela, 17:00: dzień jeszcze trwa, więc nie obniża średniej, regularności ani liczby dni z celem. */
    @Test
    fun theUnfinishedSundayDoesNotCount() {
        val (records, intakes) = week(listOf(8, 10, 12, 14, 16, 18, 20), ml = 300)
        val before = summary(records, intakes)
        val after = summary(records + record(today, 300), intakes + intake(today, 9, 300))
        assertEquals(7, after.trackedDays)
        assertEquals(7, after.daysOnGoal)
        assertEquals(2100, after.avgMl)
        assertEquals(100, after.regularityPct)
        assertEquals(before, after)
    }

    @Test
    fun comparesWithThePreviousWeek() {
        val records = (1..14).map { record(today - it, if (it <= 7) 2000 else 1000) }
        val s = summary(records, emptyList())
        assertEquals(1000, s.prevAvgMl)
        assertEquals(100, s.deltaPct)
        assertNull(summary(records.filter { it.epochDay >= today - 7 }, emptyList()).prevAvgMl)
    }

    @Test
    fun alcoholOnSeveralDaysIsTheFirstTip() {
        val (records, intakes) = week(listOf(9, 11, 13, 15, 17, 19, 21))
        val withAlcohol = intakes + (1..4).map { intake(today - it, 20, 330, Drink.ALCOHOL) }
        assertEquals(WeeklyTip.AlcoholDays(4), summary(records, withAlcohol).tip)
    }

    @Test
    fun caffeineOverTheLimitOnTwoDays() {
        val (records, intakes) = week(listOf(9, 11, 13, 15, 17, 19, 21))
        val coffee = (1..2).flatMap { d -> (0..4).map { intake(today - d, 8 + it, 200, Drink.COFFEE) } }
        assertEquals(WeeklyTip.CaffeineDays(2), summary(records, intakes + coffee).tip)
    }

    @Test
    fun longGapsAreNamed() {
        // Pije tylko rano i późnym wieczorem: najdłuższa przerwa ~11 h.
        val (records, intakes) = week(listOf(8, 9, 21))
        val tip = summary(records, intakes).tip
        assertTrue(tip is WeeklyTip.LongGaps)
        assertTrue((tip as WeeklyTip.LongGaps).avgLongestGapMinutes >= 180)
    }

    @Test
    fun aLateFirstSipIsNamed() {
        val (records, intakes) = week(listOf(12, 14, 16, 17, 18, 19, 20, 21))
        assertTrue(summary(records, intakes).tip is WeeklyTip.LateStart)
    }

    @Test
    fun theWeakestBlockIsFoundWhenItIsClearlyWorse() {
        // Okna 8–10, 10–12, …; wszystkie pite, ale 14–16 prawie wcale (jeden mały łyk).
        val intakes = (1..7).flatMap { back ->
            listOf(8, 9, 10, 11, 12, 13, 16, 17, 18, 19, 20, 21).map { intake(today - back, it, 250) } + intake(today - back, 14, 20)
        }
        val records = (1..14).map { record(today - it, 2000) }
        val tip = summary(records, intakes).tip
        assertEquals(WeeklyTip.WeakBlock(14, 16), tip)
    }

    @Test
    fun aGoodWeekGetsKeepGoing() {
        val (records, intakes) = week(listOf(8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21), ml = 250)
        val s = summary(records, intakes)
        assertEquals(7, s.daysOnGoal)
        assertEquals(WeeklyTip.KeepGoing, s.tip)
    }

    @Test
    fun regularityIsAveragedOverTrackedDays() {
        val (records, intakes) = week(listOf(8, 10, 12, 14, 16, 18, 20))
        assertEquals(100, summary(records, intakes).regularityPct)
    }

    @Test
    fun summaryTimeIsSundayEveningInsideTheWindow() {
        val sunday = LocalDate.of(2026, 11, 22)
        assertEquals(java.time.DayOfWeek.SUNDAY, sunday.dayOfWeek)
        assertTrue(WeeklySummaryCalculator.isSummaryTime(sunday, 17, 22))
        assertTrue(WeeklySummaryCalculator.isSummaryTime(sunday, 21, 22))
        assertFalse(WeeklySummaryCalculator.isSummaryTime(sunday, 16, 22))
        assertFalse(WeeklySummaryCalculator.isSummaryTime(sunday, 22, 22))
        assertFalse(WeeklySummaryCalculator.isSummaryTime(sunday.minusDays(1), 18, 22))
    }

    @Test
    fun weekKeyIsTheSundayThatEndsTheWeek() {
        val monday = LocalDate.of(2026, 11, 16)
        val sunday = LocalDate.of(2026, 11, 22)
        assertEquals(sunday.toEpochDay(), WeeklySummaryCalculator.weekKey(monday))
        assertEquals(sunday.toEpochDay(), WeeklySummaryCalculator.weekKey(sunday))
        assertEquals(sunday.plusDays(7).toEpochDay(), WeeklySummaryCalculator.weekKey(sunday.plusDays(1)))
    }
}
