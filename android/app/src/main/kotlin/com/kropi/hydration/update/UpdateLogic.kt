package com.kropi.hydration.update

import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/**
 * Czysta logika aktualizacji z GitHuba (bez Androida, testowana na JVM) — ta sama
 * co w UpdateManager/update.ts Szpili: kanałem jest najnowsze wydanie (nie
 * szkic, nie pre-release), a pobieramy wyłącznie APK z wydań tego repozytorium.
 */
object UpdateLogic {
    const val REPO = "pi0trdotsys/Hydration-Buddy"
    const val RELEASES_API = "https://api.github.com/repos/$REPO/releases?per_page=100"
    const val ALLOWED_PREFIX = "https://github.com/$REPO/releases/download/"

    data class Release(
        /** „1.7.0" — tag bez początkowego „v". */
        val version: String,
        val title: String,
        val notes: String,
        val apkUrl: String,
        val apkName: String,
        val size: Long,
        /** Mała litera hex SHA-256 podawany przez GitHuba dla pliku albo „". */
        val sha256: String,
    )

    /** Opis zmian jednej wersji. [date] w postaci „2026-12-24" albo „". */
    data class Notes(val version: String, val date: String, val text: String) {
        /**
         * Opis w jednym języku. Wydania bywają opisane dwa razy: po polsku, a niżej pod nagłówkiem „English" po angielsku.
         * Bez tego nagłówka albo bez treści w szukanym języku zostaje cały opis.
         */
        fun inLanguage(polish: Boolean): Notes {
            val heading = ENGLISH.find(text) ?: return this
            val part = if (polish) text.substring(0, heading.range.first) else text.substring(heading.range.last + 1)
            return if (part.isBlank()) this else copy(text = part.trim())
        }
    }

    private val ENGLISH = Regex("^#{1,6}[ \\t]+English[ \\t]*#*[ \\t]*$", setOf(RegexOption.MULTILINE, RegexOption.IGNORE_CASE))

    /** Repo było już przemianowane (Hydration-Buddy / hydration-buddy), więc porównujemy bez wielkości liter. */
    fun allowedUrl(url: String?): Boolean {
        if (url == null) return false
        val u = url.lowercase(Locale.ROOT)
        return u.startsWith(ALLOWED_PREFIX.lowercase(Locale.ROOT)) && u.endsWith(".apk") && !url.contains("..")
    }

    /** „sha256:abc…" albo „abc…" → hex małymi literami, albo „" gdy brak/nie SHA-256. */
    fun normalizeSha(digest: String?): String {
        var d = digest?.trim()?.lowercase(Locale.ROOT) ?: return ""
        if (d.startsWith("sha256:")) d = d.removePrefix("sha256:")
        return if (Regex("[0-9a-f]{64}").matches(d)) d else ""
    }

    /** Porównanie numeryczne wersji kropkowanych: -1 / 0 / 1 („1.10.0" > „1.9.3"). */
    fun compare(a: String, b: String): Int {
        val pa = a.removePrefix("v").removePrefix("V").split(".")
        val pb = b.removePrefix("v").removePrefix("V").split(".")
        for (i in 0 until maxOf(pa.size, pb.size)) {
            val x = pa.getOrNull(i)?.trim()?.toIntOrNull() ?: 0
            val y = pb.getOrNull(i)?.trim()?.toIntOrNull() ?: 0
            if (x != y) return if (x > y) 1 else -1
        }
        return 0
    }

    /** Wersja opublikowanego wydania albo null (szkic, pre-release, dziwny tag). */
    private fun versionOf(r: JSONObject?): String? {
        if (r == null || r.optBoolean("draft") || r.optBoolean("prerelease")) return null
        val version = r.optString("tag_name", "").removePrefix("v").removePrefix("V")
        return version.takeIf { Regex("\\d+(\\.\\d+)*").matches(it) }
    }

    /** Najnowsze wydanie, które da się zainstalować. */
    fun newest(releases: JSONArray): Release? =
        releases.objects().mapNotNull(::parseRelease).maxWithOrNull { a, b -> compare(a.version, b.version) }

    /** Opisy wszystkich opublikowanych wersji, od najnowszej — także tych bez APK, bo ich zmiany są w następnych. */
    fun notes(releases: JSONArray): List<Notes> = releases.objects().mapNotNull { r ->
        versionOf(r)?.let { version ->
            Notes(version, r.optString("published_at").take(10), withoutVersionHeading(r.optString("body"), version))
        }
    }.sortedWith { a, b -> compare(b.version, a.version) }

    /** Wersje nowsze niż [after], do [upTo] włącznie: wszystko, czego użytkownik jeszcze nie widział. */
    fun between(notes: List<Notes>, after: String, upTo: String): List<Notes> =
        notes.filter { compare(it.version, after) > 0 && compare(it.version, upTo) <= 0 }

    /** Opisy jako jeden dokument, przy kilku wersjach każda pod własnym nagłówkiem. Nic nie jest skracane. */
    fun document(notes: List<Notes>): String = notes.singleOrNull()?.text ?: notes.joinToString("\n\n") { n ->
        "# ${n.version}" + (if (n.date.isEmpty()) "" else " (${n.date})") + "\n\n" + n.text
    }

    /** Zapis listy opisów na telefonie, żeby „Co nowego" działało bez sieci. */
    fun encode(notes: List<Notes>): String =
        JSONArray(notes.map { JSONArray(listOf(it.version, it.date, it.text)) }).toString()

    fun decode(saved: String): List<Notes> = runCatching {
        val all = JSONArray(saved)
        List(all.length()) { i -> all.getJSONArray(i).let { Notes(it.getString(0), it.getString(1), it.getString(2)) } }
    }.getOrDefault(emptyList())

    /** release-please zaczyna opis nagłówkiem z numerem wersji, który ekran i tak pokazuje. */
    private fun withoutVersionHeading(body: String, version: String): String =
        body.trim().replaceFirst(Regex("^#{1,6}\\s+\\[?v?${Regex.escape(version)}\\b.*"), "").trim()

    private fun JSONArray.objects(): List<JSONObject> = (0 until length()).mapNotNull { optJSONObject(it) }

    /** Wydanie jako aktualizacja albo null (szkic, pre-release, dziwny tag, brak dozwolonego APK). */
    fun parseRelease(r: JSONObject?): Release? {
        val version = versionOf(r) ?: return null
        val assets = r?.optJSONArray("assets") ?: return null
        for (i in 0 until assets.length()) {
            val a = assets.optJSONObject(i) ?: continue
            val url = a.optString("browser_download_url")
            if (!allowedUrl(url)) continue
            return Release(
                version = version,
                title = r.optString("name").ifBlank { "Kropi $version" },
                notes = r.optString("body"),
                apkUrl = url,
                apkName = a.optString("name", "kropi.apk"),
                size = a.optLong("size", 0L),
                sha256 = normalizeSha(a.optString("digest", "")),
            )
        }
        return null
    }
}
