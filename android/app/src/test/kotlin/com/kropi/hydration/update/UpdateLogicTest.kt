package com.kropi.hydration.update

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateLogicTest {
    private val sha = "a".repeat(64)

    private fun release(tag: String = "v1.7.0", draft: Boolean = false, pre: Boolean = false, url: String =
        "https://github.com/pi0trdotsys/Hydration-Buddy/releases/download/v1.7.0/kropi-hydration-v1.7.0.apk") =
        JSONObject(
            """{"tag_name":"$tag","name":"Kropi 1.7.0","body":"notes","draft":$draft,"prerelease":$pre,
               "assets":[{"name":"kropi-hydration-v1.7.0.apk","browser_download_url":"$url","size":7000000,"digest":"sha256:$sha"}]}""",
        )

    @Test
    fun parsesLatestRelease() {
        val r = UpdateLogic.parseRelease(release())
        assertNotNull(r)
        assertEquals("1.7.0", r!!.version)
        assertEquals(sha, r.sha256)
        assertEquals(7_000_000L, r.size)
    }

    @Test
    fun skipsDraftsPreReleasesAndOddTags() {
        assertNull(UpdateLogic.parseRelease(release(draft = true)))
        assertNull(UpdateLogic.parseRelease(release(pre = true)))
        assertNull(UpdateLogic.parseRelease(release(tag = "nightly")))
        assertNull(UpdateLogic.parseRelease(null))
    }

    private fun published(version: String, notes: String, apk: Boolean = true, pre: Boolean = false) = JSONObject()
        .put("tag_name", "v$version").put("name", "Kropi $version").put("body", notes).put("prerelease", pre)
        .put("published_at", "2026-12-${version.substringAfterLast('.').padStart(2, '0')}T10:00:00Z")
        .put("assets", JSONArray().apply {
            if (apk) put(JSONObject().put("browser_download_url", "https://github.com/pi0trdotsys/Hydration-Buddy/releases/download/v$version/kropi.apk"))
        })

    private val releases = JSONArray(
        listOf(
            published("1.18.4", "- wersja testowa", pre = true),
            published("1.18.2", "## [1.18.2](https://github.com/x/compare/v1.18.1...v1.18.2) (2026-12-02)\n\n### Bug Fixes\n\n* druga poprawka"),
            published("1.18.10", "- najnowsza zmiana", apk = false),
            published("1.18.3", "- trzecia poprawka"),
            published("1.18.1", "- pierwsza poprawka", apk = false),
            published("1.18.0", "- stara zmiana"),
        ),
    )

    @Test
    fun offersTheNewestVersionThatHasAnApk() {
        assertEquals("1.18.3", UpdateLogic.newest(releases)!!.version)
        assertNull(UpdateLogic.newest(JSONArray()))
    }

    @Test
    fun listsChangesOfEverySkippedVersion() {
        val skipped = UpdateLogic.between(UpdateLogic.notes(releases), after = "1.18.0", upTo = "1.18.3")
        assertEquals(
            """
            # 1.18.3 (2026-12-03)

            - trzecia poprawka

            # 1.18.2 (2026-12-02)

            ### Bug Fixes

            * druga poprawka

            # 1.18.1 (2026-12-01)

            - pierwsza poprawka
            """.trimIndent(),
            UpdateLogic.document(skipped),
        )
    }

    @Test
    fun aSingleVersionNeedsNoHeading() {
        val one = UpdateLogic.between(UpdateLogic.notes(releases), after = "1.18.2", upTo = "1.18.3")
        assertEquals("- trzecia poprawka", UpdateLogic.document(one))
        assertEquals("", UpdateLogic.document(emptyList()))
    }

    @Test
    fun notesWrittenInTwoLanguagesAreShownInOne() {
        val both = UpdateLogic.Notes("1.20.0", "", "### Nowości\r\n\r\n- Zmiana\r\n\r\n### English\r\n\r\n- Change\r\n- Another")
        assertEquals("### Nowości\r\n\r\n- Zmiana", both.inLanguage(polish = true).text)
        assertEquals("- Change\r\n- Another", both.inLanguage(polish = false).text)
        val one = UpdateLogic.Notes("1.20.0", "", "### Bug Fixes\n\n* open in the English mode")
        assertEquals(one, one.inLanguage(polish = true))
        val onlyEnglish = UpdateLogic.Notes("1.20.0", "", "### English\n- Change")
        assertEquals(onlyEnglish, onlyEnglish.inLanguage(polish = true))
    }

    @Test
    fun savedNotesReadBackTheSame() {
        val notes = UpdateLogic.notes(releases)
        assertEquals(listOf("1.18.10", "1.18.3", "1.18.2", "1.18.1", "1.18.0"), notes.map { it.version })
        assertEquals(notes, UpdateLogic.decode(UpdateLogic.encode(notes)))
        assertEquals(emptyList<UpdateLogic.Notes>(), UpdateLogic.decode(""))
    }

    @Test
    fun onlyAcceptsApksFromThisRepoCaseInsensitively() {
        assertTrue(UpdateLogic.allowedUrl("https://github.com/pi0trdotsys/hydration-buddy/releases/download/v1/a.apk"))
        assertFalse(UpdateLogic.allowedUrl("https://github.com/someone/else/releases/download/v1/a.apk"))
        assertFalse(UpdateLogic.allowedUrl("https://github.com/pi0trdotsys/Hydration-Buddy/releases/download/v1/a.zip"))
        assertFalse(UpdateLogic.allowedUrl("https://github.com/pi0trdotsys/Hydration-Buddy/releases/download/../x.apk"))
        assertNull(UpdateLogic.parseRelease(release(url = "https://evil.example/kropi.apk")))
    }

    @Test
    fun comparesVersionsNumerically() {
        assertEquals(1, UpdateLogic.compare("1.10.0", "1.9.3"))
        assertEquals(0, UpdateLogic.compare("v1.7", "1.7.0"))
        assertEquals(-1, UpdateLogic.compare("1.6.0", "1.7.0"))
    }

    @Test
    fun normalizesDigests() {
        assertEquals(sha, UpdateLogic.normalizeSha("sha256:${sha.uppercase()}"))
        assertEquals("", UpdateLogic.normalizeSha("sha1:abc"))
        assertEquals("", UpdateLogic.normalizeSha(null))
    }
}
