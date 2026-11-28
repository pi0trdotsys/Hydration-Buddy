package com.kropi.hydration.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MovementTest {
    private fun snap(
        steps: Long? = null, inWorkouts: Long? = 0, kcal: Double? = null, kcalIn: Double? = 0.0,
        baseSteps: Long? = 8_000, baseKcal: Double? = 300.0,
    ) = Movement.Snapshot(steps, inWorkouts, kcal, kcalIn, baseSteps, baseKcal)

    @Test
    fun anOrdinaryDayAddsNothing() {
        assertEquals(0, Movement.bonusMl(snap(steps = 8_500, kcal = 320.0)))
        assertEquals(0, Movement.bonusMl(snap(steps = 3_000, kcal = 100.0)))
    }

    @Test
    fun extraStepsAboveTheUsualDayAddWater() {
        // 14 000 − 8 000 = 6 000 kroków więcej → 6 × 60 = 360 → 350
        assertEquals(350, Movement.bonusMl(snap(steps = 14_000)))
    }

    @Test
    fun smallExtraIsIgnored() {
        assertEquals(0, Movement.bonusMl(snap(steps = 9_500)))
    }

    @Test
    fun caloriesAboveTheUsualDayAddWater() {
        // 700 − 300 = 400 kcal więcej × 0,8 = 320 → 300
        assertEquals(300, Movement.bonusMl(snap(kcal = 700.0)))
    }

    @Test
    fun theLargerOfStepsAndCaloriesWinsNotTheSum() {
        val both = Movement.bonusMl(snap(steps = 14_000, kcal = 700.0))
        assertEquals(350, both)
        assertTrue(both < 350 + 300)
    }

    @Test
    fun workoutStepsAndCaloriesAreNotCountedTwice() {
        // Cały dzień 14 000 kroków, ale 6 000 z nich to bieg (liczy go osobny dodatek za trening).
        assertEquals(0, Movement.bonusMl(snap(steps = 14_000, inWorkouts = 6_000)))
        assertEquals(0, Movement.bonusMl(snap(kcal = 700.0, kcalIn = 400.0)))
    }

    @Test
    fun missingDataMeansNoBonusAndNeverCrashes() {
        assertEquals(0, Movement.bonusMl(snap()))
        assertEquals(0, Movement.bonusMl(snap(steps = 20_000, baseSteps = null)))
        assertEquals(0, Movement.bonusMl(Movement.Snapshot(null, null, null, null, null, null)))
    }

    @Test
    fun bonusIsCappedAndRoundedToFifty() {
        assertEquals(Movement.MAX_ML, Movement.bonusMl(snap(steps = 60_000)))
        for (steps in 10_000L..30_000L step 777) assertEquals(0, Movement.bonusMl(snap(steps = steps)) % 50)
    }

    @Test
    fun goalBreakdownCarriesMovementAfterTheFeasibilityCap() {
        val capped = GoalCalculator.breakdown(GoalInputs(110f, ActivityLevel.HIGH, 1f, 10))
        val with = GoalCalculator.breakdown(GoalInputs(110f, ActivityLevel.HIGH, 1f, 10, movementMl = 400))
        assertEquals(capped.goalMl + 400, with.goalMl)
        assertEquals(400, with.movementMl)
    }
}
