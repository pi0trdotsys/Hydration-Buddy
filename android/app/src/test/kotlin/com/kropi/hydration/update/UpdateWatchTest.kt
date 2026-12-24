package com.kropi.hydration.update

import com.kropi.hydration.update.UpdateLogic.Notes
import com.kropi.hydration.update.UpdateWatch.Result
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class UpdateWatchTest {
    private class FakePhone(var released: String = "1.20.0") : UpdateWatch.Phone {
        override var now = 1_000_000_000_000L
        override var wanted = true
        override var allowed = true
        override var inUse = false
        override var checkedAt = 0L
        override var failedAt = 0L
        override var said = ""
        var problem: Exception? = null
        var known = ""
        var fetches = 0
        val shown = mutableListOf<String>()
        var onScreen: String? = null

        override fun fetch() {
            fetches++
            problem?.let { throw it }
            checkedAt = now
            known = released
        }

        override fun newer() = known
        override fun say(version: String): Boolean {
            shown += version
            onScreen = version
            return true
        }

        override fun clear() { onScreen = null }
    }

    private fun FakePhone.later(ms: Long): Result { now += ms; return UpdateWatch.check(this) }

    private val tick = 15L * 60 * 1000
    private val hour = 60L * 60 * 1000

    @Test
    fun saysOncePerVersion() {
        val phone = FakePhone()
        assertEquals(Result.SAID, UpdateWatch.check(phone))
        assertEquals(Result.ALREADY_SAID, phone.later(tick))
        assertEquals(Result.ALREADY_SAID, phone.later(24 * hour))
        phone.released = "1.21.0"
        assertEquals(Result.SAID, phone.later(24 * hour))
        assertEquals(listOf("1.20.0", "1.21.0"), phone.shown)
    }

    @Test
    fun asksGitHubAtMostEverySixHours() {
        val phone = FakePhone(released = "")
        repeat(24 * 4) { assertEquals(Result.UP_TO_DATE, phone.later(tick)) }
        assertEquals(4, phone.fetches)
    }

    @Test
    fun aClockSetBackDoesNotStopTheChecks() {
        val phone = FakePhone(released = "")
        UpdateWatch.check(phone)
        phone.later(-48 * hour)
        assertEquals(2, phone.fetches)
    }

    /** Brak sieci i limit GitHuba (HTTP 403 albo 429) wyglądają tak samo: wyjątek z pobierania. */
    @Test
    fun afterAFailureWaitsAnHourAndTriesAgain() {
        for (problem in listOf(IOException("Unable to resolve host"), IOException("HTTP 403"), IOException("HTTP 429"))) {
            val phone = FakePhone().apply { this.problem = problem }
            repeat(4) { assertEquals(Result.FAILED, if (it == 0) UpdateWatch.check(phone) else phone.later(tick)) }
            assertEquals("bez dobijania się co 15 minut", 1, phone.fetches)
            assertEquals("", phone.said)
            phone.problem = null
            assertEquals(Result.SAID, phone.later(tick))
        }
    }

    @Test
    fun withoutConsentTheVersionWaits() {
        val phone = FakePhone().apply { allowed = false }
        assertEquals(Result.BLOCKED, UpdateWatch.check(phone))
        assertEquals("", phone.said)
        phone.allowed = true
        assertEquals(Result.SAID, phone.later(tick))
    }

    @Test
    fun aRefusalAtTheLastMomentIsNotRemembered() {
        val real = FakePhone()
        val refusing = object : UpdateWatch.Phone by real {
            override fun say(version: String) = false
        }
        assertEquals(Result.BLOCKED, UpdateWatch.check(refusing))
        assertEquals("", real.said)
        assertEquals(Result.SAID, real.later(tick))
    }

    @Test
    fun switchedOffDoesNotTouchTheNetwork() {
        val phone = FakePhone().apply { wanted = false }
        assertEquals(Result.SWITCHED_OFF, UpdateWatch.check(phone))
        assertEquals(0, phone.fetches)
        assertTrue(phone.shown.isEmpty())
    }

    @Test
    fun waitsUntilTheAppLeavesTheScreen() {
        val phone = FakePhone().apply { inUse = true }
        assertEquals(Result.IN_APP, UpdateWatch.check(phone))
        assertEquals("", phone.said)
        phone.inUse = false
        assertEquals(Result.SAID, phone.later(tick))
        assertEquals("odpowiedź GitHuba była już zapamiętana", 1, phone.fetches)
    }

    @Test
    fun theNotificationGoesAwayAfterTheUpdateEvenOffline() {
        val phone = FakePhone()
        UpdateWatch.check(phone)
        assertEquals("1.20.0", phone.onScreen)
        phone.known = "" // zainstalowano 1.20.0
        phone.problem = IOException()
        assertEquals(Result.FAILED, phone.later(7 * hour))
        assertEquals(null, phone.onScreen)
    }

    @Test
    fun quietFromTenToEight() {
        for (h in listOf(22, 23, 0, 7)) assertTrue("$h", UpdateWatch.quietHour(h))
        for (h in listOf(8, 12, 21)) assertFalse("$h", UpdateWatch.quietHour(h))
    }

    private fun summary(vararg notes: Notes, max: Int = 1000) = UpdateWatch.summary(notes.toList(), max) { "i jeszcze $it" }

    @Test
    fun listsChangesWithoutHeadingsAndReferences() {
        val notes = """
            ### Bug Fixes

            * clear the reminder ([2341c37](https://github.com/x/commit/2341c3700781252af9318589418ba6130727bb9f))
            * clear the reminder ([888b5df](https://github.com/x/commit/888b5df257971db56ee419a095d8478ba561739c))
            * **deps:** bump zod ([#21](https://github.com/x/issues/21)) ([d0c36bf](https://github.com/x/commit/d0c36bf522e343d8ad4df8713c896e22ed9acd39))
        """.trimIndent()
        assertEquals("• clear the reminder\n• deps: bump zod", summary(Notes("1.18.0", "", notes)))
    }

    @Test
    fun skippedVersionsHaveTheirOwnHeadings() {
        assertEquals(
            "1.20.0\n• nowa\n1.19.0\n• starsza\n• najstarsza",
            summary(Notes("1.20.0", "", "- nowa"), Notes("1.19.1", "", ""), Notes("1.19.0", "", "- starsza\n- najstarsza")),
        )
    }

    @Test
    fun aLongListEndsWithAWholePointAndCountsTheRest() {
        val notes = Notes("1.20.0", "", (1..60).joinToString("\n") { "- zmiana numer $it, opisana całym zdaniem" })
        val text = summary(notes)
        val lines = text.lines()
        assertTrue("${text.length}", text.length in 900..1000)
        assertTrue(lines.dropLast(1).all { it.endsWith("opisana całym zdaniem") })
        assertEquals("i jeszcze ${60 - (lines.size - 1)}", lines.last())
    }

    @Test
    fun aSingleHugeChangeIsCutAndNothingIsEmpty() {
        val text = summary(Notes("1.20.0", "", "- " + "a".repeat(3000) + "\n- druga"))
        assertEquals(1000, text.length)
        assertTrue(text.endsWith("…\ni jeszcze 1"))
        assertEquals("", summary(Notes("1.20.0", "", "### Bug Fixes")))
        assertEquals("", summary())
    }
}
