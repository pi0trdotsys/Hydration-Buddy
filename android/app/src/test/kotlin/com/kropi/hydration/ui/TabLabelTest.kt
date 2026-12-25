package com.kropi.hydration.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Na wąskim telefonie z czcionką 200% każda nazwa zakładki stoi w jednej linii i jest cała. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
class TabLabelTest {
    @get:Rule val rule = createComposeRule()

    @Test
    fun everyTabNameFitsWithTheLargestFont() {
        val names = listOf("Główny", "Widget", "Historia", "Treści", "Ustawienia")
        rule.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                    NavigationBar {
                        names.forEach { name ->
                            NavigationBarItem(
                                selected = name == "Ustawienia",
                                onClick = {},
                                icon = {},
                                label = { TabLabel(name, selected = name == "Ustawienia") },
                            )
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        for (name in names) {
            val layouts = mutableListOf<TextLayoutResult>()
            val node = rule.onNodeWithText(name, useUnmergedTree = true).fetchSemanticsNode()
            node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(layouts)
            assertEquals(name, 1, layouts.single().lineCount)
            assertFalse("$name się nie mieści: ${layouts.single().layoutInput.style.fontSize}, ${layouts.single().size}", layouts.single().didOverflowWidth)
        }
    }
}
