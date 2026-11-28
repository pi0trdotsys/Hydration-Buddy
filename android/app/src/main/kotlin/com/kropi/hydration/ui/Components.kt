package com.kropi.hydration.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Wspólny język wizualny ekranów: ten sam nagłówek, ten sam odstęp między sekcjami i kartami, te same
 * tytuły sekcji i wiersze ustawień. Dzięki temu Ekran główny, Historia, Ustawienia i reszta wyglądają jak
 * jedna aplikacja, a nie zbiór osobno rysowanych kart.
 */
object KropiDims {
    val screenPadding = 20.dp
    /** Odstęp między kartami jednej sekcji. */
    val cardGap = 12.dp
    /** Odstęp między sekcjami. */
    val sectionGap = 28.dp
    val cardRadius = 24.dp
    val cardPadding = 16.dp
}

/** Nagłówek ekranu: drobna nadpisowa linia, duży tytuł i opcjonalny podtytuł; po prawej miejsce na wskaźnik. */
@Composable
fun ScreenHeader(
    title: String,
    subtitle: String? = null,
    eyebrow: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(verticalAlignment = Alignment.Top, modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (eyebrow != null) {
                Text(eyebrow.uppercase(), color = KropiColors.mutedForeground, fontSize = 11.sp, letterSpacing = 2.sp)
            }
            Text(title, color = KropiColors.foreground, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            if (subtitle != null) {
                Text(subtitle, color = KropiColors.mutedForeground, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 2.dp))
            }
        }
        trailing?.invoke()
    }
}

/** Tytuł grupy kart: odcina kolejne części ekranu od siebie. */
@Composable
fun SectionHeader(title: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, color = KropiColors.foreground, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        if (subtitle != null) Text(subtitle, color = KropiColors.mutedForeground, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

/** Karta z opcjonalnym tytułem w pierwszym wierszu; to samo tło i zaokrąglenie co [GlassCard]. */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    spacing: Int = 12,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(spacing.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(KropiDims.cardRadius))
            .background(KropiColors.card)
            .padding(KropiDims.cardPadding),
    ) {
        if (title != null) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, color = KropiColors.foreground, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                if (subtitle != null) Text(subtitle, color = KropiColors.mutedForeground, fontSize = 12.sp, lineHeight = 17.sp)
            }
        }
        content()
    }
}

/** Cienka linia między wierszami karty. */
@Composable
fun HairlineDivider(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().height(1.dp).background(KropiColors.border))
}

/** Podpis nad grupą kontrolek wewnątrz karty (np. „Aktywność fizyczna" nad trzema pigułkami). */
@Composable
fun FieldLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, color = KropiColors.mutedForeground, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = modifier)
}

/** Mała pigułka ze stanem (seria, tarcze, status). */
@Composable
fun StatusPill(text: String, modifier: Modifier = Modifier, highlight: Boolean = false, description: String? = null) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (highlight) KropiColors.aqua.copy(alpha = 0.16f) else KropiColors.secondary)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .semantics { if (description != null) contentDescription = description },
    ) {
        Text(
            text,
            color = if (highlight) KropiColors.aqua else KropiColors.foreground,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

/** Sekcja, którą można zwinąć: długie listy treści nie zalewają ekranu, dopóki ktoś ich nie otworzy. */
@Composable
fun CollapsibleCard(title: String, count: String? = null, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    var open by rememberSaveable(title) { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(KropiDims.cardRadius))
            .background(KropiColors.card),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button) { open = !open }
                .semantics { this.contentDescription = title }
                .padding(KropiDims.cardPadding),
        ) {
            Text(title, color = KropiColors.foreground, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (count != null) Text(count, color = KropiColors.mutedForeground, fontSize = 12.sp, modifier = Modifier.padding(end = 10.dp))
            Chevron(open)
        }
        if (open) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(start = KropiDims.cardPadding, end = KropiDims.cardPadding, bottom = KropiDims.cardPadding),
            ) { content() }
        }
    }
}

@Composable
private fun Chevron(open: Boolean) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val p = Path().apply {
            if (open) { moveTo(w * 0.2f, w * 0.65f); lineTo(w * 0.5f, w * 0.35f); lineTo(w * 0.8f, w * 0.65f) }
            else { moveTo(w * 0.2f, w * 0.35f); lineTo(w * 0.5f, w * 0.65f); lineTo(w * 0.8f, w * 0.35f) }
        }
        drawPath(p, KropiColors.mutedForeground, style = Stroke(width = 2.2f * density, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** Ikony dolnego paska rysowane kreską, jednolite i ostre na każdym ekranie (emoji wyglądały jak naklejki). */
enum class NavGlyph { HOME, WIDGET, HISTORY, CONTENT, SETTINGS }

@Composable
fun NavIcon(glyph: NavGlyph, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(24.dp)) { drawGlyph(glyph, tint) }
}

private fun DrawScope.drawGlyph(glyph: NavGlyph, tint: Color) {
    val u = size.width / 24f
    val stroke = Stroke(width = 1.9f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
    fun p(x: Float, y: Float) = Offset(x * u, y * u)
    when (glyph) {
        NavGlyph.HOME -> {
            val path = Path().apply {
                moveTo(3.5f * u, 11f * u); lineTo(12f * u, 4f * u); lineTo(20.5f * u, 11f * u)
                moveTo(5.5f * u, 9.5f * u); lineTo(5.5f * u, 20f * u); lineTo(18.5f * u, 20f * u); lineTo(18.5f * u, 9.5f * u)
                moveTo(10f * u, 20f * u); lineTo(10f * u, 14f * u); lineTo(14f * u, 14f * u); lineTo(14f * u, 20f * u)
            }
            drawPath(path, tint, style = stroke)
        }
        NavGlyph.WIDGET -> {
            val s = Size(7f * u, 7f * u)
            val r = androidx.compose.ui.geometry.CornerRadius(2f * u)
            listOf(p(4f, 4f), p(13f, 4f), p(4f, 13f), p(13f, 13f)).forEach {
                drawRoundRect(tint, topLeft = it, size = s, cornerRadius = r, style = stroke)
            }
        }
        NavGlyph.HISTORY -> {
            drawLine(tint, p(6f, 20f), p(6f, 12f), strokeWidth = 3.2f * u, cap = StrokeCap.Round)
            drawLine(tint, p(12f, 20f), p(12f, 5f), strokeWidth = 3.2f * u, cap = StrokeCap.Round)
            drawLine(tint, p(18f, 20f), p(18f, 9f), strokeWidth = 3.2f * u, cap = StrokeCap.Round)
        }
        NavGlyph.CONTENT -> {
            val path = Path().apply {
                moveTo(5f * u, 4.5f * u); lineTo(15f * u, 4.5f * u); lineTo(19f * u, 8.5f * u); lineTo(19f * u, 19.5f * u); lineTo(5f * u, 19.5f * u); close()
                moveTo(15f * u, 4.5f * u); lineTo(15f * u, 8.5f * u); lineTo(19f * u, 8.5f * u)
                moveTo(8.5f * u, 13f * u); lineTo(15.5f * u, 13f * u)
                moveTo(8.5f * u, 16.5f * u); lineTo(13f * u, 16.5f * u)
            }
            drawPath(path, tint, style = stroke)
        }
        NavGlyph.SETTINGS -> {
            listOf(7f to 15f, 12f to 8f, 17f to 13f).forEachIndexed { i, (y, knobX) ->
                val yy = listOf(6f, 12f, 18f)[i]
                drawLine(tint, p(4f, yy), p(20f, yy), strokeWidth = 1.9f * u, cap = StrokeCap.Round)
                drawCircle(KropiColors.card, radius = 3.1f * u, center = p(knobX, yy))
                drawCircle(tint, radius = 3.1f * u, center = p(knobX, yy), style = stroke)
                @Suppress("UNUSED_VARIABLE") val unused = y
            }
        }
    }
}
