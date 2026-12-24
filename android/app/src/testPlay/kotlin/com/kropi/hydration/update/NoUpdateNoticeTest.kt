package com.kropi.hydration.update

import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.testing.TestListenableWorkerBuilder
import com.kropi.hydration.BuildConfig
import com.kropi.hydration.notifications.NotificationHelper
import com.kropi.hydration.notifications.ReminderWorker
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Wariant Google Play aktualizuje sklep: Kropi nie pyta o wydania i nie wysyła powiadomienia o nowej wersji. */
@RunWith(AndroidJUnit4::class)
class NoUpdateNoticeTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun theTickNeverMentionsANewVersion() = runBlocking {
        // Dane, po których wariant z GitHuba powiadomiłby od razu.
        context.getSharedPreferences("kropi_update", Context.MODE_PRIVATE).edit()
            .putLong("checked_at", System.currentTimeMillis()).putString("found", "999.0.0").commit()
        TestListenableWorkerBuilder<ReminderWorker>(context).build().doWork()

        val manager = context.getSystemService(NotificationManager::class.java)
        assertTrue(manager.activeNotifications.none { it.id == NotificationHelper.UPDATE_NOTIFICATION_ID })
        assertTrue(manager.notificationChannels.none { it.id == "kropi_updates" })
        assertEquals(UpdateWatch.Result.SWITCHED_OFF, UpdateManager.backgroundCheck(context))
    }

    @Test
    fun hasNeitherTheInternetNorTheUpdater() {
        val permissions = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS).requestedPermissions.orEmpty()
        assertFalse(permissions.contains("android.permission.INTERNET"))
        assertFalse(permissions.contains("android.permission.REQUEST_INSTALL_PACKAGES"))
        assertFalse(BuildConfig.UPDATER_ENABLED)
    }
}
