package com.kropi.hydration.widget

import android.content.Context
import androidx.glance.appwidget.updateAll

/**
 * Odświeża wszystkie widgety Kropi (główny, „dolej szklankę" i tygodniowy). Wywoływane po każdej
 * zmianie danych; błąd jednego widgetu nie może przerwać zapisu ani odświeżenia pozostałych.
 */
suspend fun updateAllWidgets(context: Context) {
    runCatching { HydrationWidget().updateAll(context) }
    runCatching { GlassWidget().updateAll(context) }
    runCatching { WeekWidget().updateAll(context) }
}

/** Identyfikatory wszystkich widgetów Kropi, które teraz leżą na ekranie. */
fun allWidgetIds(context: Context): Set<Int> {
    val manager = android.appwidget.AppWidgetManager.getInstance(context)
    return listOf(HydrationWidgetReceiver::class.java, GlassWidgetReceiver::class.java, WeekWidgetReceiver::class.java)
        .flatMap { manager.getAppWidgetIds(android.content.ComponentName(context, it)).toList() }
        .toSet()
}
