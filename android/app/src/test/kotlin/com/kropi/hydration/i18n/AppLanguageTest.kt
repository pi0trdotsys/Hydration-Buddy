package com.kropi.hydration.i18n

import android.content.Context
import android.os.LocaleList
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kropi.hydration.AppLanguage
import com.kropi.hydration.R
import com.kropi.hydration.testutil.LanguageRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Język telefonu i język wybrany w Ustawieniach, razem z tekstami, które widget bierze z kontekstu aplikacji. */
@RunWith(AndroidJUnit4::class)
class AppLanguageTest {
    @get:Rule val language = LanguageRule("pl-PL") // przywraca język procesu po teście
    private val app: Context = ApplicationProvider.getApplicationContext()

    @Test
    @Config(sdk = [34], qualifiers = "de")
    fun germanPhoneGetsEnglishTexts() = assertEquals("Same as the phone", app.getString(R.string.settings_language_system))

    @Test
    @Config(sdk = [34], qualifiers = "pl")
    fun polishPhoneGetsPolishTexts() = assertEquals("Jak w telefonie", app.getString(R.string.settings_language_system))

    @Test
    @Config(sdk = [31], qualifiers = "pl")
    fun choiceBeforeAndroid13ChangesTextsAndAsksForNewWidgets() {
        AppLanguage.choose(app, "pl")
        AppLanguage.widgetsRedrawn(app)
        assertFalse(AppLanguage.apply(app))

        AppLanguage.choose(app, "en")
        assertEquals("en", AppLanguage.chosen(app))
        assertEquals("en", AppLanguage.shown)
        assertEquals("Same as the phone", app.getString(R.string.settings_language_system))
        assertTrue("widgety są jeszcze po polsku", AppLanguage.apply(app))
    }

    @Test
    @Config(sdk = [34])
    fun screenRestoredInThePreviousLanguageIsOutdated() {
        val pl = LocaleList.forLanguageTags("pl-PL")
        val en = LocaleList.forLanguageTags("en-US")
        val none = LocaleList.getEmptyLocaleList()

        assertTrue("wybrano angielski, ekran wrócił po polsku", AppLanguage.outdated(screen = pl, own = en, phone = pl))
        assertTrue("wrócono do języka telefonu", AppLanguage.outdated(screen = pl, own = none, phone = en))
        assertFalse(AppLanguage.outdated(screen = pl, own = pl, phone = en))
        assertFalse(AppLanguage.outdated(screen = en, own = none, phone = en))
    }
}
