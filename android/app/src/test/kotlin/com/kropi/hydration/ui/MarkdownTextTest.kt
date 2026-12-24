package com.kropi.hydration.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "en-w411dp-h2400dp-xhdpi")
class MarkdownTextTest {
    @get:Rule val rule = createComposeRule()

    private val notes = """
        ## Nowości
        - **Seria z tarczą:** jedna tarcza na start.
        - Zwykły punkt z `kodem`

        **Uwaga:** cel może się zmieniać.
    """.trimIndent()

    @Test
    fun releaseNotesShowWithoutRawMarkdownMarkers() {
        rule.setContent { MaterialTheme { MarkdownText(notes) } }
        rule.onNodeWithText("Nowości").assertExists()
        rule.onNodeWithText("Seria z tarczą: jedna tarcza na start.", substring = true).assertExists()
        rule.onNodeWithText("**", substring = true).assertDoesNotExist()
        rule.onNodeWithText("##", substring = true).assertDoesNotExist()
        rule.onNodeWithText("`", substring = true).assertDoesNotExist()
    }

    @Test
    fun longNotesAreShownInFull() {
        val long = (1..40).joinToString("\n") { "- punkt numer $it" }
        rule.setContent { MaterialTheme { Column { MarkdownText(long) } } }
        (1..40).forEach { rule.onNodeWithText("punkt numer $it").assertExists() }
    }

    @Test
    fun theWhatsNewDialogShowsTheVersionAndFormattedNotes() {
        rule.setContent { MaterialTheme { WhatsNewDialog("1.16.0", notes) {} } }
        rule.onNodeWithText("Kropi 1.16.0").assertExists()
        rule.onNodeWithText("What's new").assertExists()
        rule.onNodeWithText("**", substring = true).assertDoesNotExist()
    }
}
