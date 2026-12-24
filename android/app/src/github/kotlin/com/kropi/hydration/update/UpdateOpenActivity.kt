package com.kropi.hydration.update

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.kropi.hydration.notifications.NotificationHelper
import com.kropi.hydration.ui.MainActivity

/**
 * Dotknięcie powiadomienia o nowej wersji: otwiera kartę Aktualizacje, a przycisk „Zaktualizuj" od razu zaczyna
 * tam pobieranie. Osobna, nieeksportowana aktywność, żeby pobierania nie mogła zacząć inna aplikacja.
 */
class UpdateOpenActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Przycisk, inaczej niż dotknięcie, sam nie zamyka powiadomienia.
        UpdateNotice.clear(this)
        UpdateRequest.show = true
        UpdateRequest.download = intent.getBooleanExtra(EXTRA_DOWNLOAD, false)
        startActivity(
            Intent(this, MainActivity::class.java)
                .putExtra(NotificationHelper.EXTRA_OPEN_TAB, "SETTINGS")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        )
        finish()
    }

    companion object {
        const val EXTRA_DOWNLOAD = "download"
    }
}
