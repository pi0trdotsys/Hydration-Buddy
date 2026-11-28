package com.kropi.hydration.ui

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Efekty ruchu. Wszystkie szanują systemowe „Usuń animacje" / skalę animacji 0: wtedy stan od razu jest
 * końcowy, bez odliczania, konfetti i wjazdów.
 */
@Composable
fun rememberMotionEnabled(): Boolean {
    val context = LocalContext.current
    return remember {
        runCatching { Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f }.getOrDefault(true)
    }
}

/** Naciśnięcie lekko „wciska" element (skala), co daje poczucie dotyku zamiast samego rozchodzącego się koła. */
@Composable
fun Modifier.pressScale(source: MutableInteractionSource, pressedScale: Float = 0.94f): Modifier {
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "pressScale",
    )
    return this.graphicsLayer { scaleX = scale; scaleY = scale }
}

/**
 * Wartość, która „dolicza się" do [target]: za pierwszym razem od zera, potem od poprzedniej wartości. Przy
 * wyłączonych animacjach od razu równa [target].
 */
@Composable
fun rememberCountUp(target: Int, durationMs: Int = 800): Int {
    val enabled = rememberMotionEnabled()
    val value = remember { Animatable(if (enabled) 0f else target.toFloat()) }
    LaunchedEffect(target, enabled) {
        if (enabled) value.animateTo(target.toFloat(), tween(durationMs, easing = FastOutSlowInEasing))
        else value.snapTo(target.toFloat())
    }
    return value.value.toInt()
}

/** Postęp, który płynnie dojeżdża do [target] (pierścień przy pierwszym pokazaniu rośnie od zera). */
@Composable
fun rememberAnimatedProgress(target: Float, durationMs: Int = 900): Float {
    val enabled = rememberMotionEnabled()
    val value = remember { Animatable(if (enabled) 0f else target) }
    LaunchedEffect(target, enabled) {
        if (enabled) value.animateTo(target, tween(durationMs, easing = FastOutSlowInEasing)) else value.snapTo(target)
    }
    return value.value
}

/** Krótkie „puknięcie" skali przy każdej zmianie [key] — suma wzrosła, pierścień drgnął. */
@Composable
fun Modifier.pulseOnChange(key: Any): Modifier {
    val enabled = rememberMotionEnabled()
    val scale = remember { Animatable(1f) }
    var first by remember { androidx.compose.runtime.mutableStateOf(true) }
    LaunchedEffect(key) {
        if (first) { first = false; return@LaunchedEffect }
        if (enabled) {
            scale.animateTo(1.07f, tween(110))
            scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
    }
    return this.graphicsLayer { scaleX = scale.value; scaleY = scale.value }
}

/**
 * Wjazd karty przy pierwszym pokazaniu: lekkie przesunięcie z dołu i pojawienie się, z opóźnieniem zależnym od
 * miejsca na liście. Odtwarza się raz (zapamiętane przy przewijaniu), więc przewijanie w górę i w dół nie miga.
 */
@Composable
fun Modifier.enterOnShow(id: String, index: Int): Modifier {
    val enabled = rememberMotionEnabled()
    var played by rememberSaveable(id) { androidx.compose.runtime.mutableStateOf(!enabled) }
    val progress = remember { Animatable(if (played) 1f else 0f) }
    LaunchedEffect(id) {
        if (!played) {
            delay((index.coerceAtMost(8)) * 45L)
            progress.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
            played = true
        }
    }
    return this.graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 36.dp.toPx()
    }
}

private val CONFETTI = listOf(
    Color(0xFF00DFE8), Color(0xFF6D9AFF), Color(0xFFFFFFFF), Color(0xFF7DF9FF), Color(0xFFFFC857), Color(0xFFFF8A65),
)

private class Piece(val angle: Double, val speed: Float, val size: Float, val color: Color, val spin: Float, val delay: Float)

/**
 * Konfetti po zrobieniu celu: kilkadziesiąt kolorowych drobin wystrzeliwuje z góry ekranu i opada. Rysowane jednym
 * Canvasem, bez zasobów; znika po ok. 2,5 s. [burst] zwiększane o 1 uruchamia kolejny wystrzał.
 */
@Composable
fun ConfettiOverlay(burst: Int, modifier: Modifier = Modifier) {
    val enabled = rememberMotionEnabled()
    if (burst <= 0 || !enabled) return
    val pieces = remember(burst) {
        val rnd = Random(burst * 7919)
        List(70) {
            Piece(
                angle = PI / 2 + (rnd.nextDouble() - 0.5) * PI * 0.9,
                speed = 380f + rnd.nextFloat() * 620f,
                size = 6f + rnd.nextFloat() * 8f,
                color = CONFETTI[rnd.nextInt(CONFETTI.size)],
                spin = (rnd.nextFloat() - 0.5f) * 14f,
                delay = rnd.nextFloat() * 0.18f,
            )
        }
    }
    val t = remember(burst) { Animatable(0f) }
    LaunchedEffect(burst) { t.animateTo(1f, tween(2600, easing = androidx.compose.animation.core.LinearEasing)) }
    if (t.value >= 1f) return
    Canvas(modifier = modifier.fillMaxSize()) {
        val seconds = t.value * 2.6f
        val originX = size.width / 2f
        val originY = size.height * 0.18f
        val gravity = 1500f
        pieces.forEach { p ->
            val s = (seconds - p.delay).coerceAtLeast(0f)
            if (s <= 0f) return@forEach
            val x = originX + cos(p.angle).toFloat() * p.speed * s * 0.55f
            val y = originY - sin(p.angle).toFloat() * p.speed * s * 0.25f + 0.5f * gravity * s * s * 0.35f
            val alpha = (1f - t.value).coerceIn(0f, 1f).let { if (t.value < 0.75f) 1f else it * 4f }.coerceIn(0f, 1f)
            val w = p.size * density
            rotate(degrees = p.spin * seconds * 60f, pivot = Offset(x, y)) {
                drawRect(p.color.copy(alpha = alpha), topLeft = Offset(x - w / 2f, y - w / 4f), size = androidx.compose.ui.geometry.Size(w, w / 2f))
            }
        }
    }
}
