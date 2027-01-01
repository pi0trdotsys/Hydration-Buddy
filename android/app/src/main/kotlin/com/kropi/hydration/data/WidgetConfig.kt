package com.kropi.hydration.data

/** Styl kolorów widgetu: własna paleta Kropi albo kolory z tapety (Material You). */
enum class WidgetStyle(
    private val labelPl: String, private val labelEn: String,
    private val hintPl: String, private val hintEn: String,
) {
    KROPI("Kropi", "Kropi", "Własna paleta, jasna lub ciemna zależnie od systemu.", "Kropi's own palette, light or dark following the system."),
    KROPI_DARK("Kropi ciemny", "Kropi dark", "Własna paleta, zawsze ciemna — tak wyglądał widget do tej pory.", "Kropi's own palette, always dark — how the widget used to look."),
    MATERIAL_YOU("Material You", "Material You", "Kolory z tapety (Android 12+); na starszych systemach paleta Kropi.", "Colours from your wallpaper (Android 12+); older systems use Kropi's palette.");

    val label: String get() = tr(labelPl, labelEn)
    val hint: String get() = tr(hintPl, hintEn)
}

/**
 * Jeden przycisk dolewania na widgecie. [drink] = null oznacza „napój wybrany na widgecie"
 * (domyślnie woda) — tak działają zwykłe butelki; wpisany napój to stały przycisk,
 * np. „kawa 200", który zapisuje dokładnie to jednym dotknięciem.
 */
data class ButtonSpec(val drink: Drink?, val ml: Int) {
    val isPlain: Boolean get() = drink == null || drink == Drink.WATER

    fun encode(): String = "${drink?.name ?: "-"}:$ml"

    companion object {
        fun decode(raw: String): ButtonSpec? {
            val parts = raw.split(":")
            if (parts.size != 2) return null
            val ml = parts[1].toIntOrNull()?.takeIf { it in MIN_ML..MAX_ML } ?: return null
            val drink = if (parts[0] == "-") null else Drink.entries.firstOrNull { it.name == parts[0] } ?: return null
            return ButtonSpec(drink, ml)
        }

        const val MIN_ML = 10
        const val MAX_ML = 3000
    }
}

/**
 * Ustawienia jednego widgetu na ekranie głównym: cztery przyciski i styl kolorów.
 * Zapisywane jako `STYL|drink:ml,drink:ml,drink:ml,drink:ml`; brak zapisu = domyślne
 * butelki z Ustawień, więc istniejące widgety działają bez konfiguracji.
 */
data class WidgetConfig(val slots: List<ButtonSpec>, val style: WidgetStyle = WidgetStyle.KROPI) {

    fun encode(): String = style.name + "|" + slots.joinToString(",") { it.encode() }

    companion object {
        const val SLOT_COUNT = 4

        fun default(bottlesMl: List<Int>, style: WidgetStyle = WidgetStyle.KROPI) =
            WidgetConfig(normalize(bottlesMl.map { ButtonSpec(null, it) }), style)

        /** Zawsze dokładnie [SLOT_COUNT] przycisków — brakujące uzupełniamy butelkami 250 ml. */
        private fun normalize(slots: List<ButtonSpec>): List<ButtonSpec> =
            (slots.take(SLOT_COUNT) + List((SLOT_COUNT - slots.size).coerceAtLeast(0)) { ButtonSpec(null, 250) })

        fun decode(raw: String?, bottlesMl: List<Int>): WidgetConfig {
            if (raw.isNullOrBlank()) return default(bottlesMl)
            val parts = raw.split("|", limit = 2)
            val style = WidgetStyle.entries.firstOrNull { it.name == parts[0] } ?: WidgetStyle.KROPI
            val slots = parts.getOrNull(1)?.split(",")?.mapNotNull { ButtonSpec.decode(it) }.orEmpty()
            return if (slots.size == SLOT_COUNT) WidgetConfig(slots, style) else default(bottlesMl, style)
        }
    }
}

/**
 * Skąd ekran główny aplikacji bierze przyciski dolewania: ma pokazywać to samo, co główny widget.
 * Najpierw ostatnio zapisany zestaw, potem konfiguracja widgetu leżącego na ekranie (gdy zestaw skasowano
 * albo widget pamięta czasy sprzed zestawów), a bez żadnej — domyślne butelki z Ustawień.
 */
object HomeButtons {
    fun resolve(template: String?, onWidgets: Map<Int, String>, bottlesMl: List<Int>): List<ButtonSpec> {
        // Przy kilku widgetach bez zapisanego zestawu wygrywa ostatnio dodany (najwyższy identyfikator).
        val raw = template ?: onWidgets.maxByOrNull { it.key }?.value
        return WidgetConfig.decode(raw, bottlesMl).slots
    }

    /**
     * Które główne widgety zmienić razem z aplikacją: te, które pokazywały dotąd to samo co ona. Widget z innym,
     * celowo ustawionym zestawem (np. drugi, tylko z kawą) zostaje przy swoim. [onWidgets] = null: bez własnej konfiguracji.
     */
    fun inSync(onWidgets: Map<Int, String?>, shown: List<ButtonSpec>, bottlesMl: List<Int>): Set<Int> =
        onWidgets.filterValues { WidgetConfig.decode(it, bottlesMl).slots == shown }.keys
}

/**
 * Rodzaj widgetu. Każdy ma własny „zapamiętany zestaw": ostatnią konfigurację, jaką ustawiłeś albo jaką miał
 * usunięty widget — nowy widget tego samego rodzaju zaczyna od niej, a nie od zera.
 */
enum class WidgetKind(val key: String, private val receiverSuffix: String) {
    HYDRATION("hydration", "HydrationWidgetReceiver"),
    GLASS("glass", "GlassWidgetReceiver"),
    WEEK("week", "WeekWidgetReceiver");

    companion object {
        fun ofKey(key: String?): WidgetKind? = entries.firstOrNull { it.key == key }
        fun ofProvider(className: String?): WidgetKind? = entries.firstOrNull { className?.endsWith(it.receiverSuffix) == true }
    }
}

/**
 * Które widgety już znamy i jak zapamiętana konfiguracja przechodzi na nowe. Czysta logika, bez Androida.
 * [known] = null oznacza pierwsze uruchomienie tej wersji: widgety, które już leżą na ekranie, uznajemy za
 * znane (zostają przy tym, co mają), a zapamiętany zestaw dostają dopiero te dodane później.
 */
object WidgetAdoption {
    data class Result(val known: Set<Int>, val adopt: Boolean)

    fun decide(known: Set<Int>?, appWidgetId: Int, onScreen: Set<Int>, hasOwnConfig: Boolean, hasTemplate: Boolean): Result {
        if (known == null) return Result(onScreen + appWidgetId, adopt = false)
        if (appWidgetId in known) return Result(known, adopt = false)
        return Result(known + appWidgetId, adopt = !hasOwnConfig && hasTemplate)
    }

    fun encode(ids: Set<Int>): String = ids.sorted().joinToString(",")
    fun decode(raw: String?): Set<Int>? = raw?.split(",")?.mapNotNull { it.toIntOrNull() }?.toSet()
}

/** Zapamiętany ostatnio cofnięty łyk, który widget pozwala przywrócić. */
data class UndoInfo(val ml: Int, val drink: Drink, val atEpochMs: Long) {
    /** Czy „przywróć" jest jeszcze na widgecie (cofnięcie sprzed chwili). */
    fun isFresh(nowMs: Long = System.currentTimeMillis()): Boolean = nowMs - atEpochMs in 0..UNDO_WINDOW_MS

    companion object {
        const val UNDO_WINDOW_MS = 10_000L
    }
}

/** Kiedy następne przewinięcie doby. */
object MidnightSchedule {
    /** Milisekundy do najbliższej północy plus kilka sekund zapasu, żeby już była „nowa" data. */
    fun delayMs(now: java.time.LocalDateTime = java.time.LocalDateTime.now()): Long =
        java.time.Duration.between(now, now.toLocalDate().plusDays(1).atStartOfDay().plusSeconds(5)).toMillis()
}
