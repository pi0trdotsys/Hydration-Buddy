package com.kropi.hydration.ui

import android.content.Context
import com.kropi.hydration.R
import com.kropi.hydration.data.DayRecord
import com.kropi.hydration.data.Lang
import com.kropi.hydration.data.WeeklySummary
import com.kropi.hydration.data.WeeklyTip
import com.kropi.hydration.data.formatMl
import java.time.format.TextStyle

/** Teksty podsumowania tygodnia — te same w karcie w Historii i w niedzielnym powiadomieniu. */
object WeeklyText {
    fun headline(c: Context, s: WeeklySummary): String =
        c.getString(R.string.weekly_headline, s.daysOnGoal, s.trackedDays.coerceAtLeast(1))

    fun average(c: Context, s: WeeklySummary): String {
        val delta = s.deltaPct
        return when {
            delta == null || delta == 0 -> c.getString(R.string.weekly_avg, formatMl(s.avgMl))
            delta > 0 -> c.getString(R.string.weekly_avg_up, formatMl(s.avgMl), delta)
            else -> c.getString(R.string.weekly_avg_down, formatMl(s.avgMl), -delta)
        }
    }

    fun best(c: Context, day: DayRecord): String {
        val name = day.date.dayOfWeek.getDisplayName(TextStyle.FULL, Lang.locale)
        return c.getString(R.string.weekly_best, name, formatMl(day.ml))
    }

    fun regularity(c: Context, s: WeeklySummary): String? = s.regularityPct?.let { c.getString(R.string.weekly_regularity, it) }

    fun tip(c: Context, tip: WeeklyTip): String = when (tip) {
        WeeklyTip.GetStarted -> c.getString(R.string.weekly_tip_get_started)
        is WeeklyTip.WeakBlock -> c.getString(R.string.weekly_tip_weak_block, tip.startHour, tip.endHour)
        is WeeklyTip.LongGaps -> c.getString(R.string.weekly_tip_long_gaps, c.durationText(tip.avgLongestGapMinutes))
        is WeeklyTip.LateStart -> c.getString(R.string.weekly_tip_late_start, "%d:%02d".format(tip.avgFirstSipMinute / 60, tip.avgFirstSipMinute % 60))
        is WeeklyTip.AlcoholDays -> c.getString(R.string.weekly_tip_alcohol, tip.days)
        is WeeklyTip.CaffeineDays -> c.getString(R.string.weekly_tip_caffeine, tip.days)
        WeeklyTip.KeepGoing -> c.getString(R.string.weekly_tip_keep_going)
        WeeklyTip.MoreRegular -> c.getString(R.string.weekly_tip_more_regular)
    }

    /** Wersja do powiadomienia: nagłówek w tytule, reszta w treści. */
    fun body(c: Context, s: WeeklySummary): String = buildList {
        add(average(c, s))
        regularity(c, s)?.let { add(it) }
        s.bestDay?.let { add(best(c, it)) }
        add(tip(c, s.tip))
    }.joinToString("\n")
}
