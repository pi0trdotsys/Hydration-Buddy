package com.kropi.hydration.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PourAnimationTest {
    private val today = LocalDate.now().toEpochDay()

    private fun intake(id: Long, ml: Int, counted: Int = ml, day: Long = today, minute: Int = 600) =
        Intake(id, day, minute / 60, minute % 60, ml, Drink.WATER, null, counted)

    private fun state(vararg intakes: Intake) =
        HydrationState(2000, intakes.toList(), emptyList(), List(24) { 0 }, 0, HydrationSettings(), allIntakes = intakes.toList())

    @Test
    fun onlyTheNewestSipIsScaled() {
        val s = state(intake(1, 250), intake(2, 500))
        val half = PourAnimation.applyTo(s, 0.5f, afterId = 1)
        assertEquals(listOf(250, 250), half.intakes.map { it.ml })
        assertEquals(500, half.total) // 250 + połowa z 500
    }

    @Test
    fun totalAndProgressFollowTheFraction() {
        val s = state(intake(1, 1000), intake(2, 1000))
        assertEquals(1000, PourAnimation.applyTo(s, 0f, afterId = 1).total)
        assertEquals(1500, PourAnimation.applyTo(s, 0.5f, afterId = 1).total)
        assertEquals(0.75, PourAnimation.applyTo(s, 0.5f, afterId = 1).progress, 0.0001)
        assertEquals(2000, PourAnimation.applyTo(s, 1f).total)
    }

    @Test
    fun countedMlIsScaledToo() {
        val coffee = intake(2, 200, counted = 160)
        val half = PourAnimation.applyTo(state(coffee), 0.5f, afterId = 1)
        assertEquals(100, half.intakes.single().ml)
        assertEquals(80, half.intakes.single().counted)
    }

    @Test
    fun fullFractionAndEmptyDayLeaveTheStateAlone() {
        val s = state(intake(1, 250))
        assertSame(s, PourAnimation.applyTo(s, 1f, afterId = 0))
        assertSame(s, PourAnimation.applyTo(s, 3f, afterId = 0))
        val empty = state()
        assertSame(empty, PourAnimation.applyTo(empty, 0.3f, afterId = 0))
    }

    @Test
    fun beforeTheNewSipIsStoredNothingIsScaled() {
        // Stary łyk (id 1) nie może być przycięty tylko dlatego, że nowy jeszcze się nie zapisał.
        val s = state(intake(1, 250))
        assertSame(s, PourAnimation.applyTo(s, 0f, afterId = 1))
        assertEquals(250, PourAnimation.applyTo(s, 0f, afterId = 1).total)
    }

    @Test
    fun entriesFromOtherDaysAreNotTouched() {
        val past = intake(1, 250, day = today - 1)
        val s = state(past)
        assertSame(s, PourAnimation.applyTo(s, 0.2f, afterId = 0))
    }

    @Test
    fun easingStartsFastAndEndsAtOne() {
        assertEquals(0f, PourAnimation.easeOut(0f), 0.0001f)
        assertEquals(1f, PourAnimation.easeOut(1f), 0.0001f)
        assertTrue(PourAnimation.easeOut(0.3f) > 0.3f)
        var last = -1f
        for (i in 0..20) { val v = PourAnimation.easeOut(i / 20f); assertTrue(v >= last); last = v }
    }
}
