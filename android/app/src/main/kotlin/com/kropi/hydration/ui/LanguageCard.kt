package com.kropi.hydration.ui

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kropi.hydration.AppLanguage
import com.kropi.hydration.R
import com.kropi.hydration.data.tr

/** Język: jak w telefonie, polski albo angielski. Tytuł jest w obu, żeby dało się go znaleźć z niewłaściwego. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LanguageCard() {
    val context = LocalContext.current
    var chosen by remember { mutableStateOf(AppLanguage.chosen(context)) }
    SectionCard(title = tr("Język · Language", "Language · Język")) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(null to stringResource(R.string.settings_language_system), "pl" to "Polski", "en" to "English").forEach { (tag, label) ->
                ChipButton(label = label, selected = chosen == tag) {
                    chosen = tag
                    AppLanguage.choose(context, tag)
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) (context as? Activity)?.recreate()
                }
            }
        }
    }
}
