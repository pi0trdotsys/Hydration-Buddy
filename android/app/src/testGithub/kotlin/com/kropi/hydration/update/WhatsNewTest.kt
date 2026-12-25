package com.kropi.hydration.update

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kropi.hydration.update.UpdateLogic.Notes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Okno „Co nowego" po aktualizacji pokazuje zmiany ze wszystkich wersji od ostatnio używanej. */
@RunWith(AndroidJUnit4::class)
class WhatsNewTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val installed = UpdateManager.installedVersionName(context)

    private fun remember(lastUsed: String) {
        val notes = listOf(
            Notes("999.0.0", "", "- jeszcze nie zainstalowana"),
            Notes(installed, "", "- zmiana w zainstalowanej"),
            Notes("1.0.1", "", "- zmiana w pominiętej"),
            Notes("1.0.0", "", "- dawno znana"),
        )
        context.getSharedPreferences("kropi_update", Context.MODE_PRIVATE).edit()
            .putString("all_notes", UpdateLogic.encode(notes)).putString("seen_version", lastUsed).commit()
    }

    @Test
    fun coversSkippedVersionsAndShowsOnce() {
        remember(lastUsed = "1.0.0")
        assertEquals(
            installed to "# $installed\n\n- zmiana w zainstalowanej\n\n# 1.0.1\n\n- zmiana w pominiętej",
            UpdateManager.pendingWhatsNew(context),
        )
        assertNull("drugi raz", UpdateManager.pendingWhatsNew(context))
    }

    @Test
    @Config(qualifiers = "pl")
    fun inPolishShowsThePolishPart() = assertEquals("- zmiana", installedNotes())

    @Test
    @Config(qualifiers = "de")
    fun inAnyOtherLanguageShowsTheEnglishPart() = assertEquals("- change", installedNotes())

    private fun installedNotes(): String? {
        val notes = listOf(Notes(installed, "", "- zmiana\n\n### English\n\n- change"))
        context.getSharedPreferences("kropi_update", Context.MODE_PRIVATE).edit()
            .putString("all_notes", UpdateLogic.encode(notes)).commit()
        return UpdateManager.notesForInstalled(context)
    }

    @Test
    fun aFreshInstallShowsNothing() {
        remember(lastUsed = "")
        assertNull(UpdateManager.pendingWhatsNew(context))
        assertEquals("- zmiana w zainstalowanej", UpdateManager.notesForInstalled(context))
    }
}
