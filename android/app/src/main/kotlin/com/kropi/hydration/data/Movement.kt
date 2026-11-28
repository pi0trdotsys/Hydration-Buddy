package com.kropi.hydration.data

/**
 * Ruch poza treningami. Poziom aktywności w ustawieniach wynika ze średniej z tygodnia, więc w dzień, w którym
 * przeszedłeś znacznie więcej niż zwykle, cel byłby za niski. Liczymy to, co [steps] i [activeKcal] dzisiaj
 * PRZEKRACZAJĄ Twoją zwykłą dobę, i zamieniamy na wodę:
 *  - kroki: ok. [ML_PER_1000_STEPS] ml na każdy dodatkowy tysiąc (szybki marsz to ok. 100 kroków na minutę,
 *    a pocenie i oddech przy lekkim wysiłku to rzędu 0,3–0,6 l na godzinę),
 *  - kalorie: ok. [ML_PER_KCAL] ml na dodatkową kilokalorię (klasyczna reguła ok. 1 ml na kcal wydatku, z czego
 *    ok. 80% pochodzi z napojów — reszta z jedzenia).
 * Kroki i kalorie opisują to samo, więc bierzemy większą z dwóch wartości, nie sumę. Kroki i kalorie z samych
 * treningów odliczamy: te pokrywa osobny dodatek za trening ([Workout]).
 */
object Movement {
    const val ML_PER_1000_STEPS = 60
    const val MIN_EXTRA_STEPS = 2_000
    const val ML_PER_KCAL = 0.8f
    const val MIN_EXTRA_KCAL = 100
    const val MAX_ML = 600

    /** Dane z jednego dnia; null = Health Connect tego nie podał. */
    data class Snapshot(
        val steps: Long?,
        val stepsInWorkouts: Long?,
        val activeKcal: Double?,
        val kcalInWorkouts: Double?,
        val baselineSteps: Long?,
        val baselineKcal: Double?,
    )

    fun stepsMl(s: Snapshot): Int {
        val steps = s.steps ?: return 0
        val baseline = s.baselineSteps ?: return 0
        val extra = (steps - (s.stepsInWorkouts ?: 0L) - baseline).toInt()
        return if (extra < MIN_EXTRA_STEPS) 0 else extra * ML_PER_1000_STEPS / 1000
    }

    fun kcalMl(s: Snapshot): Int {
        val kcal = s.activeKcal ?: return 0
        val baseline = s.baselineKcal ?: return 0
        val extra = kcal - (s.kcalInWorkouts ?: 0.0) - baseline
        return if (extra < MIN_EXTRA_KCAL) 0 else (extra * ML_PER_KCAL).toInt()
    }

    /** Dodatek do dzisiejszego celu, zaokrąglony do 50 ml i ograniczony do [MAX_ML]. */
    fun bonusMl(s: Snapshot): Int =
        (Math.round(maxOf(stepsMl(s), kcalMl(s)) / 50f) * 50).coerceIn(0, MAX_ML)
}
