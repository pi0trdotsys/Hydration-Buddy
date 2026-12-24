package com.kropi.hydration.data

import java.util.Locale

/**
 * Język treści w warstwie danych, która nie ma Contextu (plany, komunikaty maskotki, ciekawostki).
 * Po polsku, gdy telefon (albo język aplikacji wybrany w Ustawieniach) jest polski, a w każdym innym
 * języku po angielsku. Tak samo wybierane są napisy interfejsu: `values-pl` i domyślne `values`.
 */
object Lang {
    val isEnglish: Boolean get() = Locale.getDefault().language != "pl"

    /** Locale do nazw dni i miesięcy: zawsze w języku tekstów. */
    val locale: Locale get() = if (isEnglish) Locale.ENGLISH else Locale.forLanguageTag("pl-PL")
}

/** Polski albo angielski wariant krótkiego napisu. */
fun tr(pl: String, en: String): String = if (Lang.isEnglish) en else pl
