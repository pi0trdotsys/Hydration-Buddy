package com.kropi.hydration.data

import java.time.DayOfWeek
import java.time.LocalDate

/** Jedna konkretna wskazówka na przyszły tydzień — wybrana z tego, co naprawdę wyszło z danych. */
sealed interface WeeklyTip {
    /** Za mało dni z zapisami, żeby coś powiedzieć. */
    data object GetStarted : WeeklyTip
    /** Najsłabsze dwugodzinne okno: [startHour]–[endHour]. */
    data class WeakBlock(val startHour: Int, val endHour: Int) : WeeklyTip
    data class LongGaps(val avgLongestGapMinutes: Int) : WeeklyTip
    data class LateStart(val avgFirstSipMinute: Int) : WeeklyTip
    data class AlcoholDays(val days: Int) : WeeklyTip
    data class CaffeineDays(val days: Int) : WeeklyTip
    data object KeepGoing : WeeklyTip
    data object MoreRegular : WeeklyTip
}

data class WeeklySummary(
    /** Dni z zapisami w ostatnim tygodniu (ile faktycznie liczymy). */
    val trackedDays: Int,
    val daysOnGoal: Int,
    val avgMl: Int,
    /** Średnia z poprzedniego tygodnia albo null, gdy nie było danych. */
    val prevAvgMl: Int?,
    val bestDay: DayRecord?,
    /** Średni odsetek okien z piciem w dniach z zapisami (null = za mało danych). */
    val regularityPct: Int?,
    val tip: WeeklyTip,
) {
    val deltaPct: Int? get() = prevAvgMl?.takeIf { it > 0 }?.let { Math.round((avgMl - it) * 100f / it) }
}

/**
 * Podsumowanie ostatnich 7 zakończonych dni. Dzisiaj się nie liczy, bo dzień jeszcze trwa i zaniżałby średnią,
 * regularność i liczbę dni z celem. Bierzemy tylko dni, w których coś wypito — puste dni to „nie używałem
 * aplikacji", nie „piłem zero", jak w trendach. Wskazówka jest jedna i konkretna: wybieramy pierwszą
 * z listy powodów, który faktycznie wystąpił, od najpoważniejszego.
 */
object WeeklySummaryCalculator {
    const val MIN_TRACKED_DAYS = 3
    private const val WEAK_BLOCK_SHARE = 0.6f
    private const val MIN_DAYS_FOR_PATTERN = 4

    fun compute(
        records: List<DayRecord>,
        intakes: List<Intake>,
        todayEpoch: Long,
        startHour: Int,
        endHour: Int,
    ): WeeklySummary {
        val byDay = records.associateBy { it.epochDay }
        val week = (1..7).mapNotNull { back -> byDay[todayEpoch - back]?.takeIf { it.ml > 0 } }
        val prev = (8..14).mapNotNull { back -> byDay[todayEpoch - back]?.takeIf { it.ml > 0 } }
        val avg = if (week.isEmpty()) 0 else week.sumOf { it.ml } / week.size
        val prevAvg = if (prev.isEmpty()) null else prev.sumOf { it.ml } / prev.size
        val onGoal = week.count { it.reached }
        val best = week.maxByOrNull { it.ml }

        val dayIntakes = intakes.filter { it.epochDay in (todayEpoch - 7)..(todayEpoch - 1) }.groupBy { it.epochDay }
        val tracked = dayIntakes.filterKeys { day -> week.any { it.epochDay == day } }
        val regularity = tracked.values.mapNotNull { Regularity.dayPercent(it, startHour, endHour) }
            .takeIf { it.size >= MIN_TRACKED_DAYS }?.let { Math.round(it.average().toFloat()) }

        val tip = chooseTip(week.size, onGoal, tracked.values.toList(), startHour, endHour)
        return WeeklySummary(week.size, onGoal, avg, prevAvg, best, regularity, tip)
    }

    private fun chooseTip(trackedDays: Int, onGoal: Int, days: List<List<Intake>>, startHour: Int, endHour: Int): WeeklyTip {
        if (trackedDays < MIN_TRACKED_DAYS || days.size < MIN_TRACKED_DAYS) return WeeklyTip.GetStarted

        // 1. Alkohol w kilku dniach i kofeina ponad limit to rzeczy, które realnie psują nawodnienie.
        val alcoholDays = days.count { d -> d.any { it.drink == Drink.ALCOHOL } }
        if (alcoholDays >= 3) return WeeklyTip.AlcoholDays(alcoholDays)
        val caffeineDays = days.count { d -> d.sumOf { Caffeine.mg(it.drink, it.ml) } > Caffeine.DAILY_LIMIT_MG }
        if (caffeineDays >= 2) return WeeklyTip.CaffeineDays(caffeineDays)

        if (days.size >= MIN_DAYS_FOR_PATTERN) {
            // 2. Późny start (to też długa przerwa, ale konkretniejsza — mówi, od czego zacząć).
            val firsts = days.mapNotNull { d -> d.minOfOrNull { it.minuteOfDay } }
            if (firsts.size >= MIN_DAYS_FOR_PATTERN) {
                val avgFirst = firsts.average().toInt()
                if (avgFirst - startHour * 60 >= 180) return WeeklyTip.LateStart(avgFirst)
            }

            // 3. Długie przerwy: średnio najdłuższa przerwa dnia ponad granicę.
            val gaps = days.map { Regularity.longestGapMinutes(it, startHour, endHour, nowMinute = 24 * 60) }
            val avgGap = gaps.average().toInt()
            if (avgGap >= Regularity.LONG_GAP_MINUTES) return WeeklyTip.LongGaps(avgGap)

            // 4. Najsłabsze okno: wyraźnie mniej niż w pozostałych (liczone na dniach z zapisami).
            weakBlock(days, startHour, endHour)?.let { return it }
        }

        return if (onGoal >= 5) WeeklyTip.KeepGoing else WeeklyTip.MoreRegular
    }

    private fun weakBlock(days: List<List<Intake>>, startHour: Int, endHour: Int): WeeklyTip.WeakBlock? {
        val perDay = days.map { Regularity.blocks(it, startHour, endHour, nowMinute = 24 * 60) }
        if (perDay.isEmpty()) return null
        val blockCount = perDay.first().size
        if (blockCount < 3) return null
        val avgPerBlock = (0 until blockCount).map { i -> perDay.map { it[i].countedMl }.average() }
        val weakest = avgPerBlock.indices.minByOrNull { avgPerBlock[it] } ?: return null
        val others = avgPerBlock.filterIndexed { i, _ -> i != weakest }.average()
        if (others <= 0 || avgPerBlock[weakest] >= others * WEAK_BLOCK_SHARE) return null
        val b = perDay.first()[weakest]
        return WeeklyTip.WeakBlock(b.startMinute / 60, (b.endMinute + 59) / 60)
    }

    /** Niedziela po 17:00 — wtedy wysyłamy podsumowanie (raz na tydzień, patrz [weekKey]). */
    fun isSummaryTime(date: LocalDate, hour: Int, activeEndHour: Int): Boolean =
        date.dayOfWeek == DayOfWeek.SUNDAY && hour >= 17 && hour < maxOf(activeEndHour, 18)

    /** Identyfikator tygodnia: epochDay niedzieli, którą ten tydzień się kończy. */
    fun weekKey(date: LocalDate): Long {
        val daysToSunday = (DayOfWeek.SUNDAY.value - date.dayOfWeek.value + 7) % 7
        return date.plusDays(daysToSunday.toLong()).toEpochDay()
    }
}
