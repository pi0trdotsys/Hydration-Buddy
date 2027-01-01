package com.kropi.hydration.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

/** Teksty mają być czytelne w obu motywach: kontrast co najmniej 4,5:1 (WCAG AA). */
class KropiPaletteTest {
    private fun contrast(a: Color, b: Color): Float {
        val (hi, lo) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (hi + 0.05f) / (lo + 0.05f)
    }

    @Test
    fun textIsReadableOnEveryBackground() {
        mapOf("ciemny" to KropiPalette.DARK, "jasny" to KropiPalette.LIGHT).forEach { (name, p) ->
            listOf("tekst" to p.foreground, "drobny" to p.mutedForeground, "akcent" to p.aqua, "ostrzeżenie" to p.warn).forEach { (what, color) ->
                listOf("tło" to p.background, "karta" to p.card, "przycisk" to p.secondary).forEach { (where, back) ->
                    val c = contrast(color, back)
                    assertTrue("$name: $what na $where ma $c", c >= 4.5f)
                }
            }
            assertTrue("$name: napis na przycisku z akcentem", contrast(p.background, p.aqua) >= 4.5f)
        }
    }
}
