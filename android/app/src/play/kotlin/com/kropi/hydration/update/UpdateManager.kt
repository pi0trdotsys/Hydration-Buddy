package com.kropi.hydration.update

import android.content.Context
import java.io.File

/**
 * Wariant „play": aktualizacjami zajmuje się Google Play, więc tu nie ma ani sieci,
 * ani pobierania APK, ani instalatora. Ta sama powierzchnia API co w wariancie „github"
 * (src/github/.../UpdateManager.kt), żeby reszta aplikacji kompilowała się bez zmian —
 * karta aktualizacji i tak jest w tym wariancie ukryta (BuildConfig.UPDATER_ENABLED).
 */
object UpdateManager {
    fun hint(c: Context): String = ""

    fun lastCheckedMs(c: Context): Long = Long.MAX_VALUE

    fun installedVersionName(c: Context): String =
        runCatching { c.packageManager.getPackageInfo(c.packageName, 0).versionName }.getOrNull().orEmpty()

    fun checkNow(c: Context): UpdateLogic.Release? = null

    fun notesForInstalled(c: Context): String? = null

    fun pendingWhatsNew(c: Context): Pair<String, String>? = null

    fun notesForWaiting(c: Context): String? = null

    fun backgroundCheck(c: Context): UpdateWatch.Result = UpdateWatch.Result.SWITCHED_OFF

    fun markKnown(c: Context, version: String) = Unit

    fun noticesOn(c: Context): Boolean = false

    fun setNotices(c: Context, on: Boolean) = Unit

    fun noticesBlocked(c: Context): Boolean = false

    fun download(c: Context, release: UpdateLogic.Release, onProgress: (received: Long, total: Long) -> Unit): File =
        throw UnsupportedOperationException("Updates are handled by Google Play")

    fun verify(c: Context, apk: File, expectedSha: String): String? = "Updates are handled by Google Play"

    fun canInstall(c: Context): Boolean = false

    fun openInstallPermission(c: Context) = Unit

    fun install(c: Context, apk: File) = Unit
}
