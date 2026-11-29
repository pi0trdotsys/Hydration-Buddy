package com.kropi.hydration.widget

import android.content.Context
import com.kropi.hydration.data.Drink
import com.kropi.hydration.data.HydrationRepository
import com.kropi.hydration.data.HydrationState
import com.kropi.hydration.data.PourAnimation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Płynne „dolewanie" na widgecie. Widget (RemoteViews) nie umie animować, więc robimy to klatkami: po dopisaniu
 * łyka kilka razy w ciągu ok. pół sekundy pokazujemy go w coraz większej części ([PourAnimation]), a liczby,
 * pierścień i wykres idą za nim, zamiast przeskoczyć od razu do końcowej wartości.
 *
 * Ułamek żyje tylko w pamięci procesu ([fraction]) — widgety i akcje działają w tym samym procesie, a po jego
 * śmierci animacja po prostu się nie odtwarza (nic nie zostaje zapisane na dysku).
 */
object WidgetPour {
    /** Trwające dolewanie: id ostatniego łyka sprzed niego i ile nowego łyka widać (0…1); null, gdy nic się nie animuje. */
    data class Pour(val afterId: Long, val fraction: Float)

    val fraction = MutableStateFlow<Pour?>(null)

    private const val FRAMES = 7
    private const val FRAME_DELAY_MS = 75L

    /** Kolejne dolania czekają na swoją kolej, żeby klatki dwóch animacji się nie mieszały. */
    private val mutex = Mutex()

    suspend fun pourAdd(context: Context, ml: Int, drink: Drink = Drink.WATER, repository: HydrationRepository = HydrationRepository(context)) {
        mutex.withLock {
            // Ustawiamy 0 PRZED zapisem, żeby widget od razu pokazał stan sprzed łyka, a nie końcowy.
            val afterId = repository.current().allIntakes.maxOfOrNull { it.id } ?: 0L
            fraction.value = Pour(afterId, 0f)
            try {
                repository.addIntake(ml, drink)
                // Gdy widget nie ma żywej sesji, pierwsze odświeżenie ją tworzy; kolejne klatki idą już przez Flow.
                updateAllWidgets(context)
                for (frame in 1 until FRAMES) {
                    delay(FRAME_DELAY_MS)
                    fraction.value = Pour(afterId, PourAnimation.easeOut(frame / FRAMES.toFloat()))
                }
                delay(FRAME_DELAY_MS)
            } finally {
                fraction.value = null
                updateAllWidgets(context)
            }
        }
    }
}

/** Stan do rysowania widgetu: prawdziwy, a w trakcie dolewania z najnowszym łykiem pokazanym częściowo. */
fun HydrationRepository.widgetState(): kotlinx.coroutines.flow.Flow<HydrationState> =
    kotlinx.coroutines.flow.combine(state, WidgetPour.fraction) { s, p -> if (p == null) s else PourAnimation.applyTo(s, p.fraction, p.afterId) }
