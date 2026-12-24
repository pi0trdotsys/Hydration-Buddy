package com.kropi.hydration

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import com.kropi.hydration.widget.updateAllWidgets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Ustawia język, zanim cokolwiek się uruchomi, i przerysowuje widgety, gdy język się zmienił. */
class KropiApp : Application() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        refreshLanguage()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        refreshLanguage()
    }

    fun refreshLanguage() {
        if (!AppLanguage.apply(this)) return
        scope.launch {
            updateAllWidgets(this@KropiApp)
            AppLanguage.widgetsRedrawn(this@KropiApp)
        }
    }
}

/** Zmiana języka telefonu, gdy aplikacja nie działa: samo uruchomienie procesu odświeża widgety. */
class LanguageChangedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_LOCALE_CHANGED) return
        (context.applicationContext as? KropiApp)?.refreshLanguage()
    }
}
