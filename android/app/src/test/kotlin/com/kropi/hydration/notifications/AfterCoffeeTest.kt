package com.kropi.hydration.notifications

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.Configuration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.kropi.hydration.data.Drink
import com.kropi.hydration.data.HydrationRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.LocalTime

/** „Woda po kawie": odliczanie startuje także dla kawy dodanej w edytorze, który zawsze podaje dzień i godzinę. */
@RunWith(AndroidJUnit4::class)
class AfterCoffeeTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    private fun pending(): Int =
        WorkManager.getInstance(context).getWorkInfosForUniqueWork(AnchorWorker.WORK_NAME).get().count { it.state == WorkInfo.State.ENQUEUED }

    @Test
    fun coffeeFromTheEditorStartsTheCountdown() = runBlocking {
        WorkManager.initialize(context, Configuration.Builder().build())
        val repo = HydrationRepository(context)
        repo.saveSettings(repo.current().settings.copy(anchorAfterCoffee = true))
        val today = LocalDate.now().toEpochDay()
        val now = LocalTime.now().let { it.hour * 60 + it.minute }

        repo.addIntake(200, Drink.COFFEE, null, today - 1, now)
        assertEquals("wczorajsza kawa niczego nie uruchamia", 0, pending())

        repo.addIntake(200, Drink.COFFEE, null, today, now)
        assertEquals("kawa z edytora", 1, pending())
    }

    @Test
    fun theReminderComesTwentyMinutesAfterTheCoffeeNotAfterTheEntry() {
        assertEquals(20L, AnchorWorker.delayMinutes(coffeeMinute = 600, nowMinute = 600))
        assertEquals(8L, AnchorWorker.delayMinutes(coffeeMinute = 600, nowMinute = 612))
        assertEquals(1L, AnchorWorker.delayMinutes(coffeeMinute = 600, nowMinute = 619))
    }

    @Test
    fun coffeeLoggedTooLateGetsNoReminder() {
        assertNull(AnchorWorker.delayMinutes(coffeeMinute = 600, nowMinute = 620))
        assertNull(AnchorWorker.delayMinutes(coffeeMinute = 600, nowMinute = 900))
        assertNull(AnchorWorker.delayMinutes(coffeeMinute = 900, nowMinute = 600))
    }
}
