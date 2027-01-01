package com.kropi.hydration.ui

import android.content.res.Configuration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/** Jeden komplet kolorów aplikacji. Jasny ma te same tła co jasny widget, ale ciemniejszy akcent: musi być czytelny jako tekst. */
class KropiPalette(
    val background: Color,
    val card: Color,
    val secondary: Color,
    val foreground: Color,
    val mutedForeground: Color,
    val aqua: Color,
    val aquaDeep: Color,
    val accent: Color,
    val border: Color,
    val warn: Color,
) {
    companion object {
        val DARK = KropiPalette(
            background = Color(0xFF020F19),
            card = Color(0xFF071A27),
            secondary = Color(0xFF132938),
            foreground = Color(0xFFEEF7FA),
            mutedForeground = Color(0xFF91A9B3),
            aqua = Color(0xFF00DFE8),
            aquaDeep = Color(0xFF007BB2),
            accent = Color(0xFF6D9AFF),
            border = Color(0x1AFFFFFF),
            warn = Color(0xFFFF8A65),
        )
        val LIGHT = KropiPalette(
            background = Color(0xFFE3F0F4),
            card = Color(0xFFF8FCFD),
            secondary = Color(0xFFD9E8ED),
            foreground = Color(0xFF06202C),
            mutedForeground = Color(0xFF456170),
            aqua = Color(0xFF006E78),
            aquaDeep = Color(0xFF005F8C),
            accent = Color(0xFF2F5BD0),
            border = Color(0x1A000000),
            warn = Color(0xFFA83808),
        )
    }
}

/**
 * Kolory używane na ekranach. Czytają bieżącą paletę, więc po zmianie motywu przerysowują się też Canvasy,
 * które nie mają dostępu do kompozycji.
 */
object KropiColors {
    var isDark by mutableStateOf(true)
        private set

    private val palette: KropiPalette get() = if (isDark) KropiPalette.DARK else KropiPalette.LIGHT

    val background get() = palette.background
    val card get() = palette.card
    val secondary get() = palette.secondary
    val foreground get() = palette.foreground
    val mutedForeground get() = palette.mutedForeground
    val aqua get() = palette.aqua
    val aquaDeep get() = palette.aquaDeep
    val accent get() = palette.accent
    val border get() = palette.border
    val warn get() = palette.warn

    internal fun use(dark: Boolean) {
        if (isDark != dark) isDark = dark
    }
}

/** Motyw każdego ekranu Kropi: jasny albo ciemny według ustawień ekranu (telefon lub wybór z [AppTheme]). */
@Composable
fun KropiTheme(content: @Composable () -> Unit) {
    val night = LocalContext.current.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
    KropiColors.use(dark = night == Configuration.UI_MODE_NIGHT_YES)
    val c = KropiColors
    val base = if (c.isDark) darkColorScheme() else lightColorScheme()
    MaterialTheme(
        colorScheme = base.copy(
            primary = c.aqua, onPrimary = c.background,
            background = c.background, onBackground = c.foreground,
            surface = c.background, onSurface = c.foreground,
            surfaceVariant = c.secondary, onSurfaceVariant = c.mutedForeground,
            outline = c.mutedForeground, error = c.warn,
            // Bez tego Material zabarwia wysuwane panele domyślnym fioletem.
            surfaceTint = c.background,
        ),
        content = content,
    )
}
