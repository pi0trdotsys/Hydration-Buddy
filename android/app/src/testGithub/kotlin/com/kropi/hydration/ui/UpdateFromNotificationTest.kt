package com.kropi.hydration.ui

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kropi.hydration.data.HydrationSettings
import com.kropi.hydration.update.UpdateLogic
import com.kropi.hydration.update.UpdateManager
import com.kropi.hydration.update.UpdateRequest
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Powiadomienie o nowej wersji prowadzi prosto do karty Aktualizacje, która jest na dole długiej listy. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "en-w411dp-h800dp-xhdpi")
class UpdateFromNotificationTest {
    @get:Rule val rule = createComposeRule()

    @Test
    fun settingsScrollToTheUpdateCard() {
        // Sprawdzono przed chwilą i nic nie czeka, więc karta nie pyta GitHuba.
        ApplicationProvider.getApplicationContext<Context>().getSharedPreferences("kropi_update", Context.MODE_PRIVATE).edit()
            .clear().putLong("checked_at", System.currentTimeMillis()).commit()
        rule.setContent {
            MaterialTheme { SettingsScreen(initial = HydrationSettings(), onSave = {}, onTestNotification = {}) }
        }
        rule.onNodeWithText("Check for updates").assertDoesNotExist()

        UpdateRequest.show = true
        rule.waitForIdle()
        rule.onNodeWithText("Check for updates").assertIsDisplayed()
        rule.onNodeWithText("Notifications about new versions").assertIsDisplayed()
        assertFalse("jednorazowo", UpdateRequest.show)
    }

    /** Postęp i przyciski są nad listą zmian, więc nawet bardzo długa nie wypchnie ich poza ekran. */
    @Test
    fun aLongListOfChangesKeepsTheButtonsOnTheScreen() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val installed = UpdateManager.installedVersionName(context)
        val changes = (1..40).joinToString("\n") { "- change $it" }
        context.getSharedPreferences("kropi_update", Context.MODE_PRIVATE).edit()
            .clear().putLong("checked_at", System.currentTimeMillis())
            .putString("all_notes", UpdateLogic.encode(listOf(UpdateLogic.Notes(installed, "", changes)))).commit()
        rule.setContent {
            MaterialTheme { SettingsScreen(initial = HydrationSettings(), onSave = {}, onTestNotification = {}) }
        }
        UpdateRequest.show = true
        rule.waitForIdle()

        rule.onNodeWithText("What's new in $installed").performClick()
        rule.waitForIdle()

        rule.onNodeWithText("change 40").assertExists()
        rule.onNodeWithText("Check for updates").assertIsDisplayed()
    }
}
