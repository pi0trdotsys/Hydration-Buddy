package com.kropi.hydration.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kropi.hydration.R
import com.kropi.hydration.data.ButtonSpec

/** Zmiana czterech przycisków prosto z ekranu głównego; zapis trafia też na główny widget. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ButtonsEditorSheet(initial: List<ButtonSpec>, startAt: Int, onSave: (List<ButtonSpec>) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = KropiColors.background,
        contentColor = KropiColors.foreground,
    ) { ButtonsEditor(initial, startAt, onSave, onDismiss) }
}

@Composable
internal fun ButtonsEditor(initial: List<ButtonSpec>, startAt: Int, onSave: (List<ButtonSpec>) -> Unit, onDismiss: () -> Unit) {
    var slots by remember { mutableStateOf(initial) }
    var index by remember { mutableIntStateOf(startAt.coerceIn(initial.indices)) }
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 16.dp)
            .navigationBarsPadding(),
    ) {
        SectionHeader(stringResource(R.string.home_buttons_title), stringResource(R.string.home_buttons_sub))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
            slots.forEachIndexed { i, spec ->
                ChipButton("${if (spec.isPlain) "💧" else spec.drink!!.emoji} ${spec.ml}", i == index, "${stringResource(R.string.wcfg_przycisk, i + 1)}: ${describeButton(spec)}") { index = i }
            }
        }
        SlotEditor(index + 1, slots[index]) { changed -> slots = slots.mapIndexed { i, old -> if (i == index) changed else old } }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { onSave(slots) },
                colors = ButtonDefaults.buttonColors(containerColor = KropiColors.aqua, contentColor = KropiColors.background),
                modifier = Modifier.weight(1f),
            ) { Text(stringResource(R.string.settings_zapisz), fontSize = 14.sp, fontWeight = FontWeight.Bold) }
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = KropiColors.secondary, contentColor = KropiColors.foreground),
                modifier = Modifier.weight(1f),
            ) { Text(stringResource(R.string.data_anuluj), fontSize = 14.sp) }
        }
    }
}
