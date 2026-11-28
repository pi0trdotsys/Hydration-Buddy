package com.kropi.hydration.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kropi.hydration.R
import com.kropi.hydration.update.Markdown
import com.kropi.hydration.update.MdBlock
import com.kropi.hydration.update.MdSpan

private const val URL_TAG = "url"

/**
 * Opis wydania z GitHuba pokazany jako sformatowany tekst (nagłówki, punkty, pogrubienia, odnośniki), a nie
 * surowe `**`, `##` i `-`. Przy [collapsedBlocks] dłuższy opis jest skrócony z przyciskiem „Pokaż całość".
 */
@Composable
fun MarkdownText(
    source: String,
    modifier: Modifier = Modifier,
    collapsedBlocks: Int? = null,
    baseSize: Int = 13,
) {
    val blocks = remember(source) { Markdown.parse(source) }
    var expanded by rememberSaveable(source) { mutableStateOf(false) }
    val limited = collapsedBlocks != null && blocks.size > collapsedBlocks && !expanded
    val shown = if (limited) blocks.take(collapsedBlocks!!) else blocks

    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier.fillMaxWidth()) {
        shown.forEach { block -> MarkdownBlockView(block, baseSize) }
        if (collapsedBlocks != null && blocks.size > collapsedBlocks) {
            ChipButton(
                stringResource(if (expanded) R.string.md_collapse else R.string.md_expand),
                selected = false,
                onClick = { expanded = !expanded },
            )
        }
    }
}

@Composable
private fun MarkdownBlockView(block: MdBlock, baseSize: Int) {
    val body = TextStyle(color = KropiColors.mutedForeground, fontSize = baseSize.sp, lineHeight = (baseSize + 5).sp)
    when (block) {
        is MdBlock.Heading -> {
            val size = when (block.level) { 1 -> baseSize + 7; 2 -> baseSize + 3; else -> baseSize + 1 }
            RichText(block.spans, TextStyle(color = KropiColors.foreground, fontSize = size.sp, fontWeight = FontWeight.Bold, lineHeight = (size + 5).sp), Modifier.padding(top = 4.dp))
        }
        is MdBlock.Paragraph -> RichText(block.spans, body)
        is MdBlock.Bullet -> Row(modifier = Modifier.padding(start = (block.depth * 14).dp)) {
            Text(block.marker, style = body.copy(color = KropiColors.aqua, fontWeight = FontWeight.Bold), modifier = Modifier.width(if (block.marker.length > 1) 24.dp else 16.dp))
            RichText(block.spans, body, Modifier.weight(1f))
        }
        is MdBlock.Quote -> Row(modifier = Modifier.fillMaxWidth()) {
            Box(Modifier.width(3.dp).fillMaxHeight().background(KropiColors.aqua.copy(alpha = 0.6f)))
            RichText(block.spans, body.copy(fontStyle = FontStyle.Italic), Modifier.padding(start = 10.dp))
        }
        is MdBlock.Code -> Text(
            block.lines.joinToString("\n"),
            style = body.copy(fontFamily = FontFamily.Monospace, color = KropiColors.foreground, fontSize = (baseSize - 1).sp),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(KropiColors.secondary).padding(10.dp),
        )
        MdBlock.Rule -> HairlineDivider()
    }
}

@Composable
private fun RichText(spans: List<MdSpan>, style: TextStyle, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val annotated = remember(spans) { toAnnotated(spans) }
    if (spans.any { it.link != null }) {
        ClickableText(annotated, modifier = modifier, style = style) { offset ->
            annotated.getStringAnnotations(URL_TAG, offset, offset).firstOrNull()?.let { runCatching { uriHandler.openUri(it.item) } }
        }
    } else {
        Text(annotated, style = style, modifier = modifier)
    }
}

private fun toAnnotated(spans: List<MdSpan>): AnnotatedString = buildAnnotatedString {
    for (sp in spans) {
        val style = SpanStyle(
            fontWeight = if (sp.bold) FontWeight.Bold else null,
            fontStyle = if (sp.italic) FontStyle.Italic else null,
            fontFamily = if (sp.code) FontFamily.Monospace else null,
            background = if (sp.code) KropiColors.secondary else androidx.compose.ui.graphics.Color.Unspecified,
            color = when {
                sp.link != null -> KropiColors.aqua
                sp.bold -> KropiColors.foreground
                else -> androidx.compose.ui.graphics.Color.Unspecified
            },
            textDecoration = if (sp.link != null) TextDecoration.Underline else null,
        )
        if (sp.link != null) {
            pushStringAnnotation(URL_TAG, sp.link)
            withStyle(style) { append(sp.text) }
            pop()
        } else {
            withStyle(style) { append(sp.text) }
        }
    }
}

/** Okno „Co nowego" po aktualizacji: opis wydania sformatowany, z przewijaniem przy dłuższych. */
@Composable
fun WhatsNewDialog(version: String, notes: String, onDismiss: () -> Unit) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KropiColors.card,
        title = {
            Column {
                Text(stringResource(R.string.whatsnew_title), color = KropiColors.foreground, fontWeight = FontWeight.Bold)
                Text("Kropi $version", color = KropiColors.aqua, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState())) { MarkdownText(notes, baseSize = 13) }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.whatsnew_ok), color = KropiColors.aqua, fontWeight = FontWeight.Bold)
            }
        },
    )
}

