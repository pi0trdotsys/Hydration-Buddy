package com.kropi.hydration

import android.app.Activity
import android.content.Context
import android.content.res.Configuration

/**
 * Jasny albo ciemny wygląd aplikacji: jak w telefonie albo wybrany w Ustawieniach. Dotyczy tylko ekranów;
 * widget ma własny styl w swojej konfiguracji.
 */
enum class AppTheme(private val night: Int) {
    SYSTEM(Configuration.UI_MODE_NIGHT_UNDEFINED),
    LIGHT(Configuration.UI_MODE_NIGHT_NO),
    DARK(Configuration.UI_MODE_NIGHT_YES);

    companion object {
        private const val KEY = "theme"

        // Zwykłe SharedPreferences, nie DataStore: wybór musi być znany, zanim ekran zacznie się rysować.
        private fun prefs(context: Context) = context.getSharedPreferences("app_theme", Context.MODE_PRIVATE)

        fun chosen(context: Context): AppTheme =
            prefs(context).getString(KEY, null).let { saved -> entries.firstOrNull { it.name == saved } } ?: SYSTEM

        /** Wywołujący musi potem odtworzyć ekran (`recreate()`). */
        fun choose(context: Context, theme: AppTheme) = prefs(context).edit().putString(KEY, theme.name).apply()

        /** Do wywołania w `attachBaseContext`, po `super`. */
        fun applyTo(screen: Activity) {
            val theme = chosen(screen)
            if (theme != SYSTEM) screen.applyOverrideConfiguration(Configuration().apply { uiMode = theme.night })
        }
    }
}
