package com.kropi.hydration.notifications

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kropi.hydration.R
import com.kropi.hydration.data.Drink
import com.kropi.hydration.data.HydrationRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/**
 * Przypomnienie ma przycisk „Wypiłem 250 ml". Gdy łyk zapisano inną drogą (widget, kafelek, aplikacja, tag NFC),
 * musi zniknąć — inaczej ten sam łyk da się doliczyć drugi raz.
 */
@RunWith(AndroidJUnit4::class)
class ReminderClearedTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val manager = context.getSystemService(NotificationManager::class.java)

    private fun showAll() {
        NotificationHelper.ensureChannel(context)
        ALL.forEach { id ->
            manager.notify(id, NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ID).setSmallIcon(R.drawable.ic_notification).build())
        }
    }

    private fun shown(): Set<Int> = manager.activeNotifications.map { it.id }.toSet()

    // Jeden test, bo baza i DataStore są wspólne dla całego procesu.
    @Test
    fun aDrinkLoggedAnywhereClearsTheReminder() = runBlocking {
        val repo = HydrationRepository(context)
        val today = LocalDate.now().toEpochDay()

        // Widget, kafelek i skróty: łyk „teraz".
        showAll()
        repo.addIntake(250)
        assertEquals("łyk teraz", OTHERS, shown())

        // Edytor w aplikacji zawsze podaje dzień i godzinę.
        showAll()
        repo.addIntake(250, Drink.WATER, null, today, 0)
        assertEquals("łyk z edytora", OTHERS, shown())

        // Wpis do wczoraj nie zmienia dzisiejszego bilansu, więc przypomnienie zostaje.
        showAll()
        repo.addIntake(250, Drink.WATER, null, today - 1, 600)
        assertEquals("łyk wczoraj", ALL, shown())
    }

    private companion object {
        val OTHERS = setOf(NotificationHelper.SUMMARY_NOTIFICATION_ID, NotificationHelper.UPDATE_NOTIFICATION_ID, NotificationHelper.WEEKLY_NOTIFICATION_ID)
        val ALL = OTHERS + NotificationHelper.REMINDER_NOTIFICATION_ID + NotificationHelper.NUDGE_NOTIFICATION_ID
    }
}
