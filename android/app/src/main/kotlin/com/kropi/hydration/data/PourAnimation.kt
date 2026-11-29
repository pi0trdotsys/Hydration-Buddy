package com.kropi.hydration.data

import java.time.LocalDate

/**
 * Stan widgetu w trakcie dolewania: najnowszy dzisiejszy łyk jest pokazany w [fraction] (0…1). Ponieważ suma,
 * pasek postępu, pozostałe ml, plan i wykres liczą się z listy łyków, wystarczy przeskalować jeden wpis — reszta
 * idzie za nim sama.
 */
object PourAnimation {
    /**
     * [afterId] to największy id łyku sprzed dolania: animujemy tylko wpis nowszy od niego. Zanim nowy łyk trafi do
     * bazy, nic się nie zmienia — bez tego animacja przycięłaby ostatni, stary łyk i suma na chwilę spadałaby.
     */
    fun applyTo(state: HydrationState, fraction: Float, afterId: Long = Long.MIN_VALUE): HydrationState {
        val f = fraction.coerceIn(0f, 1f)
        if (f >= 1f) return state
        val today = LocalDate.now().toEpochDay()
        val newest = state.intakes.filter { it.epochDay == today && it.id > afterId }.maxByOrNull { it.id } ?: return state
        val scaled = newest.copy(
            ml = Math.round(newest.ml * f),
            counted = Math.round(newest.counted * f),
        )
        return state.copy(intakes = state.intakes.map { if (it.id == newest.id) scaled else it })
    }

    /** Szybki start i łagodne wyhamowanie (jak wlewanie wody). */
    fun easeOut(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        val inv = 1f - x
        return 1f - inv * inv * inv
    }
}
