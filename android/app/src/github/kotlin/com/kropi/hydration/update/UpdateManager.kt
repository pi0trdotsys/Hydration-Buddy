package com.kropi.hydration.update

import com.kropi.hydration.R
import com.kropi.hydration.ui.MainActivity
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import org.json.JSONArray
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Aktualizacje z poziomu aplikacji (jak w Szpili): najnowsze wydanie GitHuba to kanał,
 * APK ląduje w cache, przechodzi kontrolę (SHA-256 z GitHuba, nazwa pakietu, nowszy
 * versionCode, ten sam podpis) i dopiero wtedy trafia do systemowego instalatora.
 * Wszystko blokujące — wołać z wątku w tle.
 *
 * Wymaga INTERNET (tylko do GitHuba) i REQUEST_INSTALL_PACKAGES.
 */
object UpdateManager {
    private const val PREFS = "kropi_update"
    private const val KEY_CHECKED = "checked_at"
    private const val KEY_FOUND = "found"
    private const val KEY_NOTIFIED = "notified"
    private const val KEY_FAILED = "failed_at"
    private const val KEY_NOTICES_OFF = "notices_off"
    private const val KEY_ALL_NOTES = "all_notes"
    private const val KEY_SEEN = "seen_version"

    /** Dziś lista wszystkich wydań z opisami ma ok. 100 kB, więc to granica na wypadek błędnej odpowiedzi. */
    private const val MAX_LIST_BYTES = 8 * 1024 * 1024

    private fun prefs(c: Context): SharedPreferences = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Ostatnio sprawdzone wydanie, jeśli nowsze niż zainstalowane — do pokazania bez sieci. */
    fun hint(c: Context): String {
        val found = prefs(c).getString(KEY_FOUND, "").orEmpty()
        return if (found.isNotEmpty() && UpdateLogic.compare(found, installedVersionName(c)) > 0) found else ""
    }

    fun lastCheckedMs(c: Context): Long = prefs(c).getLong(KEY_CHECKED, 0L)

    fun installedVersionName(c: Context): String =
        runCatching { c.packageManager.getPackageInfo(c.packageName, 0).versionName }.getOrNull().orEmpty()

    private fun codeOf(pi: PackageInfo): Long =
        if (Build.VERSION.SDK_INT >= 28) pi.longVersionCode else @Suppress("DEPRECATION") pi.versionCode.toLong()

    private fun installedVersionCode(c: Context): Long = codeOf(c.packageManager.getPackageInfo(c.packageName, 0))

    /**
     * Pyta GitHuba o wydania. Błąd sieci albo HTTP rzuca wyjątek, żeby UI mogło
     * odróżnić „jesteś na bieżąco" od „nie udało się sprawdzić".
     */
    private fun fetchReleases(): JSONArray {
        val con = URL(UpdateLogic.RELEASES_API).openConnection() as HttpURLConnection
        try {
            con.connectTimeout = 10_000
            con.readTimeout = 10_000
            con.setRequestProperty("Accept", "application/vnd.github+json")
            if (con.responseCode != 200) throw IOException("HTTP ${con.responseCode}")
            val buf = ByteArrayOutputStream()
            con.inputStream.use { input ->
                val chunk = ByteArray(8192)
                while (true) {
                    val n = input.read(chunk)
                    if (n <= 0) break
                    buf.write(chunk, 0, n)
                    if (buf.size() > MAX_LIST_BYTES) throw IOException("Release list too long")
                }
            }
            return JSONArray(buf.toString("UTF-8"))
        } finally {
            con.disconnect()
        }
    }

    /**
     * Ręczne sprawdzenie: wydanie nowsze od zainstalowanego albo null (na bieżąco). Błąd sieci rzuca wyjątek.
     * Opis wydania obejmuje zmiany ze wszystkich pominiętych wersji.
     */
    fun checkNow(c: Context): UpdateLogic.Release? {
        val releases = fetchReleases()
        val installed = installedVersionName(c)
        val notes = UpdateLogic.notes(releases)
        val newer = UpdateLogic.newest(releases)?.takeIf { UpdateLogic.compare(it.version, installed) > 0 }
        // Opisy zapamiętujemy zawsze: nowszych wersji, żeby pokazać je po aktualizacji, a obecnej, żeby „Co nowego"
        // było dostępne bez sieci.
        prefs(c).edit()
            .putLong(KEY_CHECKED, System.currentTimeMillis())
            .putString(KEY_FOUND, newer?.version.orEmpty())
            .putString(KEY_ALL_NOTES, UpdateLogic.encode(notes))
            .apply()
        return newer?.copy(notes = UpdateLogic.document(UpdateLogic.between(inAppLanguage(c, notes), after = installed, upTo = newer.version)))
    }

    /** Na telefonie leżą całe opisy, więc po zmianie języka aplikacji od razu widać drugi. */
    private fun savedNotes(c: Context): List<UpdateLogic.Notes> =
        inAppLanguage(c, UpdateLogic.decode(prefs(c).getString(KEY_ALL_NOTES, "").orEmpty()))

    private fun inAppLanguage(c: Context, notes: List<UpdateLogic.Notes>): List<UpdateLogic.Notes> =
        c.resources.getBoolean(R.bool.notes_in_polish).let { polish -> notes.map { it.inLanguage(polish) } }

    /** Opis zainstalowanej wersji, jeśli kiedykolwiek go widzieliśmy. */
    fun notesForInstalled(c: Context): String? {
        val installed = installedVersionName(c)
        return savedNotes(c).firstOrNull { UpdateLogic.compare(it.version, installed) == 0 }?.text?.ifBlank { null }
    }

    /**
     * „Co nowego" po aktualizacji: gdy zainstalowana wersja różni się od tej, którą aplikacja widziała ostatnio,
     * zwraca opis wszystkich wersji od tamtej pory i oznacza zainstalowaną jako widzianą. Gdy opisu nie ma jeszcze
     * na telefonie, pobiera go, a bez sieci spróbuje przy następnym otwarciu. Świeża instalacja niczego nie pokazuje.
     */
    fun pendingWhatsNew(c: Context): Pair<String, String>? {
        val p = prefs(c)
        val installed = installedVersionName(c)
        val seen = p.getString(KEY_SEEN, "").orEmpty()
        if (seen == installed) return null
        if (hint(c).isEmpty()) UpdateNotice.clear(c) // właśnie zainstalowana wersja nie jest już nowością
        val known = seen.isEmpty() || savedNotes(c).any { UpdateLogic.compare(it.version, installed) == 0 }
        if (!known && runCatching { checkNow(c) }.isFailure) return null
        p.edit().putString(KEY_SEEN, installed).apply()
        if (seen.isEmpty()) return null
        val notes = UpdateLogic.document(UpdateLogic.between(savedNotes(c), after = seen, upTo = installed))
        return if (notes.isBlank()) null else installed to notes
    }

    /** Opis zmian w czekającej wersji (i w pominiętych), zapamiętany przy ostatnim sprawdzeniu — do pokazania bez sieci. */
    fun notesForWaiting(c: Context): String? {
        val waiting = hint(c)
        return if (waiting.isEmpty()) null else UpdateLogic.document(changesUpTo(c, waiting)).ifBlank { null }
    }

    private fun changesUpTo(c: Context, version: String): List<UpdateLogic.Notes> =
        UpdateLogic.between(savedNotes(c), after = installedVersionName(c), upTo = version)

    /** Sprawdzenie w tle przy każdym tiku przypomnień; reguły (jak często, kiedy powiadomić) są w [UpdateWatch]. */
    fun backgroundCheck(c: Context): UpdateWatch.Result = UpdateWatch.check(object : UpdateWatch.Phone {
        private val p = prefs(c)
        override val now = System.currentTimeMillis()
        override val wanted get() = noticesOn(c)
        override val allowed get() = UpdateNotice.allowed(c)
        override val inUse get() = MainActivity.onScreen
        override val checkedAt get() = lastCheckedMs(c)
        override var failedAt: Long
            get() = p.getLong(KEY_FAILED, 0L)
            set(value) = p.edit().putLong(KEY_FAILED, value).apply()
        override var said: String
            get() = p.getString(KEY_NOTIFIED, "").orEmpty()
            set(value) = p.edit().putString(KEY_NOTIFIED, value).apply()

        override fun fetch() {
            checkNow(c)
        }

        override fun newer() = hint(c)
        override fun say(version: String) = UpdateNotice.show(c, version, changesUpTo(c, version))
        override fun clear() = UpdateNotice.clear(c)
    })

    /** Użytkownik zobaczył tę wersję w aplikacji, więc powiadomienie o niej jest już zbędne. */
    fun markKnown(c: Context, version: String) {
        prefs(c).edit().putString(KEY_NOTIFIED, version).apply()
        UpdateNotice.clear(c)
    }

    /** Przełącznik sprawdzania w tle z powiadomieniem, domyślnie włączony. */
    fun noticesOn(c: Context): Boolean = !prefs(c).getBoolean(KEY_NOTICES_OFF, false)

    fun setNotices(c: Context, on: Boolean) {
        prefs(c).edit().putBoolean(KEY_NOTICES_OFF, !on).apply()
        if (!on) UpdateNotice.clear(c)
    }

    /** Android nie pozwala pokazać powiadomienia o nowej wersji. */
    fun noticesBlocked(c: Context): Boolean = !UpdateNotice.allowed(c)

    private fun updatesDir(c: Context): File = File(c.cacheDir, "updates").also { it.mkdirs() }

    /** Pobiera do cache/updates/kropi-update.apk (starsze pobrania znikają). */
    fun download(c: Context, release: UpdateLogic.Release, onProgress: (received: Long, total: Long) -> Unit): File {
        require(UpdateLogic.allowedUrl(release.apkUrl)) { "Not a Kropi release APK" }
        updatesDir(c).listFiles()?.forEach { it.delete() }
        val out = File(updatesDir(c), "kropi-update.apk")
        val conn = URL(release.apkUrl).openConnection() as HttpURLConnection
        try {
            conn.instanceFollowRedirects = true // GitHub przekierowuje do swojego magazynu (https → https)
            conn.connectTimeout = 15_000
            conn.readTimeout = 30_000
            conn.setRequestProperty("Accept", "application/octet-stream")
            check(conn.responseCode == 200) { "HTTP ${conn.responseCode}" }
            val total = conn.contentLengthLong
            conn.inputStream.use { input ->
                out.outputStream().use { os ->
                    val buf = ByteArray(64 * 1024)
                    var received = 0L
                    var lastReport = 0L
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        os.write(buf, 0, n)
                        received += n
                        if (received - lastReport >= 256 * 1024) {
                            lastReport = received
                            onProgress(received, total)
                        }
                    }
                    onProgress(received, total)
                }
            }
        } finally {
            conn.disconnect()
        }
        return out
    }

    private fun sha256(f: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        f.inputStream().use { input ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n <= 0) break
                md.update(buf, 0, n)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    /** null, gdy APK można zainstalować; inaczej krótki powód po polsku. */
    fun verify(c: Context, apk: File, expectedSha: String): String? = try {
        val want = UpdateLogic.normalizeSha(expectedSha)
        val pm = c.packageManager
        // GET_SIGNING_CERTIFICATES jest od API 28; wcześniej podpisy siedzą w GET_SIGNATURES.
        val flags = if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else @Suppress("DEPRECATION") PackageManager.GET_SIGNATURES
        val archive = pm.getPackageArchiveInfo(apk.absolutePath, flags)
        when {
            want.isNotEmpty() && want != sha256(apk) -> c.getString(R.string.update_err_checksum)
            archive == null -> c.getString(R.string.update_err_not_app)
            archive.packageName != c.packageName -> c.getString(R.string.update_err_other_app)
            codeOf(archive) <= installedVersionCode(c) -> c.getString(R.string.update_err_same_version)
            else -> {
                val installed = pm.getPackageInfo(c.packageName, flags)
                val a = signers(archive)
                if (a.isEmpty() || signers(installed) != a) c.getString(R.string.update_err_signature) else null
            }
        }
    } catch (e: Exception) {
        c.getString(R.string.update_err_verify, e.message ?: "")
    }

    private fun signers(pi: PackageInfo): Set<String> {
        val sigs = if (Build.VERSION.SDK_INT >= 28) {
            val info = pi.signingInfo ?: return emptySet()
            if (info.hasMultipleSigners()) info.apkContentsSigners else info.signingCertificateHistory
        } else {
            @Suppress("DEPRECATION") pi.signatures
        }
        return sigs?.map { it.toByteArray().contentToString() }?.toSet().orEmpty()
    }

    fun canInstall(c: Context): Boolean =
        Build.VERSION.SDK_INT < 26 || c.packageManager.canRequestPackageInstalls()

    /** Systemowy ekran „Instaluj nieznane aplikacje" dla Kropi. */
    fun openInstallPermission(c: Context) {
        c.startActivity(
            Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${c.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    /** Oddaje pobrany APK systemowemu instalatorowi (sam poprosi użytkownika o potwierdzenie). */
    fun install(c: Context, apk: File) {
        val uri = FileProvider.getUriForFile(c, "${c.packageName}.fileprovider", apk)
        c.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}
