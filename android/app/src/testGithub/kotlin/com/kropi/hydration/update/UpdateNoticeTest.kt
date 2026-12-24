package com.kropi.hydration.update

import android.app.Activity
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import com.kropi.hydration.data.HydrationRepository
import com.kropi.hydration.notifications.NotificationHelper
import com.kropi.hydration.notifications.ReminderWorker
import com.kropi.hydration.ui.MainActivity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Powiadomienie o nowej wersji na odpowiedzi GitHuba zapamiętanej przed chwilą, więc bez sieci. */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "pl")
class UpdateNoticeTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val manager = context.getSystemService(NotificationManager::class.java)
    private val installed = UpdateManager.installedVersionName(context)

    private val shown: Notification?
        get() = manager.activeNotifications.firstOrNull { it.id == NotificationHelper.UPDATE_NOTIFICATION_ID }?.notification

    @Before
    fun aNewVersionIsKnown() {
        val notes = listOf(
            UpdateLogic.Notes("999.1.0", "", "- druga zmiana"),
            UpdateLogic.Notes("999.0.0", "", "- pierwsza zmiana"),
            UpdateLogic.Notes(installed, "", "- już zainstalowana"),
        )
        context.getSharedPreferences("kropi_update", Context.MODE_PRIVATE).edit().clear()
            .putLong("checked_at", System.currentTimeMillis())
            .putString("found", "999.1.0")
            .putString("all_notes", UpdateLogic.encode(notes)).commit()
    }

    @After
    fun forgetTheRequest() {
        UpdateRequest.show = false
        UpdateRequest.download = false
    }

    @Test
    fun theTickSaysItAlsoWithRemindersOff() = runBlocking {
        val repo = HydrationRepository(context)
        repo.saveSettings(repo.current().settings.copy(remindersEnabled = false))
        val worker = TestListenableWorkerBuilder<ReminderWorker>(context).build()
        assertEquals(ListenableWorker.Result.success(), worker.doWork())
        assertEquals("Kropi 999.1.0 jest gotowe", shown!!.extras.getString(Notification.EXTRA_TITLE))
    }

    @Test
    fun listsTheChangesOfSkippedVersionsAndOffersTheUpdate() {
        assertEquals(UpdateWatch.Result.SAID, UpdateManager.backgroundCheck(context))
        val n = shown!!
        assertEquals("999.1.0\n• druga zmiana\n999.0.0\n• pierwsza zmiana", n.extras.getCharSequence(Notification.EXTRA_BIG_TEXT).toString())
        val action = n.actions.single()
        assertEquals("Zaktualizuj", action.title)
        assertNotEquals("osobne intenty", n.contentIntent, action.actionIntent)
        val tap = shadowOf(n.contentIntent)
        val button = shadowOf(action.actionIntent)
        assertTrue(tap.isActivityIntent && button.isActivityIntent)
        assertFalse(tap.savedIntent.getBooleanExtra(UpdateOpenActivity.EXTRA_DOWNLOAD, false))
        assertTrue(button.savedIntent.getBooleanExtra(UpdateOpenActivity.EXTRA_DOWNLOAD, false))
    }

    @Test
    fun withoutConsentItComesLater() {
        shadowOf(manager).setNotificationsEnabled(false)
        assertEquals(UpdateWatch.Result.BLOCKED, UpdateManager.backgroundCheck(context))
        assertNull(shown)
        shadowOf(manager).setNotificationsEnabled(true)
        assertEquals(UpdateWatch.Result.SAID, UpdateManager.backgroundCheck(context))
        assertEquals(UpdateWatch.Result.ALREADY_SAID, UpdateManager.backgroundCheck(context))
    }

    @Test
    fun theSwitchTurnsItOff() {
        assertTrue("domyślnie włączone", UpdateManager.noticesOn(context))
        UpdateManager.backgroundCheck(context)
        UpdateManager.setNotices(context, false)
        assertNull("znika razem z przełącznikiem", shown)
        assertEquals(UpdateWatch.Result.SWITCHED_OFF, UpdateManager.backgroundCheck(context))
    }

    @Test
    fun aVersionSeenInTheAppIsNotAnnounced() {
        UpdateManager.markKnown(context, "999.1.0")
        assertEquals(UpdateWatch.Result.ALREADY_SAID, UpdateManager.backgroundCheck(context))
        assertNull(shown)
    }

    @Test
    fun quietAtNight() {
        UpdateNotice.show(context, "999.1.0", emptyList(), hour = 23)
        assertEquals(Notification.GROUP_ALERT_SUMMARY, shown!!.groupAlertBehavior)
        UpdateNotice.clear(context)
        UpdateNotice.show(context, "999.1.0", emptyList(), hour = 12)
        assertEquals(Notification.GROUP_ALERT_ALL, shown!!.groupAlertBehavior)
        assertEquals("Dotknij, żeby zobaczyć, co się zmieniło.", shown!!.extras.getCharSequence(Notification.EXTRA_TEXT).toString())
    }

    private fun open(download: Boolean): Intent {
        val intent = Intent(context, UpdateOpenActivity::class.java).putExtra(UpdateOpenActivity.EXTRA_DOWNLOAD, download)
        val activity: Activity = Robolectric.buildActivity(UpdateOpenActivity::class.java, intent).create().get()
        assertTrue(activity.isFinishing)
        return shadowOf(activity).nextStartedActivity
    }

    @Test
    fun theButtonAsksForTheDownloadAndATapDoesNot() {
        UpdateManager.backgroundCheck(context)
        val next = open(download = true)
        assertEquals(MainActivity::class.java.name, next.component?.className)
        assertEquals("SETTINGS", next.getStringExtra(NotificationHelper.EXTRA_OPEN_TAB))
        assertTrue(UpdateRequest.show && UpdateRequest.download)
        assertNull("przycisk zamyka powiadomienie", shown)

        open(download = false)
        assertTrue(UpdateRequest.show)
        assertFalse(UpdateRequest.download)
    }
}
