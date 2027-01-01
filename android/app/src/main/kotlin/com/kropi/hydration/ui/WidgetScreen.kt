package com.kropi.hydration.ui

import com.kropi.hydration.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kropi.hydration.data.HydrationState
import com.kropi.hydration.data.WidgetConfig
import com.kropi.hydration.data.WidgetKind

/**
 * Zakładka widgetów: najpierw jak je dodać (z krótkim opisem każdego), potem to, co Kropi zapamiętał z ich
 * ustawień (przetrwa usunięcie widgetu), na końcu podglądy trzech rozmiarów na żywych danych.
 */
@Composable
fun WidgetScreen(
    state: HydrationState,
    onAdd: (com.kropi.hydration.data.ButtonSpec) -> Unit,
    onUndo: () -> Unit,
    onPoke: () -> Unit,
    onPin: () -> Unit,
    onPinGlass: () -> Unit,
    onPinWeek: () -> Unit,
    templates: Map<WidgetKind, WidgetConfig> = emptyMap(),
    onForgetTemplates: () -> Unit = {},
    listState: androidx.compose.foundation.lazy.LazyListState = androidx.compose.foundation.lazy.rememberLazyListState(),
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(KropiDims.screenPadding),
        verticalArrangement = Arrangement.spacedBy(KropiDims.cardGap),
    ) {
        item {
            ScreenHeader(
                title = stringResource(R.string.widget_title),
                subtitle = stringResource(R.string.widget_subtitle),
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }
        item {
            SectionCard(title = stringResource(R.string.widget_add_title), spacing = 14) {
                AddWidgetRow(stringResource(R.string.widget_main_name), stringResource(R.string.widget_main_desc), onPin, primary = true)
                HairlineDivider()
                AddWidgetRow(stringResource(R.string.widget_glass_name), stringResource(R.string.widget_glass_desc), onPinGlass)
                HairlineDivider()
                AddWidgetRow(stringResource(R.string.widget_week_name), stringResource(R.string.widget_week_desc), onPinWeek)
                Text(
                    stringResource(R.string.widget_przytrzymaj_widget_na_ekranie_glownym),
                    color = KropiColors.mutedForeground, fontSize = 12.sp, lineHeight = 17.sp,
                )
            }
        }
        item { SavedWidgetSetup(templates, state.settings.bottlesMl, onForgetTemplates) }

        item {
            androidx.compose.foundation.layout.Spacer(Modifier.height(KropiDims.sectionGap - KropiDims.cardGap))
            SectionHeader(stringResource(R.string.widget_preview_title), stringResource(R.string.widget_preview_sub))
        }
        item { SizeLabel(stringResource(R.string.widget_maly)) }
        item { WidgetCard(state, WidgetVariant.SMALL, onAdd, onUndo, onPoke, Modifier.size(156.dp)) }
        item { SizeLabel(stringResource(R.string.widget_sredni)) }
        item { WidgetCard(state, WidgetVariant.MEDIUM, onAdd, onUndo, onPoke, Modifier.fillMaxWidth().height(240.dp)) }
        item { SizeLabel(stringResource(R.string.widget_duzy)) }
        item { WidgetCard(state, WidgetVariant.LARGE, onAdd, onUndo, onPoke, Modifier.fillMaxWidth().height(420.dp)) }
    }
}

@Composable
private fun AddWidgetRow(name: String, description: String, onClick: () -> Unit, primary: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(name, color = KropiColors.foreground, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(description, color = KropiColors.mutedForeground, fontSize = 12.sp, lineHeight = 16.sp)
        }
        ChipButton(stringResource(R.string.widget_add_button), primary, stringResource(R.string.widget_add_cd, name), onClick)
    }
}

/**
 * Co Kropi zapamiętał z konfiguracji widgetów. Usunięcie widgetu tego nie kasuje: nowy widget tego samego
 * rodzaju od razu dostaje te kubki i styl.
 */
@Composable
private fun SavedWidgetSetup(templates: Map<WidgetKind, WidgetConfig>, defaultBottles: List<Int>, onForget: () -> Unit) {
    SectionCard(title = stringResource(R.string.widget_saved_title), subtitle = stringResource(R.string.widget_saved_sub), spacing = 12) {
        if (templates.isEmpty()) {
            Text(stringResource(R.string.widget_saved_none, defaultBottles.joinToString(" · ")), color = KropiColors.mutedForeground, fontSize = 12.sp, lineHeight = 17.sp)
        } else {
            WidgetKind.entries.forEach { kind ->
                val config = templates[kind] ?: return@forEach
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(kindName(kind), color = KropiColors.foreground, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (kind == WidgetKind.HYDRATION) {
                            config.slots.joinToString("  ") { spec -> "${spec.drink?.emoji ?: "💧"} ${spec.ml}" } + "  ·  " + config.style.label
                        } else config.style.label,
                        color = KropiColors.mutedForeground, fontSize = 12.sp,
                    )
                }
            }
            ChipButton(stringResource(R.string.widget_saved_forget), false, onClick = onForget)
        }
    }
}

@Composable
private fun kindName(kind: WidgetKind): String = stringResource(
    when (kind) {
        WidgetKind.HYDRATION -> R.string.widget_main_name
        WidgetKind.GLASS -> R.string.widget_glass_name
        WidgetKind.WEEK -> R.string.widget_week_name
    },
)
