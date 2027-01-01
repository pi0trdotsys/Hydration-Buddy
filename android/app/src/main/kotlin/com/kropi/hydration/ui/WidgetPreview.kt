package com.kropi.hydration.ui

import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.minimumInteractiveComponentSize
import com.kropi.hydration.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kropi.hydration.data.ButtonSpec
import com.kropi.hydration.data.HydrationPlan
import com.kropi.hydration.data.HydrationState
import com.kropi.hydration.data.PlanStatus
import com.kropi.hydration.data.formatMl
import com.kropi.hydration.data.hhmm
import com.kropi.hydration.data.plan
import com.kropi.hydration.widget.GraphicsPalette
import com.kropi.hydration.widget.IntakeChart
import java.time.LocalTime
import com.kropi.hydration.data.Level

/**
 * The in-app equivalent of src/components/hydration/hydration-widget.tsx — same
 * three sizes, same Canvas-drawn ring/mascot/bottle glyphs, shown on the Widget
 * tab. The Home dashboard has its own roomier card: [HomeHeroCard].
 */
enum class WidgetVariant { SMALL, MEDIUM, LARGE }

@Composable
fun WidgetCard(
    state: HydrationState,
    variant: WidgetVariant,
    onAdd: (ButtonSpec) -> Unit,
    onUndo: () -> Unit,
    onPoke: () -> Unit,
    modifier: Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(KropiColors.card)
            .padding(if (variant == WidgetVariant.SMALL) 12.dp else 18.dp),
    ) {
        when (variant) {
            WidgetVariant.SMALL -> SmallBody(state, onPoke)
            WidgetVariant.MEDIUM -> MediumLargeBody(state, large = false, onAdd, onUndo, onPoke)
            WidgetVariant.LARGE -> MediumLargeBody(state, large = true, onAdd, onUndo, onPoke)
        }
    }
}

@Composable
private fun SmallBody(state: HydrationState, onPoke: () -> Unit) {
    val pct = (state.progress * 100).toInt()
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(84.dp)) {
            ProgressRingCanvas(progress = state.progress.toFloat(), modifier = Modifier.fillMaxSize())
            val mascotDescription = stringResource(R.string.a11y_mascot)
            MascotCanvas(level = state.mascotLevel, modifier = Modifier.size(38.dp).clickable(role = Role.Button) { onPoke() }.semantics { contentDescription = mascotDescription })
        }
        Text("$pct%", color = KropiColors.foreground, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text("${state.total} / ${state.goal} ml", color = KropiColors.mutedForeground, fontSize = 10.sp)
    }
}

@Composable
private fun MediumLargeBody(
    state: HydrationState,
    large: Boolean,
    onAdd: (ButtonSpec) -> Unit,
    onUndo: () -> Unit,
    onPoke: () -> Unit,
) {
    val plan = state.plan()
    Column(modifier = Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(if (large) 88.dp else 68.dp).pulseOnChange(state.total)) {
                ProgressRingCanvas(progress = state.progress.toFloat(), modifier = Modifier.fillMaxSize())
                Text(
                    "${(rememberCountUp((state.progress * 100).toInt(), 700))}%",
                    color = KropiColors.foreground,
                    fontSize = if (large) 18.sp else 15.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.preview_nawodnienie_dni, daysText(state.streak)),
                    color = KropiColors.mutedForeground,
                    fontSize = 11.sp,
                )
                Text(
                    "${rememberCountUp(state.total)} / ${state.goal} ml",
                    color = KropiColors.foreground,
                    fontSize = if (large) 20.sp else 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    if (state.remaining > 0) stringResource(R.string.preview_zostalo_ml, state.remaining) else stringResource(R.string.preview_cel_osiagniety),
                    color = KropiColors.aqua,
                    fontSize = 11.sp,
                )
            }
            if (large) {
                val mascotDescription = stringResource(R.string.a11y_mascot)
                MascotCanvas(level = state.mascotLevel, modifier = Modifier.size(72.dp).clickable(role = Role.Button) { onPoke() }.semantics { contentDescription = mascotDescription })
            }
        }

        Spacer(Modifier.height(8.dp))
        StatusPills(state, plan)
        Spacer(Modifier.height(8.dp))
        BottleRow(compact = !large, slots = state.buttons, onAdd = onAdd, onUndo = onUndo)

        if (large) {
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(KropiColors.background)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                IntakeChartCanvas(state, modifier = Modifier.fillMaxSize())
            }
            Spacer(Modifier.height(8.dp))
            WidgetFooter(state, plan)
        }
    }
}

/** Te same dwie pigułki, co na kafelku: plan na teraz i najbliższa porcja. */
@Composable
internal fun StatusPills(state: HydrationState, plan: HydrationPlan) {
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        PlanPill(state, Modifier.weight(1f).fillMaxHeight())
        PreviewPill(
            label = when (plan.status) {
                PlanStatus.DONE -> stringResource(R.string.preview_dzis)
                PlanStatus.AFTER_HOURS -> stringResource(R.string.preview_po_godzinach)
                // Za planem nie ma „następnej o 20:35" — ta porcja należy się teraz.
                else -> if (state.isPortionDueNow) stringResource(R.string.w_now_caps) else stringResource(R.string.preview_nastepne)
            },
            value = when (plan.status) {
                PlanStatus.DONE -> stringResource(R.string.preview_cel_zrobiony)
                else -> if (state.isPortionDueNow) stringResource(R.string.w_drink_amount, formatMl(plan.portionMl)) else plan.next?.let { stringResource(R.string.w_next_sip, it.ml, it.time.hhmm()) } ?: "—"
            },
            accent = KropiColors.aqua,
            modifier = Modifier.weight(1f).fillMaxHeight(),
        )
    }
}

/** Ile brakuje do planu albo, gdy jesteś na bieżąco, ile plan przewiduje do tej pory. */
@Composable
internal fun PlanPill(state: HydrationState, modifier: Modifier) {
    PreviewPill(
        label = if (state.isBehindSchedule) stringResource(R.string.preview_ponizej_planu) else stringResource(R.string.preview_plan_na_teraz),
        // Za planem liczy się to, ile brakuje, a nie suma, którą powinno się już mieć.
        value = formatMl(if (state.isBehindSchedule) state.planGapMl else state.targetSoFar),
        accent = if (state.isFarBehind) KropiColors.warn else KropiColors.mutedForeground,
        modifier = modifier,
    )
}

@Composable
private fun PreviewPill(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(KropiColors.secondary)
            .padding(horizontal = 9.dp, vertical = 4.dp),
    ) {
        Text(label, color = KropiColors.mutedForeground, fontSize = 9.sp, fontWeight = FontWeight.Medium)
        Text(value, color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun WidgetFooter(state: HydrationState, plan: HydrationPlan) {
    val last = state.intakes.lastOrNull()
    val lastText = last?.let { String.format("%02d:%02d · %d ml", it.hour, it.minute, it.ml) } ?: stringResource(R.string.w_no_entries)
    val planText = when (plan.status) {
        PlanStatus.DONE -> stringResource(R.string.w_plan_done)
        PlanStatus.AFTER_HOURS -> stringResource(R.string.w_missing, formatMl(plan.remainingMl))
        else -> stringResource(R.string.w_remaining_sips, plan.sips.size, plan.portionMl, plan.windowEnd.hhmm())
    }
    // maxLines = 1 + Ellipsis: bez tego dłuższa stopka zawijała ostatnie „ml"
    // do drugiej linii i rozpychała kartę.
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.preview_dni, daysText(state.streak), lastText),
            color = KropiColors.mutedForeground,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            planText,
            color = KropiColors.mutedForeground,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}



/** Opis przycisku dolewania dla czytnika ekranu: „Dolej 250 ml" albo „Kawa 200 ml". */
@Composable
internal fun describeButton(spec: ButtonSpec): String =
    if (spec.isPlain) stringResource(R.string.a11y_add_ml, spec.ml)
    else stringResource(R.string.a11y_add_drink_ml, spec.drink!!.label, spec.ml)

/** Cztery przyciski dolewania w tej samej kolejności co na widgecie i cofnięcie na końcu rzędu. */
@Composable
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
fun BottleRow(
    compact: Boolean,
    slots: List<ButtonSpec>,
    onAdd: (ButtonSpec) -> Unit,
    onUndo: () -> Unit,
    /** Przytrzymanie przycisku (jego numer od 0); null = nie da się go tu zmienić. */
    onEdit: ((Int) -> Unit)? = null,
) {
    val minHeight = if (compact) 56.dp else 64.dp
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        val editLabel = stringResource(R.string.home_buttons_edit)
        slots.forEachIndexed { index, spec ->
            val source = remember { MutableInteractionSource() }
            val description = describeButton(spec)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .heightIn(min = minHeight)
                    .pressScale(source)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (spec.isPlain) KropiColors.secondary else KropiColors.aqua.copy(alpha = 0.18f))
                    .combinedClickable(
                        interactionSource = source, indication = LocalIndication.current, role = Role.Button,
                        onLongClickLabel = if (onEdit != null) editLabel else null,
                        onLongClick = onEdit?.let { edit -> { edit(index) } },
                    ) { onAdd(spec) }
                    .semantics { contentDescription = description }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                // Wspólna wysokość symbolu, żeby liczby pod emoji i pod butelką stały w jednej linii.
                Box(contentAlignment = Alignment.Center, modifier = Modifier.heightIn(min = 30.dp)) {
                    if (spec.isPlain) {
                        BottleGlyphCanvas(fill = (spec.ml / 750f).coerceIn(0.15f, 1f), modifier = Modifier.width(16.dp).height(28.dp))
                    } else {
                        // Przycisk z przypisanym napojem: emoji zamiast butelki i podświetlone tło, jak na widgecie.
                        Text(spec.drink!!.emoji, fontSize = 20.sp)
                    }
                }
                Text("${spec.ml}", color = KropiColors.foreground, fontSize = if (compact) 10.sp else 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
        val undoSource = remember { MutableInteractionSource() }
        val undoDescription = stringResource(R.string.a11y_undo)
        Box(
            modifier = Modifier
                .width(if (compact) 36.dp else 44.dp)
                .fillMaxHeight()
                .heightIn(min = minHeight)
                .pressScale(undoSource)
                .clip(RoundedCornerShape(16.dp))
                .background(KropiColors.secondary)
                .clickable(interactionSource = undoSource, indication = LocalIndication.current, role = Role.Button) { onUndo() }
                .semantics { contentDescription = undoDescription },
            contentAlignment = Alignment.Center,
        ) {
            Text("↺", color = KropiColors.mutedForeground, fontSize = 18.sp)
        }
    }
}

/**
 * Ten sam wykres, co na widgecie na ekranie głównym — rysowany tym samym kodem
 * ([IntakeChart]), tylko po Canvasie Compose zamiast po bitmapie dla Glance.
 * Zastąpił nieopisane słupki godzinowe: teraz widać schodek na każdy łyk (z jego
 * objętością), linię planu dnia, oś godzin i znacznik "teraz".
 */
@Composable
fun IntakeChartCanvas(state: HydrationState, modifier: Modifier = Modifier) {
    val now = LocalTime.now()
    val palette = if (KropiColors.isDark) GraphicsPalette.DARK else GraphicsPalette.LIGHT.copy(accent = KropiColors.aqua.toArgb())
    Canvas(modifier = modifier) {
        drawIntoCanvas { canvas ->
            IntakeChart.draw(
                canvas = canvas.nativeCanvas,
                width = size.width,
                height = size.height,
                density = density,
                intakes = state.intakes,
                goalMl = state.goal,
                startHour = state.settings.activeStartHour,
                endHour = state.settings.activeEndHour,
                nowMinutes = now.hour * 60 + now.minute,
                palette = palette,
            )
        }
    }
}

@Composable
fun ProgressRingCanvas(progress: Float, modifier: Modifier = Modifier, animate: Boolean = true) {
    // Pierścień dojeżdża do wartości (przy pierwszym pokazaniu rośnie od zera), a po zrobieniu celu świeci.
    val shown = if (animate) rememberAnimatedProgress(progress) else progress
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.09f
        val d = size.minDimension - stroke
        val topLeft = Offset((size.width - d) / 2f, (size.height - d) / 2f)
        if (progress >= 1f) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(KropiColors.aqua.copy(alpha = 0.35f), Color.Transparent),
                    center = center, radius = size.minDimension * 0.62f,
                ),
                radius = size.minDimension * 0.62f,
            )
        }
        drawArc(
            color = KropiColors.secondary,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = Size(d, d),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        drawArc(
            brush = Brush.linearGradient(listOf(KropiColors.aqua, KropiColors.aquaDeep)),
            startAngle = -90f,
            sweepAngle = 360f * shown.coerceIn(0f, 1f),
            useCenter = false,
            topLeft = topLeft,
            size = Size(d, d),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
}

@Composable
fun MascotCanvas(level: Level, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val scale = kotlin.math.min(size.width, size.height) / 104f
        val cx = size.width / 2f
        val cy = size.height / 2f - 4f * scale

        fun px(x: Float, y: Float) = Offset(cx + x * scale, cy + y * scale)

        val alpha = when (level) {
            Level.LOW -> 0.65f
            Level.MID -> 0.85f
            Level.HIGH, Level.DONE -> 1f
        }

        val body = Path().apply {
            moveTo(px(0f, -48f).x, px(0f, -48f).y)
            cubicTo(
                px(22f, -18f).x, px(22f, -18f).y,
                px(40f, -2f).x, px(40f, -2f).y,
                px(40f, 16f).x, px(40f, 16f).y,
            )
            val arcTopLeft = px(-40f, -24f)
            val arcSize = Size(80f * scale, 80f * scale)
            arcTo(Rect(arcTopLeft, arcSize), 0f, 180f, false)
            cubicTo(
                px(-40f, -2f).x, px(-40f, -2f).y,
                px(-22f, -18f).x, px(-22f, -18f).y,
                px(0f, -48f).x, px(0f, -48f).y,
            )
            close()
        }
        drawPath(
            body,
            brush = Brush.linearGradient(
                // W jasnym motywie akcent jest przyciemniony dla czytelności tekstu; maskotka zostaje żywa jak na widgecie.
                listOf(if (KropiColors.isDark) KropiColors.aqua else Color(GraphicsPalette.LIGHT.accent), KropiColors.aquaDeep),
                start = px(0f, -48f),
                end = px(0f, 56f),
            ),
            alpha = alpha,
        )

        val eyeWhite = KropiColors.card.copy(alpha = 0.9f)
        drawOvalAt(px(-22f, -16f), px(-6f, 4f), eyeWhite)
        drawOvalAt(px(6f, -16f), px(22f, 4f), eyeWhite)

        val pupil = Color(0xFF0A1F2C)
        drawCircle(pupil, radius = 4f * scale, center = px(-12f, -4f))
        drawCircle(pupil, radius = 4f * scale, center = px(16f, -4f))

        val mouth = Path()
        val start = when (level) {
            Level.LOW -> Offset(-7f, 9f + 14f)
            Level.MID -> Offset(-7f, 7f + 14f)
            Level.HIGH -> Offset(-8f, 6f + 14f)
            Level.DONE -> Offset(-9f, 5f + 14f)
        }
        val ctrl = when (level) {
            Level.LOW -> Offset(7f, -5f) to Offset(14f, 0f)
            Level.MID -> Offset(7f, 6f) to Offset(14f, 0f)
            Level.HIGH -> Offset(8f, 9f) to Offset(16f, 0f)
            Level.DONE -> Offset(9f, 12f) to Offset(18f, 0f)
        }
        val startPx = px(start.x, start.y)
        mouth.moveTo(startPx.x, startPx.y)
        val controlPx = px(start.x + ctrl.first.x, start.y + ctrl.first.y)
        val endPx = px(start.x + ctrl.second.x, start.y + ctrl.second.y)
        mouth.quadraticBezierTo(controlPx.x, controlPx.y, endPx.x, endPx.y)
        drawPath(mouth, color = KropiColors.card, style = Stroke(width = 4f * scale, cap = StrokeCap.Round))

        val cheek = KropiColors.card.copy(alpha = 0.25f)
        drawOvalAt(px(-31f, 10f), px(-17f, 18f), cheek)
        drawOvalAt(px(19f, 10f), px(33f, 18f), cheek)
    }
}

private fun DrawScope.drawOvalAt(topLeft: Offset, bottomRight: Offset, color: Color) {
    drawOval(color = color, topLeft = topLeft, size = Size(bottomRight.x - topLeft.x, bottomRight.y - topLeft.y))
}

@Composable
fun BottleGlyphCanvas(fill: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cap = Size(size.width * 0.3f, size.height * 0.08f)
        drawRoundRect(
            color = KropiColors.aqua.copy(alpha = 0.55f),
            topLeft = Offset((size.width - cap.width) / 2f, 0f),
            size = cap,
            cornerRadius = CornerRadius(2f, 2f),
        )
        val bodyTop = cap.height + size.height * 0.06f
        val bodySize = Size(size.width, size.height - bodyTop)
        drawRoundRect(
            color = KropiColors.aqua.copy(alpha = 0.35f),
            topLeft = Offset(0f, bodyTop),
            size = bodySize,
            cornerRadius = CornerRadius(size.width * 0.35f, size.width * 0.35f),
        )
        val fillHeight = bodySize.height * fill
        drawRoundRect(
            color = KropiColors.aqua,
            topLeft = Offset(size.width * 0.08f, bodyTop + bodySize.height - fillHeight),
            size = Size(size.width * 0.84f, fillHeight),
            cornerRadius = CornerRadius(size.width * 0.3f, size.width * 0.3f),
        )
    }
}

@Composable
fun SizeLabel(text: String) {
    Text(text, color = KropiColors.foreground, fontSize = 16.sp, fontWeight = FontWeight.Bold)
}

@Composable
fun ChipButton(label: String, selected: Boolean, description: String? = null, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            // Cel dotyku min. 48 dp (zalecenie dostępności) bez powiększania samej pigułki.
            .minimumInteractiveComponentSize()
            .pressScale(source)
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) KropiColors.aqua else KropiColors.secondary)
            .clickable(interactionSource = source, indication = LocalIndication.current, role = Role.Button) { onClick() }
            .semantics {
                this.selected = selected
                if (description != null) contentDescription = description
            }
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(
            label,
            color = if (selected) KropiColors.background else KropiColors.foreground,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun HourStepper(label: String, hour: Int, onChange: (Int) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = KropiColors.mutedForeground, fontSize = 11.sp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StepperButton("−", label) { onChange(hour - 1) }
            Text(
                String.format("%02d:00", hour),
                color = KropiColors.foreground,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(56.dp),
            )
            StepperButton("+", label) { onChange(hour + 1) }
        }
    }
}

@Composable
fun StepperButton(symbol: String, label: String? = null, onClick: () -> Unit) {
    // „−" i „+" same nic nie mówią czytnikowi ekranu — opis: co i w którą stronę zmienia.
    val description = if (symbol == "+") {
        if (label != null) stringResource(R.string.a11y_change_up, label) else stringResource(R.string.a11y_increase)
    } else {
        if (label != null) stringResource(R.string.a11y_change_down, label) else stringResource(R.string.a11y_decrease)
    }
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(32.dp)
            .pressScale(source)
            .clip(RoundedCornerShape(10.dp))
            .background(KropiColors.secondary)
            .clickable(interactionSource = source, indication = LocalIndication.current, role = Role.Button) { onClick() }
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(symbol, color = KropiColors.foreground, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun GlassCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(KropiDims.cardRadius))
            .background(KropiColors.card)
            .padding(KropiDims.cardPadding),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { content() }
    }
}

/** Port of src/components/hydration/insight-card.tsx. */
@Composable
fun InsightCard(eyebrow: String, body: String, modifier: Modifier = Modifier, title: String? = null) {
    GlassCard(modifier = modifier) {
        Text(
            eyebrow.uppercase(),
            color = KropiColors.aqua,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
        )
        if (title != null) {
            Text(title, color = KropiColors.foreground, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Text(body, color = KropiColors.mutedForeground, fontSize = 13.sp, lineHeight = 18.sp)
    }
}
