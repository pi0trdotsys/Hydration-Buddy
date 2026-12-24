package com.kropi.hydration.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.kropi.hydration.R
import com.kropi.hydration.data.HydrationPlan
import com.kropi.hydration.data.HydrationState
import com.kropi.hydration.data.formatMl
import com.kropi.hydration.ui.MainActivity

object NotificationHelper {
    const val CHANNEL_ID = "hydration_reminders"
    const val REMINDER_NOTIFICATION_ID = 1001
    const val SUMMARY_NOTIFICATION_ID = 1002
    const val UPDATE_NOTIFICATION_ID = 1003
    const val NUDGE_NOTIFICATION_ID = 1004
    const val UPDATE_CHANNEL_ID = "kropi_updates"

    /** Zamyka powiadomienia z przyciskiem „Wypiłem": zwykłe przypomnienie i przypomnienia poza planem. */
    fun cancelReminders(context: Context) {
        context.getSystemService(NotificationManager::class.java)?.apply {
            cancel(REMINDER_NOTIFICATION_ID)
            cancel(NUDGE_NOTIFICATION_ID)
        }
    }

    /** Otwórz aplikację od razu na wskazanej zakładce (np. Ustawienia z kartą aktualizacji). */
    const val EXTRA_OPEN_TAB = "open_tab"

    /** Aktualizacje mają własny, cichszy kanał — nie dostają dźwięku „pluskania". */
    fun ensureUpdateChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(UPDATE_CHANNEL_ID) != null) return
        manager.createNotificationChannel(
            NotificationChannel(UPDATE_CHANNEL_ID, context.getString(R.string.notif_update_channel_name), NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = context.getString(R.string.notif_update_channel_desc)
            },
        )
    }

    fun buildUpdateNotification(context: Context, version: String): Notification {
        val open = PendingIntent.getActivity(
            context, 4,
            Intent(context, MainActivity::class.java).putExtra(EXTRA_OPEN_TAB, "SETTINGS"),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(context, UPDATE_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF00DFE8.toInt())
            .setContentTitle(context.getString(R.string.notif_update_title, version))
            .setContentText(context.getString(R.string.notif_update_text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .setAutoCancel(true)
            .setContentIntent(open)
            .build()
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val soundUri = Uri.parse("android.resource://${context.packageName}/${R.raw.water_notification}")
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notif_reminder_channel_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.notif_reminder_channel_desc)
            enableLights(true)
            lightColor = 0xFF00DFE8.toInt()
            enableVibration(true)
            vibrationPattern = longLongArrayOf(0, 120, 80, 160)
            setSound(soundUri, audioAttributes)
        }
        manager.createNotificationChannel(channel)
    }

    private fun longLongArrayOf(vararg v: Long) = v

    /**
     * Wieczorne podsumowanie — bez przycisków dolewania, bo okno picia już się
     * zamknęło. Jego rolą jest domknąć dzień, a nie wyciągać jeszcze jedną szklankę.
     */
    fun buildSummaryNotification(context: Context, title: String, shortText: String, fullText: String): Notification {
        val openAppIntent = PendingIntent.getActivity(
            context, 3,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF00DFE8.toInt())
            .setContentTitle(title)
            .setContentText(shortText)
            .setStyle(NotificationCompat.BigTextStyle().setBigContentTitle(title).bigText(fullText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent)
            .build()
    }

    /**
     * Powiadomienie liczone pod konkretnego użytkownika: przycisk dolewa dokładnie
     * tyle, ile przewiduje najbliższa porcja z planu ([HydrationPlan]), pasek
     * postępu pokazuje dzisiejszy bilans, a rozwinięta treść — cały rozkład
     * godzin, po których cel dnia się domyka.
     */
    fun buildReminderNotification(
        context: Context,
        state: HydrationState,
        plan: HydrationPlan,
        title: String,
        shortText: String,
        fullText: String,
    ): Notification {
        val openAppIntent = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val portionMl = plan.next?.ml ?: state.settings.reminderGlassMl
        val drinkIntent = Intent(context, DrinkActionReceiver::class.java).apply {
            action = DrinkActionReceiver.ACTION_MARK_DRUNK
            putExtra(DrinkActionReceiver.EXTRA_ML, portionMl)
        }
        val drinkPendingIntent = PendingIntent.getBroadcast(
            context, 1, drinkIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val snoozeIntent = Intent(context, DrinkActionReceiver::class.java).apply {
            action = DrinkActionReceiver.ACTION_SNOOZE
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context, 2, snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val pct = (state.progress * 100).toInt()

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF00DFE8.toInt())
            .setContentTitle(title)
            .setContentText(shortText)
            .setSubText(context.getString(R.string.notif_subtext, pct.toString(), formatMl(state.goal)))
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle(title)
                    .bigText(fullText),
            )
            .setProgress(state.goal.coerceAtLeast(1), state.total.coerceAtMost(state.goal), false)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent)
            .addAction(0, context.getString(R.string.notif_action_drank, formatMl(portionMl)), drinkPendingIntent)
            .addAction(0, context.getString(R.string.notif_action_snooze), snoozePendingIntent)
            .build()
    }

    /**
     * Krótkie „szturchnięcie" poza planem godzinowym: przed typową przerwą w piciu, po kawie, po powrocie do
     * domu, po treningu, gdy zagrożona jest seria. Jeden przycisk dolewa podaną porcję.
     */
    fun buildNudgeNotification(context: Context, title: String, text: String, drinkMl: Int, state: HydrationState): Notification {
        val open = PendingIntent.getActivity(
            context, 5,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val drink = PendingIntent.getBroadcast(
            context, 6,
            Intent(context, DrinkActionReceiver::class.java).apply {
                action = DrinkActionReceiver.ACTION_MARK_DRUNK
                putExtra(DrinkActionReceiver.EXTRA_ML, drinkMl)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF00DFE8.toInt())
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().setBigContentTitle(title).bigText(text))
            .setSubText(context.getString(R.string.notif_subtext, ((state.progress * 100).toInt()).toString(), formatMl(state.goal)))
            .setProgress(state.goal.coerceAtLeast(1), state.total.coerceAtMost(state.goal), false)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(open)
            .addAction(0, context.getString(R.string.notif_action_drank, formatMl(drinkMl)), drink)
            .build()
    }

    const val WEEKLY_NOTIFICATION_ID = 1005

    /** Niedzielne podsumowanie tygodnia; dotknięcie otwiera Historię. */
    fun buildWeeklyNotification(context: Context, title: String, text: String): Notification {
        val open = PendingIntent.getActivity(
            context, 7,
            Intent(context, MainActivity::class.java).putExtra(EXTRA_OPEN_TAB, "HISTORY"),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF00DFE8.toInt())
            .setContentTitle(title)
            .setContentText(text.lineSequence().firstOrNull().orEmpty())
            .setStyle(NotificationCompat.BigTextStyle().setBigContentTitle(title).bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(open)
            .build()
    }
}
