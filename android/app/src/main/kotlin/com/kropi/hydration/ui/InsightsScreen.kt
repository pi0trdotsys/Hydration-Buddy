package com.kropi.hydration.ui

import com.kropi.hydration.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kropi.hydration.data.DAYPART_NOTES
import com.kropi.hydration.data.Daypart
import com.kropi.hydration.data.FACTS
import com.kropi.hydration.data.Level
import com.kropi.hydration.data.MASCOT_LINES
import com.kropi.hydration.data.SELF_CARE

private val LEVEL_LABEL = mapOf(
    Level.LOW to R.string.insights_level_low,
    Level.MID to R.string.insights_level_mid,
    Level.HIGH to R.string.insights_level_high,
    Level.DONE to R.string.insights_level_done,
)

private val DAYPART_LABEL = mapOf(
    Daypart.MORNING to R.string.insights_part_morning,
    Daypart.DAY to R.string.insights_part_day,
    Daypart.EVENING to R.string.insights_part_evening,
)

/**
 * Wszystkie komunikaty, które Kropi losuje. Każda grupa jest zwinięta, dopóki jej nie otworzysz — wcześniej
 * ekran był ścianą kilkuset linijek tekstu.
 */
@Composable
fun InsightsScreen(
    /** Bieżący dzień: myśl, ciekawostka i komentarz Kropi na górze; null = sama baza treści. */
    state: com.kropi.hydration.data.HydrationState? = null,
    listState: androidx.compose.foundation.lazy.LazyListState = androidx.compose.foundation.lazy.rememberLazyListState(),
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(KropiDims.screenPadding),
        verticalArrangement = Arrangement.spacedBy(KropiDims.cardGap),
    ) {
        item {
            ScreenHeader(
                title = stringResource(R.string.insights_baza_tresci),
                subtitle = stringResource(R.string.insights_wszystkie_komunikaty_ktore_aplikacja_losuje),
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }

        if (state != null) {
            item { SectionHeader(stringResource(R.string.home_section_today_note)) }
            item { MascotSection(state) }
            item { TodayNotesCard(state) }
        }

        item {
            CollapsibleCard(stringResource(R.string.insights_section_selfcare), count = SELF_CARE.values.sumOf { it.size }.toString()) {
                Level.entries.forEach { level ->
                    GroupLabel(stringResource(LEVEL_LABEL.getValue(level)))
                    SELF_CARE.getValue(level).forEach { line -> BulletLine(line) }
                }
            }
        }
        item {
            CollapsibleCard(stringResource(R.string.insights_section_daypart), count = DAYPART_NOTES.values.sumOf { it.size }.toString()) {
                Daypart.entries.forEach { part ->
                    GroupLabel(stringResource(DAYPART_LABEL.getValue(part)))
                    DAYPART_NOTES.getValue(part).forEach { line -> BulletLine(line) }
                }
            }
        }
        item {
            CollapsibleCard(stringResource(R.string.insights_section_facts, FACTS.size), count = FACTS.size.toString()) {
                FACTS.forEachIndexed { i, fact ->
                    GroupLabel("#${(i + 1).toString().padStart(2, '0')}")
                    Text(fact, color = KropiColors.mutedForeground, fontSize = 13.sp, lineHeight = 18.sp)
                }
            }
        }
        item {
            CollapsibleCard(stringResource(R.string.insights_section_mascot), count = MASCOT_LINES.values.sumOf { it.size }.toString()) {
                Level.entries.forEach { level ->
                    MASCOT_LINES.getValue(level).forEach { line ->
                        Text(stringResource(R.string.quote_wrap, line), color = KropiColors.mutedForeground, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupLabel(text: String) {
    Text(text.uppercase(), color = KropiColors.aqua, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.padding(top = 6.dp))
}

@Composable
private fun BulletLine(text: String) {
    Text("•  $text", color = KropiColors.mutedForeground, fontSize = 13.sp, lineHeight = 18.sp)
}
