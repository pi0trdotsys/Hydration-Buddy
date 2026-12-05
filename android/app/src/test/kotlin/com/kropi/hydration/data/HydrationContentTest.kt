package com.kropi.hydration.data

import com.kropi.hydration.testutil.polish
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Czyste funkcje wyboru treści: poziom nawodnienia, pora dnia, deterministyczny wybór i docinki. */
class HydrationContentTest {
    @get:Rule val language = polish()

    @Test
    fun levelForUsesInclusiveLowerBounds() {
        assertEquals(Level.LOW, levelFor(-0.5))
        assertEquals(Level.LOW, levelFor(0.0))
        assertEquals(Level.LOW, levelFor(0.2599))
        assertEquals(Level.MID, levelFor(0.26))
        assertEquals(Level.MID, levelFor(0.6099))
        assertEquals(Level.HIGH, levelFor(0.61))
        assertEquals(Level.HIGH, levelFor(0.9999))
        assertEquals(Level.DONE, levelFor(1.0))
        assertEquals(Level.DONE, levelFor(2.5))
    }

    @Test
    fun daypartForSplitsTheDayAt11And18() {
        assertEquals(Daypart.MORNING, daypartFor(0))
        assertEquals(Daypart.MORNING, daypartFor(10))
        assertEquals(Daypart.DAY, daypartFor(11))
        assertEquals(Daypart.DAY, daypartFor(17))
        assertEquals(Daypart.EVENING, daypartFor(18))
        assertEquals(Daypart.EVENING, daypartFor(23))
    }

    @Test
    fun pickIsDeterministicAndWrapsAround() {
        val list = listOf("a", "b", "c")
        assertEquals("a", pick(list, 0))
        assertEquals("c", pick(list, 2))
        assertEquals("a", pick(list, 3))
        assertEquals("b", pick(list, 301))
        assertEquals(pick(list, 7), pick(list, 7))
    }

    @Test
    fun pickHandlesNegativeSeeds() {
        val list = listOf("a", "b", "c")
        assertEquals("c", pick(list, -1))
        assertEquals("b", pick(list, -2))
        assertEquals("a", pick(list, -3))
        assertTrue(pick(list, Int.MIN_VALUE) in list)
    }

    @Test
    fun bottlesAreSortedByVolumeAndLabelled() {
        val mls = BOTTLES.map { it.ml }
        assertTrue(mls.all { it > 0 })
        assertEquals(mls.sorted(), mls)
        assertEquals(mls.size, mls.toSet().size)
        assertTrue(BOTTLES.all { it.label.isNotBlank() })
    }

    @Test
    fun everyLevelAndDaypartHasContent() {
        Level.entries.forEach { level ->
            assertTrue(SELF_CARE.getValue(level).isNotEmpty())
            assertTrue(MASCOT_LINES.getValue(level).isNotEmpty())
            assertTrue(SNARK_JABS.getValue(level).isNotEmpty())
        }
        Daypart.entries.forEach { assertTrue(DAYPART_NOTES.getValue(it).isNotEmpty()) }
    }

    @Test
    fun gapJabIsSilentBelow75Minutes() {
        assertNull(snarkGapJab(-10, 0))
        assertNull(snarkGapJab(0, 0))
        assertNull(snarkGapJab(74, 5))
    }

    @Test
    fun gapJabEscalatesWithTheGap() {
        assertTrue(SNARK_GAP_JABS.size >= 4)
        assertEquals(SNARK_GAP_JABS[2], snarkGapJab(120, 9))
        assertEquals(SNARK_GAP_JABS[2], snarkGapJab(179, 1))
        assertEquals(SNARK_GAP_JABS[1], snarkGapJab(180, 9))
        assertEquals(SNARK_GAP_JABS[1], snarkGapJab(239, 1))
        assertEquals(SNARK_GAP_JABS[0], snarkGapJab(240, 9))
        assertEquals(SNARK_GAP_JABS[0], snarkGapJab(10_000, 1))
    }

    @Test
    fun gapJabInTheMildBandComesFromTheRemainingPool() {
        val pool = SNARK_GAP_JABS.drop(3)
        for (seed in -5..20) {
            assertTrue(snarkGapJab(75, seed) in pool)
            assertTrue(snarkGapJab(119, seed) in pool)
        }
        assertEquals(snarkGapJab(100, 4), snarkGapJab(100, 4))
    }

    @Test
    fun snarkJabFollowsTheChosenIntensity() {
        for (seed in 0..10) {
            assertTrue(snarkJab(Level.LOW, SnarkIntensity.MILD, seed) in SNARK_JABS_MILD)
            assertTrue(snarkJab(Level.DONE, SnarkIntensity.MILD, seed) in SNARK_JABS_MILD)
            assertTrue(snarkJab(Level.LOW, SnarkIntensity.SAVAGE, seed) in SNARK_JABS_SAVAGE)
            Level.entries.forEach { level ->
                assertTrue(snarkJab(level, SnarkIntensity.NORMAL, seed) in SNARK_JABS.getValue(level))
            }
        }
    }

    @Test
    fun snarkJabIsStableForTheSameSeed() {
        SnarkIntensity.entries.forEach { intensity ->
            assertEquals(snarkJab(Level.MID, intensity, 42), snarkJab(Level.MID, intensity, 42))
        }
    }
}
