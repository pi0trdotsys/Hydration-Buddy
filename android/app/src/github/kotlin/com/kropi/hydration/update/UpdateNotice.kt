package com.kropi.hydration.update

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.kropi.hydration.R
import com.kropi.hydration.notifications.NotificationHelper
import java.time.LocalTime

/** Powiadomienie o nowej wersji. Tylko mówi: pobieranie zaczyna użytkownik, a instalację potwierdza w oknie Androida. */
object UpdateNotice {
    private const val CHANNEL_ID = "kropi_updates"

    /** Android ucina tekst powiadomienia po 1024 znakach. */
    private const val MAX_TEXT = 1000

    /** false bez zgody na powiadomienia albo po wyłączeniu ich w Androidzie (całych lub samego kanału). */
    fun allowed(c: Context): Boolean {
        val manager = NotificationManagerCompat.from(c)
        val channel = manager.getNotificationChannel(CHANNEL_ID)
        return manager.areNotificationsEnabled() && channel?.importance != NotificationManager.IMPORTANCE_NONE
    }

    @SuppressLint("MissingPermission") // sprawdza allowed(), a odmowę w ostatniej chwili łapie catch
    fun show(c: Context, version: String, changes: List<UpdateLogic.Notes>, hour: Int = LocalTime.now().hour): Boolean {
        ensureChannel(c)
        return try {
            NotificationManagerCompat.from(c).notify(NotificationHelper.UPDATE_NOTIFICATION_ID, build(c, version, changes, hour))
            true
        } catch (e: SecurityException) {
            false
        }
    }

    fun clear(c: Context) = NotificationManagerCompat.from(c).cancel(NotificationHelper.UPDATE_NOTIFICATION_ID)

    /** Aktualizacje mają własny, cichszy kanał — nie dostają dźwięku „pluskania". */
    private fun ensureChannel(c: Context) {
        c.getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL_ID, c.getString(R.string.notif_update_channel_name), NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = c.getString(R.string.notif_update_channel_desc)
            },
        )
    }

    private fun build(c: Context, version: String, changes: List<UpdateLogic.Notes>, hour: Int): Notification {
        val title = c.getString(R.string.notif_update_title, version)
        val text = UpdateWatch.summary(changes, MAX_TEXT) { c.resources.getQuantityString(R.plurals.notif_update_more, it, it) }
            .ifEmpty { c.getString(R.string.notif_update_text) }
        return NotificationCompat.Builder(c, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF00DFE8.toInt())
            .setContentTitle(title)
            .setContentText(text.replace('\n', ' '))
            .setStyle(NotificationCompat.BigTextStyle().setBigContentTitle(title).bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setSilent(UpdateWatch.quietHour(hour))
            .setContentIntent(open(c, download = false))
            .addAction(0, c.getString(R.string.notif_update_action), open(c, download = true))
            .build()
    }

    /** Osobne kody, bo same dodatki intentu nie rozróżniają PendingIntentów. */
    private fun open(c: Context, download: Boolean): PendingIntent = PendingIntent.getActivity(
        c, if (download) 8 else 4,
        Intent(c, UpdateOpenActivity::class.java)
            .putExtra(UpdateOpenActivity.EXTRA_DOWNLOAD, download)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}
