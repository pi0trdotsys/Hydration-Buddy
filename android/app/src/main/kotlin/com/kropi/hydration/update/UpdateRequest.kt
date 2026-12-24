package com.kropi.hydration.update

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Po co powiadomienie o nowej wersji otworzyło aplikację. Tylko w pamięci procesu, a nie w intencie MainActivity:
 * ten może wysłać każda aplikacja, a Android podaje go ponownie po powrocie z listy ostatnich.
 */
object UpdateRequest {
    /** Ustawienia mają przewinąć się do karty Aktualizacje. */
    var show by mutableStateOf(false)

    /** Karta ma od razu zacząć pobieranie. */
    var download by mutableStateOf(false)
}
