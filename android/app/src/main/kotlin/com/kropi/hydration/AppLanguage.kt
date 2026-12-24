package com.kropi.hydration

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.kropi.hydration.data.Lang
import java.util.Locale

/**
 * Język aplikacji: jak w telefonie albo wybrany w Ustawieniach. Od Androida 13 wybór pamięta system
 * (widać go też w ustawieniach telefonu), na starszych wersjach aplikacja sama.
 */
object AppLanguage {
    private const val PREFS = "app_language"
    private const val KEY_CHOSEN = "language"
    private const val KEY_WIDGETS = "widgets"

    /** Język, w którym widgety mają się teraz narysować. Odczyt w kompozycji przerysowuje je po zmianie. */
    var shown: String by mutableStateOf(current())
        private set

    private fun current(): String = if (Lang.isEnglish) "en" else "pl"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Wybrany język („pl", „en") albo null, gdy aplikacja idzie za telefonem. */
    fun chosen(context: Context): String? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val own = context.getSystemService(LocaleManager::class.java).applicationLocales
            if (own.isEmpty) null else if (own[0].language == "pl") "pl" else "en"
        } else {
            prefs(context).getString(KEY_CHOSEN, null)
        }

    /** Ustawia język. Od Androida 13 ekran odświeża system; wcześniej wywołujący musi zrobić `recreate()`. */
    fun choose(context: Context, tag: String?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java).applicationLocales =
                if (tag == null) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(tag)
        } else {
            prefs(context).edit().putString(KEY_CHOSEN, tag).apply()
            apply(context.applicationContext, tag)
        }
    }

    /**
     * Ustawia język całego procesu (na Androidzie 12 i starszych) i mówi, czy widgety są jeszcze w poprzednim.
     * Wywoływane przy starcie procesu i po każdej zmianie konfiguracji.
     */
    fun apply(app: Context, tag: String? = chosen(app)): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            val locale = tag?.let(Locale::forLanguageTag) ?: Resources.getSystem().configuration.locales[0]
            if (Locale.getDefault() != locale || app.resources.configuration.locales[0] != locale) {
                Locale.setDefault(locale)
                val config = Configuration(app.resources.configuration).apply { setLocale(locale) }
                @Suppress("DEPRECATION") // jedyny sposób, żeby zmienić też teksty odbiorników, usług i widgetów
                app.resources.updateConfiguration(config, app.resources.displayMetrics)
            }
        }
        shown = current()
        return prefs(app).getString(KEY_WIDGETS, null) != shown
    }

    /**
     * Android pamięta język razem z ekranem z listy ostatnich. Gdy zmieniono go w ustawieniach telefonu, a Kropi nie było
     * w pamięci, ekran wracał w poprzednim i cofał też język widgetów. Ponowne ustawienie tego samego wyboru to naprawia.
     */
    fun correctRestoredScreen(screen: Activity) {
        if (screenChecked || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        screenChecked = true
        val manager = screen.getSystemService(LocaleManager::class.java)
        val own = manager.applicationLocales
        if (outdated(screen.resources.configuration.locales, own, manager.systemLocales)) manager.applicationLocales = own
    }

    /** Raz na uruchomienie procesu: później Android sam zmienia język ekranu, a ekran nie może odtwarzać się w kółko. */
    private var screenChecked = false

    /** Czy ekran jest w innym języku niż wybrany, a bez wyboru: niż telefon. */
    internal fun outdated(screen: LocaleList, own: LocaleList, phone: LocaleList): Boolean =
        screen[0].language != (if (own.isEmpty) phone else own)[0].language

    fun widgetsRedrawn(app: Context) = prefs(app).edit().putString(KEY_WIDGETS, shown).apply()

    /** Dla ekranów na Androidzie 12 i starszych: zasoby w wybranym języku. */
    fun wrap(base: Context): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return base
        val tag = chosen(base) ?: return base
        return base.createConfigurationContext(Configuration(base.resources.configuration).apply { setLocale(Locale.forLanguageTag(tag)) })
    }
}
