package com.kropi.hydration.widget

import org.junit.Assert.assertEquals
import org.junit.Test

class ChartLabelsTest {
    private fun dot(x: Float, ml: Int) = ChartLabels.Label(x, x, 100f - x, ml)

    @Test
    fun sipsCloseTogetherShareOneSumAtTheLastOfThem() {
        val labels = ChartLabels.group(listOf(dot(10f, 200), dot(12f, 250), dot(60f, 300)), tooClose = 12f)
        assertEquals(listOf(450, 300), labels.map { it.ml })
        assertEquals(12f, labels.first().x)
    }

    @Test
    fun aLongRunOfSipsDoesNotCollapseIntoOneNumber() {
        val labels = ChartLabels.group((0..5).map { dot(it * 8f, 100) }, tooClose = 12f)
        assertEquals(listOf(200, 200, 200), labels.map { it.ml })
    }

    @Test
    fun aLabelStepsAsideFromTheNowLine() {
        assertEquals(87f, ChartLabels.avoidLine(100f, 10f, 100f, 3f))
        assertEquals(50f, ChartLabels.avoidLine(50f, 10f, 100f, 3f))
    }
}
