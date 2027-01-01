package com.kropi.hydration.widget

import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.AppWidgetId
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kropi.hydration.backup.BackupFormat
import com.kropi.hydration.data.Drink
import com.kropi.hydration.data.HydrationRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.junit.Assert.assertTrue
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Zachowanie przycisków widgetu wywołane tak, jak robi to Glance: przez [androidx.glance.appwidget.action.ActionCallback]. */
@RunWith(AndroidJUnit4::class)
class WidgetActionsInstrumentedTest {
    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    private val widgetId = AppWidgetId(1)
    private lateinit var repo: HydrationRepository

    @Before
    fun freshState() = runBlocking {
        repo = HydrationRepository(context)
        repo.restore(BackupFormat.Snapshot(0, "test", listOf(BackupFormat.Entry("goal", BackupFormat.Type.INT, 2500))))
    }

    @Test
    fun plainButtonLogsWaterByDefault() = runBlocking {
        AddWaterAction().onAction(context, widgetId, actionParametersOf(MlKey to 250))
        val state = repo.current()
        assertEquals(250, state.total)
        assertEquals(Drink.WATER, state.intakes.single().drink)
    }

    @Test
    fun selectedDrinkAppliesToOneBottleTapThenResetsToWater() = runBlocking {
        repo.setWidgetDrink(Drink.COFFEE)
        AddWaterAction().onAction(context, widgetId, actionParametersOf(MlKey to 250))
        AddWaterAction().onAction(context, widgetId, actionParametersOf(MlKey to 250))
        val drinks = repo.current().intakes.sortedBy { it.id }.map { it.drink }
        assertEquals(listOf(Drink.COFFEE, Drink.WATER), drinks)
        assertEquals(Drink.WATER, repo.widgetDrink())
    }

    @Test
    fun fixedDrinkButtonLogsThatDrinkAndLeavesSelectionAlone() = runBlocking {
        repo.setWidgetDrink(Drink.TEA)
        AddWaterAction().onAction(context, widgetId, actionParametersOf(MlKey to 200, DrinkKey to Drink.COFFEE.name))
        val state = repo.current()
        assertEquals(Drink.COFFEE, state.intakes.single().drink)
        assertEquals(Drink.TEA, repo.widgetDrink())
    }

    @Test
    fun tappingSelectedDrinkAgainFallsBackToWater() = runBlocking {
        SetDrinkAction().onAction(context, widgetId, actionParametersOf(DrinkKey to Drink.JUICE.name))
        assertEquals(Drink.JUICE, repo.widgetDrink())
        SetDrinkAction().onAction(context, widgetId, actionParametersOf(DrinkKey to Drink.JUICE.name))
        assertEquals(Drink.WATER, repo.widgetDrink())
    }

    @Test
    fun cyclingVisitsEveryDrinkAndWrapsAround() = runBlocking {
        val seen = mutableListOf<Drink>()
        repeat(Drink.entries.size) {
            CycleDrinkAction().onAction(context, widgetId, actionParametersOf())
            seen += repo.widgetDrink()
        }
        assertEquals(Drink.entries.size, seen.toSet().size)
        assertEquals(Drink.WATER, seen.last())
    }

    @Test
    fun theAppShowsTheButtonsSavedForTheWidget() = runBlocking {
        assertEquals(repo.current().settings.bottlesMl, repo.current().buttons.map { it.ml })
        val slots = listOf(
            com.kropi.hydration.data.ButtonSpec(Drink.COFFEE, 200), com.kropi.hydration.data.ButtonSpec(Drink.TEA, 250),
            com.kropi.hydration.data.ButtonSpec(null, 300), com.kropi.hydration.data.ButtonSpec(null, 500),
        )
        repo.saveWidgetConfig(77, com.kropi.hydration.data.WidgetConfig(slots), com.kropi.hydration.data.WidgetKind.HYDRATION)
        assertEquals(slots, repo.current().buttons)
        // „Zapomnij zapamiętane" przy widgecie na ekranie: aplikacja dalej pokazuje to, co widget.
        repo.clearWidgetTemplates()
        assertEquals(slots, repo.current().buttons)
        // Zestaw widgetu bez przycisków (szklanka) niczego tu nie zmienia.
        repo.saveWidgetConfig(78, com.kropi.hydration.data.WidgetConfig.default(listOf(1, 2, 3, 4)), com.kropi.hydration.data.WidgetKind.GLASS)
        assertEquals(slots, repo.current().buttons)
    }

    @Test
    fun changingButtonsInTheAppChangesTheMatchingWidgetAndKeepsItsStyle() = runBlocking {
        val kind = com.kropi.hydration.data.WidgetKind.HYDRATION
        val style = com.kropi.hydration.data.WidgetStyle.KROPI_DARK
        fun slots(vararg ml: Int) = ml.map { com.kropi.hydration.data.ButtonSpec(null, it) }
        repo.saveWidgetConfig(80, com.kropi.hydration.data.WidgetConfig(slots(1000, 1100, 1200, 1300)), kind)
        repo.saveWidgetConfig(81, com.kropi.hydration.data.WidgetConfig(slots(100, 200, 300, 400), style), kind)
        val changed = listOf(com.kropi.hydration.data.ButtonSpec(Drink.COFFEE, 180)) + slots(200, 300, 400)
        repo.saveHomeButtons(changed)
        assertEquals(changed, repo.current().buttons)
        assertEquals(com.kropi.hydration.data.WidgetConfig(changed, style), repo.widgetConfigOnce(81))
        assertEquals(slots(1000, 1100, 1200, 1300), repo.widgetConfigOnce(80).slots)
    }

    @Test
    fun undoThenRestoreActionsRoundTrip() = runBlocking {
        AddWaterAction().onAction(context, widgetId, actionParametersOf(MlKey to 330))
        UndoWaterAction().onAction(context, widgetId, actionParametersOf())
        val afterUndo = repo.current()
        assertEquals(0, afterUndo.total)
        assertNotNull(afterUndo.undo)

        RestoreUndoAction().onAction(context, widgetId, actionParametersOf())
        val afterRestore = repo.current()
        assertEquals(330, afterRestore.total)
        assertNull(afterRestore.undo)
    }

    @Test
    fun pouringAnimatesTheWidgetTotalInSteps() = runBlocking {
        repo.addWater(250)
        val seen = mutableListOf<Int>()
        val job = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Default).launch {
            repo.widgetState().collect { seen += it.total }
        }
        delay(300)
        WidgetPour.pourAdd(context, 500, Drink.WATER, repo)
        delay(300)
        job.cancel()

        // Przed dolaniem 250, na końcu 750, a po drodze kilka pośrednich wartości — rosnąco.
        assertEquals(250, seen.first())
        assertEquals(750, seen.last())
        assertTrue("za mało klatek: $seen", seen.distinct().size >= 4)
        assertEquals(seen.sorted(), seen)
        assertNull(WidgetPour.fraction.value)
        assertEquals(750, repo.current().total)
    }

    @Test
    fun theWidgetButtonStillStoresTheWholeSipAfterTheAnimation() = runBlocking {
        AddWaterAction().onAction(context, widgetId, actionParametersOf(MlKey to 330))
        assertEquals(330, repo.current().total)
        assertNull(WidgetPour.fraction.value)
    }

    @Test
    fun quickTapsAreSerialisedAndAllCounted() = runBlocking {
        val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Default)
        val a = scope.async { WidgetPour.pourAdd(context, 100, Drink.WATER, repo) }
        val b = scope.async { WidgetPour.pourAdd(context, 200, Drink.WATER, repo) }
        a.await(); b.await()
        assertEquals(300, repo.current().total)
        assertNull(WidgetPour.fraction.value)
    }
}
