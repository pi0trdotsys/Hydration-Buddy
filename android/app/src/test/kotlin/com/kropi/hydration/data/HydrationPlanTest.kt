package com.kropi.hydration.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class HydrationPlanTest {
    private fun state(goal: Int, drunk: Int, settings: HydrationSettings = HydrationSettings(adaptivePlan = false)): HydrationState {
        val intakes = if (drunk > 0) listOf(Intake(1, 0, 8, 0, drunk, Drink.WATER, null, drunk)) else emptyList()
        return HydrationState(goal, intakes, emptyList(), List(24) { 0 }, 0, settings)
    }

    @Test
    fun goalReachedMeansDoneAndNoSips() {
        val plan = state(2000, 2000).plan(LocalTime.of(12, 0))
        assertEquals(PlanStatus.DONE, plan.status)
        assertTrue(plan.sips.isEmpty())
    }

    @Test
    fun planCoversRemainingMlWithinWindow() {
        val plan = state(2500, 1000).plan(LocalTime.of(12, 0))
        assertEquals(PlanStatus.ON_TRACK, plan.status)
        assertEquals(1500, plan.remainingMl)
        assertTrue(plan.sips.sumOf { it.ml } >= 1500)
        assertTrue(plan.sips.all { it.time >= LocalTime.of(12, 10) && it.time < LocalTime.of(22, 0) })
    }

    @Test
    fun sipsAreSortedAndSpacedAtLeastTwentyMinutes() {
        val plan = state(3000, 0).plan(LocalTime.of(9, 0))
        val minutes = plan.sips.map { it.time.hour * 60 + it.time.minute }
        assertEquals(minutes.sorted(), minutes)
        minutes.zipWithNext().forEach { (a, b) -> assertTrue(b - a >= 20) }
    }

    @Test
    fun lateEveningWithBigGapIsTightWithBiggerPortions() {
        val plan = state(2500, 0).plan(LocalTime.of(20, 0))
        assertEquals(PlanStatus.TIGHT, plan.status)
        assertTrue(plan.portionMl > 250)
    }

    @Test
    fun afterWindowIsAfterHours() {
        val plan = state(2500, 500).plan(LocalTime.of(22, 30))
        assertEquals(PlanStatus.AFTER_HOURS, plan.status)
    }

    @Test
    fun beforeWindowStartsAtWindowOpening() {
        val plan = state(2500, 0).plan(LocalTime.of(6, 30))
        assertEquals(LocalTime.of(8, 0), plan.next!!.time)
    }

    @Test
    fun coffeeCountsOnlyItsShareTowardRemaining() {
        val intakes = listOf(Intake(1, 0, 8, 0, 500, Drink.COFFEE, null, Drink.COFFEE.counted(500)))
        val s = HydrationState(2000, intakes, emptyList(), List(24) { 0 }, 0, HydrationSettings())
        assertEquals(400, s.total)
        assertEquals(1600, s.remaining)
    }

    @Test
    fun portionsNeverExceedHalfALitre() {
        // 3,5 h przed końcem okna brakuje 2 l: potrzebne byłyby porcje po ponad 500 ml.
        val plan = state(2500, 500).plan(LocalTime.of(18, 30))
        assertTrue(plan.portionMl <= MAX_PORTION_ML)
        assertTrue(plan.sips.all { it.ml <= MAX_PORTION_ML })
    }

    @Test
    fun whenItDoesNotFitTheShortfallIsReportedNotHiddenInHugePortions() {
        val plan = state(3000, 0).plan(LocalTime.of(20, 30))
        assertEquals(PlanStatus.TIGHT, plan.status)
        assertTrue(plan.shortfallMl > 0)
        // to, co plan zaproponuje, plus zostawione na jutro, pokrywa brakującą ilość
        assertTrue(plan.sips.sumOf { it.ml } + plan.shortfallMl >= plan.remainingMl)
        assertTrue(plan.detailText().contains("jutro") || plan.detailText().contains("tomorrow"))
    }

    @Test
    fun planWithoutShortfallStillClosesTheGoal() {
        val plan = state(2500, 1000).plan(LocalTime.of(12, 0))
        assertEquals(0, plan.shortfallMl)
        assertTrue(plan.sips.sumOf { it.ml } >= plan.remainingMl)
    }

    @Test
    fun theGapIsWhatIsMissingToThePlanNotThePlannedTotal() {
        // Połowa okna 8–22 to 15:00, więc plan na tę porę to połowa celu.
        assertEquals(840, state(2500, 410).planGapAt(LocalTime.of(15, 0)))
        assertEquals(0, state(2500, 1500).planGapAt(LocalTime.of(15, 0)))
    }

    @Test
    fun aSmallGapKeepsTheMascotCalmAndABigOneDoesNot() {
        val morning = state(2500, 0)
        assertEquals(Level.LOW, morning.level)
        assertEquals(Level.MID, morning.mascotLevelAt(LocalTime.of(9, 0)))
        assertEquals(Level.LOW, morning.mascotLevelAt(LocalTime.of(15, 0)))
        assertTrue(morning.isFarBehindAt(LocalTime.of(15, 0)))
        assertEquals(Level.DONE, state(2500, 2500).mascotLevelAt(LocalTime.of(21, 0)))
    }

    @Test
    fun afterALotAtOnceTheNextPortionIsNotRushed() {
        assertTrue(state(2500, 1000).isPortionDueAt(LocalTime.of(15, 30)))
        val late = state(2500, 1200).copy(intakes = listOf(Intake(1, 0, 20, 0, 1200, Drink.WATER, null, 1200)))
        assertTrue(late.planGapAt(LocalTime.of(20, 30)) > 125)
        assertEquals(false, late.isPortionDueAt(LocalTime.of(20, 30)))
    }
}
