package com.kropi.hydration.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Przy czcionce 200% to nadal 8 dp; mniejszy napis byłby nieczytelny. */
private const val SMALLEST = 4f

/**
 * Nazwa zakładki na dolnym pasku, zawsze w jednej linii. Przy dużej czcionce telefonu „Ustawienia” łamały się w połowie słowa,
 * bo każda zakładka ma stałą szerokość. Napis maleje więc tylko tyle, ile trzeba, żeby się zmieścił.
 */
@Composable
fun TabLabel(text: String, selected: Boolean, modifier: Modifier = Modifier) {
    var size by remember(text, selected, LocalDensity.current.fontScale) { mutableStateOf(11f) }
    Text(
        text,
        modifier = modifier,
        fontSize = size.sp,
        letterSpacing = 0.sp, // domyślny odstęp rośnie z czcionką i sam zabiera ok. 10 dp
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        maxLines = 1,
        softWrap = false,
        onTextLayout = { if (it.didOverflowWidth && size > SMALLEST) size -= 0.5f },
    )
}
