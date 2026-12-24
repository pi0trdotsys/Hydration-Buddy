package com.kropi.hydration.update

/**
 * Sprawdzanie nowej wersji, gdy nikt nie otwiera aplikacji: kiedy zapytać GitHuba i kiedy powiadomić.
 * Bez klas Androida, więc testowane na JVM; telefonem jest UpdateNotice z wariantu „github".
 */
object UpdateWatch {
    /** Tło pyta GitHuba najwyżej tak często, choć tik przypomnień zagląda tu co 15 minut. */
    const val CHECK_EVERY_MS = 6L * 60 * 60 * 1000

    /** Po nieudanej próbie (brak sieci, limit zapytań GitHuba) następna najwcześniej po tym czasie. */
    const val RETRY_MS = 60L * 60 * 1000

    enum class Result { SWITCHED_OFF, BLOCKED, FAILED, UP_TO_DATE, IN_APP, ALREADY_SAID, SAID }

    interface Phone {
        val now: Long

        /** Przełącznik na karcie Aktualizacje. */
        val wanted: Boolean

        /** Android pozwala Kropi pokazywać te powiadomienia. */
        val allowed: Boolean

        /** Kropi jest na ekranie. */
        val inUse: Boolean

        /** Ostatnie udane sprawdzenie, także z ekranu; 0 = nigdy. */
        val checkedAt: Long

        /** Ostatnia nieudana próba w tle; 0 = nigdy. */
        var failedAt: Long

        /** Pyta GitHuba i zapamiętuje odpowiedź; brak sieci albo odmowa rzuca wyjątek. */
        fun fetch()

        /** Zapamiętana wersja nowsza od zainstalowanej albo „". */
        fun newer(): String

        /** Wersja, o której użytkownik już wie, albo „". */
        var said: String

        /** false, gdy Android nie pokazał powiadomienia. */
        fun say(version: String): Boolean

        /** Usuwa powiadomienie: nie ma już nic nowszego. */
        fun clear()
    }

    fun check(phone: Phone): Result {
        if (!phone.wanted) return Result.SWITCHED_OFF
        // Po aktualizacji powiadomienie o niej znika także wtedy, gdy nie ma sieci.
        if (phone.newer().isEmpty()) phone.clear()
        if (!phone.allowed) return Result.BLOCKED
        if (!within(phone.now, phone.checkedAt, CHECK_EVERY_MS)) {
            if (within(phone.now, phone.failedAt, RETRY_MS)) return Result.FAILED
            try {
                phone.fetch()
            } catch (e: Exception) {
                phone.failedAt = phone.now
                return Result.FAILED
            }
        }
        val version = phone.newer()
        if (version.isEmpty()) {
            phone.clear()
            return Result.UP_TO_DATE
        }
        if (phone.inUse) return Result.IN_APP
        if (version == phone.said) return Result.ALREADY_SAID
        // Zapamiętujemy dopiero po pokazaniu; inaczej wersja przepada, gdy Android akurat odmówi.
        if (!phone.say(version)) return Result.BLOCKED
        phone.said = version
        return Result.SAID
    }

    /** Przestawiony wstecz zegar nie może wstrzymać sprawdzania, stąd dolna granica. */
    private fun within(now: Long, since: Long, period: Long): Boolean = since > 0 && now - since in 0 until period

    /** Od 22 do 8 powiadomienie przychodzi bez dźwięku. */
    fun quietHour(hour: Int): Boolean = hour >= 22 || hour < 8

    /**
     * Lista zmian do rozwiniętego powiadomienia, najwyżej [max] znaków, bo dłuższy tekst Android ucina w środku
     * słowa. Kończy się całym punktem, a resztę liczy [more]; pełna lista jest zawsze w aplikacji.
     */
    fun summary(notes: List<UpdateLogic.Notes>, max: Int, more: (Int) -> String): String {
        val versions = notes.map { it.version to changes(it.text) }.filter { it.second.isNotEmpty() }
        val points = versions.flatMap { (version, lines) ->
            if (versions.size == 1) lines else listOf("$version\n${lines.first()}") + lines.drop(1)
        }
        for (kept in points.size downTo 1) {
            val left = points.size - kept
            val text = (points.take(kept) + if (left > 0) listOf(more(left)) else emptyList()).joinToString("\n")
            if (text.length <= max) return text
        }
        val first = points.firstOrNull() ?: return ""
        val rest = if (points.size > 1) "\n" + more(points.size - 1) else ""
        return first.take(max - rest.length - 1) + "…" + rest
    }

    /** Same zmiany: bez nagłówków i bez numerów PR-ów i commitów, które dopisuje release-please. */
    private fun changes(notes: String): List<String> = Markdown.parse(notes).mapNotNull { block ->
        when (block) {
            is MdBlock.Bullet -> "• " + plain(block.spans)
            is MdBlock.Paragraph -> plain(block.spans)
            is MdBlock.Quote -> plain(block.spans)
            is MdBlock.Heading, is MdBlock.Code, MdBlock.Rule -> null
        }
    }.distinct()

    private fun plain(spans: List<MdSpan>): String = spans.joinToString("") { it.text }.replace(REFERENCES, "").trim()

    private val REFERENCES = Regex("\\s*\\((#\\d+|[0-9a-f]{7,40})\\)")
}
