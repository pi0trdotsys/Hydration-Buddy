package com.kropi.hydration.ui

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kropi.hydration.R
import com.kropi.hydration.data.ButtonSpec
import com.kropi.hydration.data.Drink
import com.kropi.hydration.data.HydrationState
import com.kropi.hydration.data.PlanStatus
import com.kropi.hydration.data.formatMl
import com.kropi.hydration.data.plan

/**
 * Główna karta aplikacji: postęp, a zaraz pod nim logowanie w tym samym układzie co na widgecie — cztery
 * przyciski z jego ustawień, cofnięcie, pasek napojów i „＋ wpis". Wysokość rośnie z treścią (duża czcionka).
 */
@Composable
fun HomeHeroCard(
    state: HydrationState,
    onAdd: (ButtonSpec) -> Unit,
    onUndo: () -> Unit,
    onPoke: () -> Unit,
    onPickDrink: (Drink) -> Unit,
    onAddEntry: () -> Unit,
) {
    val plan = state.plan()
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(KropiColors.card)
            .padding(KropiDims.cardPadding),
    ) {
        HeroProgress(state, behind = state.isBehindSchedule && state.remaining > 0 && plan.status != PlanStatus.AFTER_HOURS, portionMl = plan.portionMl, onPoke = onPoke)
        StatusPills(state, plan)
        BottleRow(compact = false, slots = state.buttons, onAdd = onAdd, onUndo = onUndo)
        DrinkBar(selected = state.widgetDrink, onPick = onPickDrink)
        LogActions(state, onAdd, onAddEntry)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(KropiColors.background)
                .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            IntakeChartCanvas(state, modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun HeroProgress(state: HydrationState, behind: Boolean, portionMl: Int, onPoke: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(88.dp).pulseOnChange(state.total)) {
            ProgressRingCanvas(progress = state.progress.toFloat(), modifier = Modifier.fillMaxSize())
            Text(
                "${rememberCountUp((state.progress * 100).toInt(), 700)}%",
                color = KropiColors.foreground, fontSize = 18.sp, fontWeight = FontWeight.Bold,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                formatMl(rememberCountUp(state.total)),
                color = KropiColors.foreground, fontSize = 26.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp,
            )
            Text(stringResource(R.string.home_of_goal, formatMl(state.goal)), color = KropiColors.mutedForeground, fontSize = 13.sp)
            Text(
                when {
                    state.remaining <= 0 -> stringResource(R.string.preview_cel_osiagniety)
                    behind -> stringResource(R.string.w_drink_now, formatMl(portionMl))
                    else -> stringResource(R.string.w_left, formatMl(state.remaining))
                },
                color = if (behind) Color(0xFFFF8A65) else KropiColors.aqua,
                fontSize = 13.sp, fontWeight = FontWeight.Medium,
            )
        }
        val mascotDescription = stringResource(R.string.a11y_mascot)
        MascotCanvas(
            level = state.level,
            modifier = Modifier.size(64.dp).clickable(role = Role.Button) { onPoke() }.semantics { contentDescription = mascotDescription },
        )
    }
}

/**
 * Pasek napojów z widgetu: zaznaczony napój obowiązuje na najbliższe dolanie zwykłą butelką, potem wraca woda.
 * Wybór jest wspólny z widgetem.
 */
@Composable
private fun DrinkBar(selected: Drink, onPick: (Drink) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
        Drink.entries.forEach { drink ->
            val source = remember { MutableInteractionSource() }
            val description = stringResource(R.string.a11y_pick_drink, drink.label)
            val isSelected = drink == selected
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .pressScale(source)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isSelected) KropiColors.aqua.copy(alpha = 0.28f) else KropiColors.secondary)
                    .clickable(interactionSource = source, indication = LocalIndication.current, role = Role.Button) { onPick(drink) }
                    .semantics { contentDescription = description; this.selected = isSelected },
            ) {
                Text(drink.emoji, fontSize = 18.sp, maxLines = 1)
            }
        }
    }
}

/** Pod paskiem: typowa porcja wybranego napoju (gdy to nie woda) i pełny edytor wpisu. */
@Composable
private fun LogActions(state: HydrationState, onAdd: (ButtonSpec) -> Unit, onAddEntry: () -> Unit) {
    val drink = state.widgetDrink
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        if (drink != Drink.WATER) {
            val typical = state.typicalMl(drink)
            ActionButton(
                "${drink.emoji} ＋${formatMl(typical)}", KropiColors.aqua, KropiColors.background, Modifier.weight(1f),
                description = stringResource(R.string.a11y_add_drink_ml, drink.label, typical),
            ) { onAdd(ButtonSpec(null, typical)) }
        }
        ActionButton(stringResource(R.string.home_dodaj_wpis), KropiColors.secondary, KropiColors.aqua, Modifier.weight(1f), onClick = onAddEntry)
    }
}

@Composable
private fun ActionButton(
    label: String,
    container: Color,
    content: Color,
    modifier: Modifier = Modifier,
    description: String? = null,
    onClick: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .heightIn(min = 48.dp)
            .pressScale(source)
            .clip(RoundedCornerShape(14.dp))
            .background(container)
            .clickable(interactionSource = source, indication = LocalIndication.current, role = Role.Button) { onClick() }
            .semantics { if (description != null) contentDescription = description }
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(label, color = content, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}
