package com.kropi.hydration.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetAdoptionTest {
    @Test
    fun firstRunOfTheVersionTreatsEveryWidgetOnScreenAsKnownAndAdoptsNothing() {
        val r = WidgetAdoption.decide(known = null, appWidgetId = 5, onScreen = setOf(3, 4), hasOwnConfig = false, hasTemplate = true)
        assertEquals(setOf(3, 4, 5), r.known)
        assertFalse(r.adopt)
    }

    @Test
    fun aKnownWidgetKeepsWhatItHas() {
        val r = WidgetAdoption.decide(setOf(5), 5, emptySet(), hasOwnConfig = false, hasTemplate = true)
        assertFalse(r.adopt)
        assertEquals(setOf(5), r.known)
    }

    @Test
    fun aNewWidgetAdoptsTheSavedSetup() {
        val r = WidgetAdoption.decide(setOf(5), 9, emptySet(), hasOwnConfig = false, hasTemplate = true)
        assertTrue(r.adopt)
        assertEquals(setOf(5, 9), r.known)
    }

    @Test
    fun aNewWidgetWithItsOwnConfigIsNotOverwritten() {
        assertFalse(WidgetAdoption.decide(setOf(5), 9, emptySet(), hasOwnConfig = true, hasTemplate = true).adopt)
    }

    @Test
    fun noSavedSetupMeansNothingToAdopt() {
        assertFalse(WidgetAdoption.decide(setOf(5), 9, emptySet(), hasOwnConfig = false, hasTemplate = false).adopt)
    }

    @Test
    fun idsRoundTrip() {
        assertEquals(setOf(1, 7, 12), WidgetAdoption.decode(WidgetAdoption.encode(setOf(12, 1, 7))))
        assertNull(WidgetAdoption.decode(null))
        assertEquals(emptySet<Int>(), WidgetAdoption.decode(""))
    }

    @Test
    fun widgetKindIsRecognisedFromTheProviderClass() {
        assertEquals(WidgetKind.HYDRATION, WidgetKind.ofProvider("com.kropi.hydration.widget.HydrationWidgetReceiver"))
        assertEquals(WidgetKind.GLASS, WidgetKind.ofProvider("com.kropi.hydration.widget.GlassWidgetReceiver"))
        assertEquals(WidgetKind.WEEK, WidgetKind.ofProvider("x.WeekWidgetReceiver"))
        assertNull(WidgetKind.ofProvider("x.Other"))
        assertNull(WidgetKind.ofProvider(null))
        assertEquals(WidgetKind.GLASS, WidgetKind.ofKey("glass"))
    }
}
