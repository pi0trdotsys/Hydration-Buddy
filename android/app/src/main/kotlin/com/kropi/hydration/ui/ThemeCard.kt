package com.kropi.hydration.ui

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kropi.hydration.AppTheme
import com.kropi.hydration.R

/** Wybór wyglądu aplikacji: jak w telefonie, jasny albo ciemny. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeCard() {
    val context = LocalContext.current
    val chosen = AppTheme.chosen(context)
    SectionCard(title = stringResource(R.string.settings_theme_title), subtitle = stringResource(R.string.settings_theme_sub)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                AppTheme.SYSTEM to R.string.settings_language_system,
                AppTheme.LIGHT to R.string.settings_theme_light,
                AppTheme.DARK to R.string.settings_theme_dark,
            ).forEach { (theme, label) ->
                ChipButton(stringResource(label), chosen == theme) {
                    if (chosen != theme) {
                        AppTheme.choose(context, theme)
                        (context as? Activity)?.recreate()
                    }
                }
            }
        }
    }
}
