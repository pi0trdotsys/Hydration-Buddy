package com.kropi.hydration.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import com.kropi.hydration.data.Intake
import com.kropi.hydration.data.Level

/**
 * Kolory, którymi rysujemy bitmapy widgetu (pierścień, maskotka, wykres). Glance sam
 * wybiera kolory tekstu i teł, ale bitmapy trzeba pomalować samemu — stąd paleta
 * przekazywana z motywu widgetu (jasny/ciemny/Material You).
 */
data class GraphicsPalette(
    val accent: Int,
    val accentDeep: Int,
    val track: Int,
    val card: Int,
    val muted: Int,
    val foreground: Int,
    val pupil: Int = 0xFF0A1F2C.toInt(),
) {
    /** Ta sama paleta z innym kolorem akcentu — np. pomarańcz, gdy jesteś za planem. */
    fun withAccent(color: Int, deep: Int) = copy(accent = color, accentDeep = deep)

    companion object {
        val DARK = GraphicsPalette(
            accent = 0xFF00DFE8.toInt(),
            accentDeep = 0xFF007BB2.toInt(),
            track = 0xFF132938.toInt(),
            card = 0xFF071A27.toInt(),
            muted = 0xFF91A9B3.toInt(),
            foreground = 0xFFEEF7FA.toInt(),
        )
        val LIGHT = GraphicsPalette(
            accent = 0xFF00B3BE.toInt(),
            accentDeep = 0xFF006FA3.toInt(),
            track = 0xFFD3E4EA.toInt(),
            card = 0xFFF3FAFC.toInt(),
            muted = 0xFF4F6A77.toInt(),
            foreground = 0xFF06202C.toInt(),
        )
    }
}

/**
 * The Glance widget API has no arbitrary Canvas/SVG rendering, so the
 * progress ring and mascot from the TS mockup (progress-ring.tsx,
 * mascot-drop.tsx — both raw <svg>) are pre-rendered to bitmaps here and
 * shown via Image(ImageProvider(bitmap)). Bottles and bar charts are plain
 * Glance boxes (see HydrationWidgetUi.kt) since those only need rectangles.
 */
object WidgetGraphics {

    private const val AQUA = 0xFF00DFE8.toInt()
    private const val AQUA_DEEP = 0xFF007BB2.toInt()
    private const val TRACK = 0xFF132938.toInt()
    private const val CARD = 0xFF071A27.toInt()

    /** Mirrors ProgressRing.tsx: a gradient arc over a flat track, starting at 12 o'clock. */
    fun progressRing(sizePx: Int, strokePx: Float, progress: Float, palette: GraphicsPalette = GraphicsPalette.DARK): Bitmap {
        val AQUA = palette.accent
        val AQUA_DEEP = palette.accentDeep
        val TRACK = palette.track
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val pad = strokePx / 2f + 2f
        val oval = RectF(pad, pad, sizePx - pad, sizePx - pad)

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokePx
            color = TRACK
        }
        canvas.drawOval(oval, trackPaint)

        val sweep = 360f * progress.coerceIn(0f, 1f)
        if (sweep > 0f) {
            val gradient = LinearGradient(
                oval.left, oval.top, oval.right, oval.bottom,
                AQUA, AQUA_DEEP, Shader.TileMode.CLAMP,
            )
            val fgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = strokePx
                strokeCap = Paint.Cap.ROUND
                shader = gradient
            }
            canvas.drawArc(oval, -90f, sweep, false, fgPaint)
        }
        return bmp
    }

    /** Mirrors mascot-drop.tsx's inline <svg> path 1:1 (viewBox -50 -55 100 110). */
    fun mascot(sizePx: Int, level: Level, palette: GraphicsPalette = GraphicsPalette.DARK): Bitmap {
        val AQUA = palette.accent
        val AQUA_DEEP = palette.accentDeep
        val CARD = palette.card
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.translate(sizePx / 2f, sizePx / 2f)
        val scale = (sizePx * 0.86f) / 104f
        canvas.scale(scale, scale)
        canvas.translate(0f, -4f) // shape's own vertical center sits at y=4, not 0

        val alpha = when (level) {
            Level.LOW -> 0.65f
            Level.MID -> 0.85f
            Level.HIGH, Level.DONE -> 1f
        }

        val body = Path().apply {
            moveTo(0f, -48f)
            cubicTo(22f, -18f, 40f, -2f, 40f, 16f)
            arcTo(RectF(-40f, -24f, 40f, 56f), 0f, 180f, false)
            cubicTo(-40f, -2f, -22f, -18f, 0f, -48f)
            close()
        }
        val bodyGradient = LinearGradient(0f, -48f, 0f, 56f, AQUA, AQUA_DEEP, Shader.TileMode.CLAMP)
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = bodyGradient
            this.alpha = (alpha * 255).toInt()
        }
        canvas.drawPath(body, bodyPaint)

        val eyeWhite = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = CARD; this.alpha = 230 }
        canvas.drawOval(RectF(-22f, -16f, -6f, 4f), eyeWhite)
        canvas.drawOval(RectF(6f, -16f, 22f, 4f), eyeWhite)

        val pupil = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.pupil }
        canvas.drawCircle(-12f, -4f, 4f, pupil)
        canvas.drawCircle(16f, -4f, 4f, pupil)

        val mouth = Path()
        val (dx1, dy1, dx2, dy2) = when (level) {
            Level.LOW -> Quad(7f, -5f, 14f, 0f)
            Level.MID -> Quad(7f, 6f, 14f, 0f)
            Level.HIGH -> Quad(8f, 9f, 16f, 0f)
            Level.DONE -> Quad(9f, 12f, 18f, 0f)
        }
        val startX = when (level) {
            Level.LOW -> -7f
            Level.MID -> -7f
            Level.HIGH -> -8f
            Level.DONE -> -9f
        }
        val startY = when (level) {
            Level.LOW -> 9f
            Level.MID -> 7f
            Level.HIGH -> 6f
            Level.DONE -> 5f
        } + 14f
        mouth.moveTo(startX, startY)
        mouth.rQuadTo(dx1, dy1, dx2, dy2)
        val mouthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            strokeCap = Paint.Cap.ROUND
            color = CARD
        }
        canvas.drawPath(mouth, mouthPaint)

        val cheek = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = CARD; this.alpha = 64 }
        canvas.drawOval(RectF(-31f, 10f, -17f, 18f), cheek)
        canvas.drawOval(RectF(19f, 10f, 33f, 18f), cheek)

        return bmp
    }

    private data class Quad(val dx1: Float, val dy1: Float, val dx2: Float, val dy2: Float)
}

/** Podpisy objętości na wykresie: łyki tuż obok siebie dostają jedną wspólną sumę zamiast zlepku liczb. */
object ChartLabels {
    data class Label(val firstX: Float, val x: Float, val y: Float, val ml: Int)

    /** [dots] w kolejności czasu. Odległość liczymy od pierwszego łyka grupy, żeby długi ciąg nie skleił całego dnia. */
    fun group(dots: List<Label>, tooClose: Float): List<Label> = dots.fold(emptyList()) { groups, dot ->
        val last = groups.lastOrNull()
        if (last != null && dot.x - last.firstX < tooClose) groups.dropLast(1) + dot.copy(firstX = last.firstX, ml = last.ml + dot.ml)
        else groups + dot
    }

    /** Środek podpisu odsunięty w lewo, gdy przecinałby go pionowy znacznik „teraz". */
    fun avoidLine(center: Float, halfWidth: Float, lineX: Float, gap: Float): Float =
        if (kotlin.math.abs(center - lineX) < halfWidth + gap) lineX - halfWidth - gap else center
}

/**
 * Wykres "ile i o której" — narastające nawodnienie w czasie.
 *
 * Zastępuje wcześniejsze anonimowe słupki, po których nie dało się odczytać
 * ani godziny, ani objętości. Rysuje: schodkową linię wypitej wody (skok =
 * jeden łyk, podpisany objętością), przerywaną linię planu (od początku do
 * końca okna picia, prosto do celu), znacznik "teraz" oraz oś godzin.
 *
 * Rysuje po gołym Canvasie (nie po bitmapie),
 * żeby ten sam kod obsłużył bitmapę dla Glance i Canvas w aplikacji.
 */
object IntakeChart {

    private const val AQUA = 0xFF00DFE8.toInt()
    private const val AQUA_SOFT = 0x4D00DFE8
    private const val AQUA_FADE = 0x0800DFE8
    private const val TRACK = 0xFF132938.toInt()
    private const val MUTED = 0xFF91A9B3.toInt()
    private const val FOREGROUND = 0xFFEEF7FA.toInt()

    fun draw(
        canvas: Canvas,
        width: Float,
        height: Float,
        density: Float,
        intakes: List<Intake>,
        goalMl: Int,
        startHour: Int,
        endHour: Int,
        nowMinutes: Int,
        palette: GraphicsPalette = GraphicsPalette.DARK,
    ) {
        if (width <= 0f || height <= 0f) return
        val AQUA = palette.accent
        val AQUA_SOFT = (palette.accent and 0x00FFFFFF) or 0x4D000000
        val AQUA_FADE = (palette.accent and 0x00FFFFFF) or 0x08000000
        val TRACK = palette.track
        val MUTED = palette.muted
        val FOREGROUND = palette.foreground

        // Im wyższy panel, tym większe podpisy — na kafelku 4×4 wykres dostaje
        // ~190 dp i przy stałych 8 sp wyglądałby jak znaczek na tle pustki.
        val scale = (height / (72f * density)).coerceIn(1f, 1.45f)
        val labelSize = 8.5f * density * scale
        val valueSize = 8f * density * scale
        val left = 1f * density
        val right = width - 1f * density
        val top = 11f * density * scale
        val bottom = height - 13f * density * scale
        if (right - left < 8f * density || bottom - top < 8f * density) return

        val nowLabel = com.kropi.hydration.data.tr("teraz", "now")
        val sorted = intakes.sortedBy { it.hour * 60 + it.minute }
        val firstMinute = sorted.firstOrNull()?.let { it.hour * 60 + it.minute }
        val lastMinute = sorted.lastOrNull()?.let { it.hour * 60 + it.minute }
        val startMinute = minOf(startHour * 60, firstMinute ?: (startHour * 60), nowMinutes)
        val endMinute = maxOf(endHour * 60, lastMinute ?: 0, nowMinutes, startMinute + 60)
        val total = sorted.sumOf { it.counted }
        val scaleMax = maxOf(goalMl, total, 1)

        fun x(minute: Int): Float =
            left + (minute - startMinute).toFloat() / (endMinute - startMinute) * (right - left)

        fun y(ml: Int): Float = bottom - (ml.toFloat() / scaleMax) * (bottom - top)

        /** Trzyma etykietę w obrysie wykresu; na bardzo wąskim kafelku centruje. */
        fun clampLabel(centerX: Float, halfWidth: Float): Float {
            val lo = left + halfWidth
            val hi = right - halfWidth
            return if (hi <= lo) (left + right) / 2f else centerX.coerceIn(lo, hi)
        }

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }

        // --- oś, siatka i linia celu ---
        linePaint.apply { color = TRACK; strokeWidth = 1f * density; pathEffect = null }
        canvas.drawLine(left, bottom, right, bottom, linePaint)
        if (bottom - top > 60f * density) {
            linePaint.alpha = 110
            for (fraction in listOf(0.25f, 0.5f, 0.75f)) {
                val gridY = y((scaleMax * fraction).toInt())
                canvas.drawLine(left, gridY, right, gridY, linePaint)
            }
            linePaint.alpha = 255
        }
        linePaint.apply { color = MUTED; alpha = 60 }
        canvas.drawLine(left, y(goalMl), right, y(goalMl), linePaint)
        linePaint.alpha = 255
        if (bottom - top > 70f * density) {
            textPaint.apply { color = MUTED; textSize = labelSize * 0.85f; textAlign = Paint.Align.RIGHT }
            canvas.drawText(com.kropi.hydration.data.tr("cel $goalMl ml", "goal $goalMl ml"), right, y(goalMl) - 3f * density, textPaint)
            textPaint.textAlign = Paint.Align.CENTER
        }

        // --- linia planu: od zera na starcie okna do celu na jego końcu ---
        linePaint.apply {
            color = MUTED
            alpha = 150
            strokeWidth = 1.2f * density
            pathEffect = android.graphics.DashPathEffect(floatArrayOf(3f * density, 3f * density), 0f)
        }
        canvas.drawLine(x(startHour * 60), y(0), x(endHour * 60), y(goalMl), linePaint)
        linePaint.pathEffect = null
        linePaint.alpha = 255

        // --- schodki faktycznie wypitej wody ---
        val stepPath = Path()
        val dots = ArrayList<ChartLabels.Label>()
        var cumulative = 0
        stepPath.moveTo(x(startMinute), y(0))
        for (intake in sorted) {
            val minute = intake.hour * 60 + intake.minute
            stepPath.lineTo(x(minute), y(cumulative))
            cumulative += intake.counted
            stepPath.lineTo(x(minute), y(cumulative))
            dots.add(ChartLabels.Label(x(minute), x(minute), y(cumulative), intake.ml))
        }
        val edgeMinute = maxOf(nowMinutes, lastMinute ?: startMinute)
        stepPath.lineTo(x(edgeMinute), y(cumulative))

        val fillPath = Path(stepPath).apply {
            lineTo(x(edgeMinute), bottom)
            lineTo(x(startMinute), bottom)
            close()
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, top, 0f, bottom, AQUA_SOFT, AQUA_FADE, Shader.TileMode.CLAMP)
        }
        canvas.drawPath(fillPath, fillPaint)
        linePaint.apply { color = AQUA; strokeWidth = 2f * density * scale; strokeCap = Paint.Cap.ROUND }
        canvas.drawPath(stepPath, linePaint)

        // --- kropka przy każdym łyku, objętość przy łyku albo grupie bliskich łyków (resztę kolizji pomijamy) ---
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AQUA }
        textPaint.apply { color = FOREGROUND; textSize = valueSize }
        var occupiedUntil = Float.NEGATIVE_INFINITY
        val nowX = x(nowMinutes.coerceIn(startMinute, endMinute))
        for (dot in dots) canvas.drawCircle(dot.x, dot.y, 2.4f * density * scale, dotPaint)
        for (group in ChartLabels.group(dots, tooClose = 12f * density * scale)) {
            val label = group.ml.toString()
            val halfWidth = textPaint.measureText(label) / 2f
            val cx = clampLabel(ChartLabels.avoidLine(clampLabel(group.x, halfWidth), halfWidth, nowX, 3f * density), halfWidth)
            if (cx - halfWidth < occupiedUntil) continue
            canvas.drawText(label, cx, (group.y - 5f * density).coerceAtLeast(valueSize), textPaint)
            occupiedUntil = cx + halfWidth + 4f * density
        }

        // --- znacznik "teraz" ---
        linePaint.apply {
            color = FOREGROUND
            alpha = 110
            strokeWidth = 1f * density
            pathEffect = android.graphics.DashPathEffect(floatArrayOf(2f * density, 3f * density), 0f)
        }
        canvas.drawLine(nowX, top - 4f * density, nowX, bottom, linePaint)
        linePaint.pathEffect = null
        linePaint.alpha = 255

        // --- oś godzin; etykieta "teraz" wypiera kolidującą godzinę ---
        val baseline = height - 2f * density
        textPaint.apply { color = MUTED; textSize = labelSize }
        val nowLabelHalf = textPaint.measureText(nowLabel) / 2f
        val spanHours = (endMinute - startMinute) / 60
        val hourStep = ((spanHours + 4) / 5).coerceAtLeast(1)
        var hour = startHour
        while (hour * 60 <= endMinute) {
            val hx = x(hour * 60)
            val label = "$hour"
            val halfWidth = textPaint.measureText(label) / 2f
            val cx = clampLabel(hx, halfWidth)
            val clashesWithNow = kotlin.math.abs(cx - nowX) < nowLabelHalf + halfWidth + 3f * density
            if (!clashesWithNow) canvas.drawText(label, cx, baseline, textPaint)
            hour += hourStep
        }
        textPaint.color = AQUA
        canvas.drawText(nowLabel, clampLabel(nowX, nowLabelHalf), baseline, textPaint)
    }
}

/**
 * Glance nie ma własnego Canvasu, więc wykres trafia na widget jako bitmapa —
 * tak samo jak pierścień postępu i maskotka.
 */
fun intakeChartBitmap(
    widthPx: Int,
    heightPx: Int,
    density: Float,
    intakes: List<Intake>,
    goalMl: Int,
    startHour: Int,
    endHour: Int,
    nowMinutes: Int,
    palette: GraphicsPalette = GraphicsPalette.DARK,
): Bitmap {
    val width = widthPx.coerceAtLeast(1)
    val height = heightPx.coerceAtLeast(1)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    IntakeChart.draw(
        canvas = Canvas(bitmap),
        width = width.toFloat(),
        height = height.toFloat(),
        density = density,
        intakes = intakes,
        goalMl = goalMl,
        startHour = startHour,
        endHour = endHour,
        nowMinutes = nowMinutes,
        palette = palette,
    )
    return bitmap
}

/** Jeden słupek tygodniowego widgetu. */
data class WeekBar(val label: String, val pct: Float, val reached: Boolean, val isToday: Boolean)

/**
 * Siedem słupków (realizacja celu w kolejnych dniach) z podpisami dni — rysowane jako bitmapa,
 * bo Glance nie ma własnego Canvasu. Dzień z osiągniętym celem jest w pełni nasycony, dzisiejszy
 * ma podpis w kolorze akcentu.
 */
fun weekBarsBitmap(widthPx: Int, heightPx: Int, density: Float, bars: List<WeekBar>, palette: GraphicsPalette): Bitmap {
    val width = widthPx.coerceAtLeast(1)
    val height = heightPx.coerceAtLeast(1)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    if (bars.isEmpty()) return bitmap
    val canvas = Canvas(bitmap)

    val labelSize = 9.5f * density
    val labelArea = labelSize + 6f * density
    val chartHeight = (height - labelArea).coerceAtLeast(8f * density)
    val slot = width.toFloat() / bars.size
    val barWidth = slot * 0.58f
    val radius = (barWidth / 2f).coerceAtMost(8f * density)

    val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.track }
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER; textSize = labelSize }

    bars.forEachIndexed { index, bar ->
        val cx = slot * index + slot / 2f
        val left = cx - barWidth / 2f
        val right = cx + barWidth / 2f
        canvas.drawRoundRect(RectF(left, 0f, right, chartHeight), radius, radius, trackPaint)

        val fraction = bar.pct.coerceIn(0f, 1f).coerceAtLeast(0.06f)
        val top = chartHeight - fraction * chartHeight
        fillPaint.color = palette.accent
        fillPaint.alpha = if (bar.reached) 255 else 130
        canvas.drawRoundRect(RectF(left, top, right, chartHeight), radius, radius, fillPaint)

        textPaint.color = if (bar.isToday) palette.accent else palette.muted
        textPaint.isFakeBoldText = bar.isToday
        canvas.drawText(bar.label, cx, height - 2f * density, textPaint)
    }
    return bitmap
}


/** Cienki pasek postępu (np. odliczanie do następnej szklanki): tor i wypełnienie od lewej. */
fun countdownBarBitmap(widthPx: Int, heightPx: Int, fraction: Float, palette: GraphicsPalette): Bitmap {
    val width = widthPx.coerceAtLeast(1)
    val height = heightPx.coerceAtLeast(1)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val radius = height / 2f
    // Tor jaśniejszy niż tło pigułki (to samo „track" jest tłem pierścienia), żeby pusty pasek było widać.
    val track = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.muted; alpha = 70 }
    canvas.drawRoundRect(RectF(0f, 0f, width.toFloat(), height.toFloat()), radius, radius, track)
    val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.accent }
    val filled = (width * fraction.coerceIn(0f, 1f)).coerceAtLeast(if (fraction > 0f) height.toFloat() else 0f).coerceAtMost(width.toFloat())
    if (filled > 0f) canvas.drawRoundRect(RectF(0f, 0f, filled, height.toFloat()), radius, radius, fill)
    return bitmap
}
