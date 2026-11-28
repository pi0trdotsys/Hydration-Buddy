package com.kropi.hydration.update

/** Fragment tekstu z formatowaniem wbudowanym: pogrubienie, kursywa, kod, odnośnik. */
data class MdSpan(
    val text: String,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val code: Boolean = false,
    /** Adres odnośnika; tylko https, inne są wyświetlane jako zwykły tekst. */
    val link: String? = null,
)

/** Blok dokumentu. */
sealed interface MdBlock {
    data class Heading(val level: Int, val spans: List<MdSpan>) : MdBlock
    data class Paragraph(val spans: List<MdSpan>) : MdBlock
    /** [marker] to „•" albo numer („1."), [depth] — poziom wcięcia listy (0, 1, …). */
    data class Bullet(val marker: String, val spans: List<MdSpan>, val depth: Int = 0) : MdBlock
    data class Quote(val spans: List<MdSpan>) : MdBlock
    data class Code(val lines: List<String>) : MdBlock
    data object Rule : MdBlock
}

/**
 * Mały parser tego podzbioru Markdownu, którego używają opisy wydań na GitHubie: nagłówki, listy (także
 * numerowane i zagnieżdżone), pogrubienie, kursywa, `kod`, odnośniki, cytaty, bloki kodu i linie poziome.
 * Bez zależności od Androida, żeby dało się go przetestować na JVM. Treść jest nieufna (opis wydania pochodzi
 * z sieci), więc parser niczego nie wykonuje, a odnośniki przepuszcza tylko po https.
 */
object Markdown {

    fun parse(source: String): List<MdBlock> {
        val blocks = mutableListOf<MdBlock>()
        val paragraph = StringBuilder()
        var inCode = false
        val code = mutableListOf<String>()
        var inComment = false

        fun flushParagraph() {
            if (paragraph.isNotBlank()) blocks += MdBlock.Paragraph(inline(paragraph.toString().trim()))
            paragraph.clear()
        }

        for (raw in source.replace("\r\n", "\n").replace('\r', '\n').split("\n")) {
            var line = raw.trimEnd()

            if (inComment) {
                if ("-->" in line) { inComment = false; line = line.substringAfter("-->") } else continue
            }
            while ("<!--" in line) {
                val before = line.substringBefore("<!--")
                val rest = line.substringAfter("<!--")
                if ("-->" in rest) line = before + rest.substringAfter("-->")
                else { line = before; inComment = true; break }
            }

            if (line.trimStart().startsWith("```")) {
                if (inCode) { blocks += MdBlock.Code(code.toList()); code.clear(); inCode = false }
                else { flushParagraph(); inCode = true }
                continue
            }
            if (inCode) { code += raw; continue }

            val trimmed = line.trim()
            if (trimmed.isEmpty()) { flushParagraph(); continue }

            val heading = HEADING.matchEntire(trimmed)
            if (heading != null) {
                flushParagraph()
                blocks += MdBlock.Heading(heading.groupValues[1].length, inline(heading.groupValues[2].trim().trimEnd('#').trim()))
                continue
            }
            if (RULE.matches(trimmed)) { flushParagraph(); blocks += MdBlock.Rule; continue }
            if (trimmed.startsWith(">")) {
                flushParagraph()
                blocks += MdBlock.Quote(inline(trimmed.removePrefix(">").trim()))
                continue
            }

            val indent = line.length - line.trimStart().length
            val bullet = BULLET.matchEntire(trimmed)
            val numbered = NUMBERED.matchEntire(trimmed)
            if (bullet != null || numbered != null) {
                flushParagraph()
                val depth = (indent / 2).coerceAtMost(3)
                if (bullet != null) blocks += MdBlock.Bullet("•", inline(bullet.groupValues[1]), depth)
                else blocks += MdBlock.Bullet(numbered!!.groupValues[1] + ".", inline(numbered.groupValues[2]), depth)
                continue
            }

            // Wcięta kontynuacja punktu listy dokleja się do niego, zamiast tworzyć nowy akapit.
            val last = blocks.lastOrNull()
            if (indent >= 2 && paragraph.isEmpty() && last is MdBlock.Bullet) {
                blocks[blocks.lastIndex] = last.copy(spans = last.spans + MdSpan(" ") + inline(trimmed))
                continue
            }
            if (paragraph.isNotEmpty()) paragraph.append(' ')
            paragraph.append(trimmed)
        }
        if (inCode && code.isNotEmpty()) blocks += MdBlock.Code(code.toList())
        flushParagraph()
        return blocks
    }

    /** Tylko tekst, bez znaczników — do opisów dla czytnika ekranu i do skracania. */
    fun plain(blocks: List<MdBlock>): String = blocks.joinToString("\n") { b ->
        when (b) {
            is MdBlock.Heading -> b.spans.joinToString("") { it.text }
            is MdBlock.Paragraph -> b.spans.joinToString("") { it.text }
            is MdBlock.Bullet -> b.marker + " " + b.spans.joinToString("") { it.text }
            is MdBlock.Quote -> b.spans.joinToString("") { it.text }
            is MdBlock.Code -> b.lines.joinToString("\n")
            MdBlock.Rule -> "—"
        }
    }

    // --- formatowanie wbudowane ---

    fun inline(text: String): List<MdSpan> {
        val out = mutableListOf<MdSpan>()
        val buf = StringBuilder()
        fun flush(bold: Boolean, italic: Boolean) {
            if (buf.isNotEmpty()) { out += MdSpan(buf.toString(), bold = bold, italic = italic); buf.clear() }
        }
        parseInline(text, bold = false, italic = false, out = out, buf = buf, flush = ::flush)
        flush(false, false)
        return merge(out)
    }

    private fun parseInline(
        s: String, bold: Boolean, italic: Boolean, out: MutableList<MdSpan>, buf: StringBuilder,
        flush: (Boolean, Boolean) -> Unit,
    ) {
        var i = 0
        while (i < s.length) {
            val c = s[i]
            when {
                c == '\\' && i + 1 < s.length && s[i + 1] in ESCAPABLE -> { buf.append(s[i + 1]); i += 2 }
                c == '`' -> {
                    val end = s.indexOf('`', i + 1)
                    if (end > i) {
                        flush(bold, italic)
                        out += MdSpan(s.substring(i + 1, end), bold = bold, italic = italic, code = true)
                        i = end + 1
                    } else { buf.append(c); i++ }
                }
                (s.startsWith("**", i) || s.startsWith("__", i)) -> {
                    val marker = s.substring(i, i + 2)
                    val end = s.indexOf(marker, i + 2)
                    if (end > i + 2) {
                        flush(bold, italic)
                        val inner = mutableListOf<MdSpan>()
                        val innerBuf = StringBuilder()
                        parseInline(s.substring(i + 2, end), true, italic, inner, innerBuf) { b, it ->
                            if (innerBuf.isNotEmpty()) { inner += MdSpan(innerBuf.toString(), bold = b, italic = it); innerBuf.clear() }
                        }
                        if (innerBuf.isNotEmpty()) inner += MdSpan(innerBuf.toString(), bold = true, italic = italic)
                        out += inner
                        i = end + 2
                    } else { buf.append(c); i++ }
                }
                (c == '*' || (c == '_' && isWordBoundary(s, i))) && i + 1 < s.length && !s[i + 1].isWhitespace() -> {
                    val end = findClosing(s, c, i + 1)
                    if (end > i + 1) {
                        flush(bold, italic)
                        val inner = mutableListOf<MdSpan>()
                        val innerBuf = StringBuilder()
                        parseInline(s.substring(i + 1, end), bold, true, inner, innerBuf) { b, it ->
                            if (innerBuf.isNotEmpty()) { inner += MdSpan(innerBuf.toString(), bold = b, italic = it); innerBuf.clear() }
                        }
                        if (innerBuf.isNotEmpty()) inner += MdSpan(innerBuf.toString(), bold = bold, italic = true)
                        out += inner
                        i = end + 1
                    } else { buf.append(c); i++ }
                }
                c == '[' -> {
                    val close = s.indexOf(']', i + 1)
                    if (close > i && close + 1 < s.length && s[close + 1] == '(') {
                        val urlEnd = s.indexOf(')', close + 2)
                        if (urlEnd > close) {
                            val label = s.substring(i + 1, close)
                            val url = s.substring(close + 2, urlEnd).trim()
                            flush(bold, italic)
                            out += MdSpan(label, bold = bold, italic = italic, link = url.takeIf { safeLink(it) })
                            i = urlEnd + 1
                            continue
                        }
                    }
                    buf.append(c); i++
                }
                else -> { buf.append(c); i++ }
            }
        }
    }

    private fun isWordBoundary(s: String, i: Int) = i == 0 || !s[i - 1].isLetterOrDigit()

    private fun findClosing(s: String, ch: Char, from: Int): Int {
        var j = from
        while (j < s.length) {
            if (s[j] == ch && !s[j - 1].isWhitespace() && (ch == '*' || j + 1 == s.length || !s[j + 1].isLetterOrDigit())) return j
            j++
        }
        return -1
    }

    /** Odnośnik wolno otworzyć tylko, jeśli to https (opis wydania pochodzi z sieci). */
    fun safeLink(url: String): Boolean = url.startsWith("https://") && !url.contains(' ')

    private fun merge(spans: List<MdSpan>): List<MdSpan> {
        val out = mutableListOf<MdSpan>()
        for (sp in spans) {
            val last = out.lastOrNull()
            if (last != null && last.bold == sp.bold && last.italic == sp.italic && last.code == sp.code && last.link == sp.link) {
                out[out.lastIndex] = last.copy(text = last.text + sp.text)
            } else out += sp
        }
        return out.filter { it.text.isNotEmpty() }
    }

    private val HEADING = Regex("^(#{1,6})\\s+(.*)$")
    private val RULE = Regex("^(-{3,}|\\*{3,}|_{3,})$")
    private val BULLET = Regex("^[-*+•]\\s+(.*)$")
    private val NUMBERED = Regex("^(\\d{1,3})[.)]\\s+(.*)$")
    private const val ESCAPABLE = "\\`*_{}[]()#+-.!>|"
}
