package com.kropi.hydration.data

import org.junit.Assert.assertEquals
import org.junit.Test

/** Ekran główny aplikacji ma pokazywać te same przyciski, co główny widget. */
class HomeButtonsTest {
    private val bottles = listOf(100, 250, 500, 750)
    private val saved = "KROPI|COFFEE:200,TEA:250,-:250,-:500"
    private val older = "MATERIAL_YOU|-:111,-:222,-:333,-:444"

    @Test
    fun savedSetupWinsAndKeepsOrderAndDrinks() {
        assertEquals(
            listOf(ButtonSpec(Drink.COFFEE, 200), ButtonSpec(Drink.TEA, 250), ButtonSpec(null, 250), ButtonSpec(null, 500)),
            HomeButtons.resolve(saved, mapOf(5 to older), bottles),
        )
    }

    @Test
    fun withoutASavedSetupTheNewestWidgetOnTheScreenIsUsed() {
        assertEquals(ButtonSpec(Drink.COFFEE, 200), HomeButtons.resolve(null, mapOf(5 to older, 9 to saved), bottles).first())
    }

    @Test
    fun withoutAnyWidgetTheDefaultBottlesAreShown() {
        assertEquals(bottles.map { ButtonSpec(null, it) }, HomeButtons.resolve(null, emptyMap(), bottles))
    }

    @Test
    fun onlyWidgetsThatMatchedTheAppFollowItsChange() {
        val shown = HomeButtons.resolve(saved, emptyMap(), bottles)
        val sameButOtherStyle = saved.replace("KROPI", "MATERIAL_YOU")
        assertEquals(setOf(1, 2), HomeButtons.inSync(mapOf(1 to saved, 2 to sameButOtherStyle, 3 to older, 4 to null), shown, bottles))
        // Widget bez własnej konfiguracji pokazuje domyślne butelki, więc idzie za aplikacją, gdy ona też je pokazuje.
        assertEquals(setOf(4), HomeButtons.inSync(mapOf(3 to older, 4 to null), bottles.map { ButtonSpec(null, it) }, bottles))
    }

    @Test
    fun aDamagedSetupFallsBackToTheDefaultBottles() {
        assertEquals(bottles, HomeButtons.resolve("KROPI|???", emptyMap(), bottles).map { it.ml })
    }
}
