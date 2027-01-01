package com.kropi.hydration.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kropi.hydration.data.ButtonSpec
import com.kropi.hydration.data.Drink
import com.kropi.hydration.data.HydrationSettings
import com.kropi.hydration.data.HydrationState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "en-w411dp-h2400dp-xhdpi")
class HomeHeroCardTest {
    @get:Rule val rule = createComposeRule()

    private val slots = listOf(ButtonSpec(Drink.COFFEE, 200), ButtonSpec(Drink.TEA, 250), ButtonSpec(null, 300), ButtonSpec(null, 500))
    private val added = mutableListOf<ButtonSpec>()
    private val picked = mutableListOf<Drink>()
    private var dayOpened = 0
    private val edited = mutableListOf<Int>()

    private fun show(drink: Drink = Drink.WATER) {
        val state = HydrationState(
            2500, emptyList(), emptyList(), List(24) { 0 }, 0, HydrationSettings(),
            widgetDrink = drink, drinkMemory = mapOf(Drink.COFFEE to 180), buttons = slots,
        )
        rule.setContent {
            MaterialTheme { HomeHeroCard(state, onAdd = { added += it }, onUndo = {}, onPoke = {}, onPickDrink = { picked += it }, onAddEntry = {}, onOpenDay = { dayOpened++ }, onEditButtons = { edited += it }) }
        }
    }

    @Test
    fun showsTheWidgetButtonsInTheSameOrderAndReportsWhatWasTapped() {
        show()
        val nodes = listOf("Coffee 200 ml", "Tea 250 ml", "Add 300 ml", "Add 500 ml").map { rule.onNodeWithContentDescription(it) }
        val lefts = nodes.map { it.getBoundsInRoot().left }
        assertEquals(lefts.sorted(), lefts)
        nodes.forEach { it.performClick() }
        assertEquals(slots, added)
    }

    @Test
    fun theDrinkBarMarksTheSelectionSharedWithTheWidget() {
        show(Drink.COFFEE)
        rule.onNodeWithContentDescription("Pick drink: Coffee").assertIsSelected()
        rule.onNodeWithText("Coffee: for the next bottle", substring = true).assertExists()
        rule.onNodeWithContentDescription("Pick drink: Juice").performClick()
        assertEquals(listOf(Drink.JUICE), picked)
    }

    @Test
    fun tappingTheChartOpensTodaysEntries() {
        show()
        rule.onNodeWithContentDescription("Today's entries").performClick()
        assertEquals(1, dayOpened)
    }

    @Test
    fun holdingAButtonEditsItWithoutLoggingAnything() {
        show()
        rule.onNodeWithContentDescription("Tea 250 ml").performTouchInput { longClick() }
        assertEquals(listOf(1), edited)
        assertTrue(added.isEmpty())
    }

    @Test
    fun theEditorChangesOnlyTheChosenButton() {
        var saved: List<ButtonSpec>? = null
        rule.setContent { MaterialTheme { ButtonsEditor(slots, 2, onSave = { saved = it }, onDismiss = {}) } }
        rule.onNodeWithText("400").performScrollTo().performClick()
        rule.onNodeWithText("Save").performClick()
        assertEquals(slots.toMutableList().also { it[2] = ButtonSpec(null, 400) }, saved)
    }

    @Test
    fun aSelectedDrinkOffersItsUsualPortion() {
        show(Drink.COFFEE)
        rule.onNodeWithContentDescription("Coffee 180 ml").performClick()
        assertEquals(listOf(ButtonSpec(null, 180)), added)
    }

    @Test
    fun waterHasNoUsualPortionButtonJustTheEntryEditor() {
        show()
        rule.onNodeWithText("＋ Add entry").assertExists()
        assertTrue(rule.onAllNodes(androidx.compose.ui.test.hasText("＋250", substring = true)).fetchSemanticsNodes().isEmpty())
    }
}
