package de.engelcode.orbit

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Alle Farben, Schriften, Icons und Zeichen-Hilfen. Wird einmal erstellt –
 * beim Zeichnen wird nichts Neues angelegt (wichtig für flüssige FPS).
 */
class Gfx(context: Context) {

    companion object {
        /** Farben der Dimensionen 13–18: Kreiselwind, Eisleere, Doppelsonne, Zeitraffer, Spiegelsturm, Finale. */
        val DIM_EXTRA_COL = intArrayOf(0xFF80CBC4.toInt(), 0xFFB3E5FC.toInt(), 0xFFFFAB40.toInt(), 0xFFB388FF.toInt(), 0xFFE0E0E0.toInt(), 0xFFFFD740.toInt())
        /** Je Himmelskörper 72–101: Hauptfarbe, Zweitfarbe (pro Dimension 5 Körper). */
        val PROC_COL = intArrayOf(
            0xFF80CBC4.toInt(), 0xFF004D40.toInt(), 0xFF4DB6AC.toInt(), 0xFFE0F2F1.toInt(), 0xFF26A69A.toInt(), 0xFFA7FFEB.toInt(), 0xFF00897B.toInt(), 0xFFB2DFDB.toInt(), 0xFF64FFDA.toInt(), 0xFF00695C.toInt(),
            0xFFB3E5FC.toInt(), 0xFF01579B.toInt(), 0xFFE1F5FE.toInt(), 0xFF4FC3F7.toInt(), 0xFF81D4FA.toInt(), 0xFF0D47A1.toInt(), 0xFF263238.toInt(), 0xFFB3E5FC.toInt(), 0xFFFFFFFF.toInt(), 0xFF4FC3F7.toInt(),
            0xFFFFAB40.toInt(), 0xFFFF6D00.toInt(), 0xFFFFD180.toInt(), 0xFFDD2C00.toInt(), 0xFFFFE57F.toInt(), 0xFFFF9100.toInt(), 0xFFFF3D00.toInt(), 0xFFFFD740.toInt(), 0xFFFFC400.toInt(), 0xFFBF360C.toInt(),
            0xFFB388FF.toInt(), 0xFF311B92.toInt(), 0xFFD1C4E9.toInt(), 0xFF7C4DFF.toInt(), 0xFF9575CD.toInt(), 0xFFEA80FC.toInt(), 0xFF6200EA.toInt(), 0xFFB388FF.toInt(), 0xFFE040FB.toInt(), 0xFF4A148C.toInt(),
            0xFFE0E0E0.toInt(), 0xFF424242.toInt(), 0xFFFFFFFF.toInt(), 0xFF90A4AE.toInt(), 0xFFCFD8DC.toInt(), 0xFF37474F.toInt(), 0xFFB0BEC5.toInt(), 0xFFFFFFFF.toInt(), 0xFFECEFF1.toInt(), 0xFF78909C.toInt(),
            0xFFFFD740.toInt(), 0xFFFF4081.toInt(), 0xFFFFFFFF.toInt(), 0xFF26C6DA.toInt(), 0xFFFF4081.toInt(), 0xFF7C4DFF.toInt(), 0xFF64FFDA.toInt(), 0xFFFFD740.toInt(), 0xFFFFFFFF.toInt(), 0xFFFFD740.toInt()
        )
        const val BG = 0xFF070A16.toInt()
        const val PANEL = 0xFF121833.toInt()
        const val PANEL2 = 0xFF1E2650.toInt()
        const val ACCENT = 0xFF4CC9F0.toInt()
        const val VIOLET = 0xFF7B61FF.toInt()
        const val GOLD = 0xFFFFD166.toInt()
        const val ORANGE = 0xFFFF9F1C.toInt()
        const val GREEN = 0xFF2EE59D.toInt()
        const val RED = 0xFFFF4D6D.toInt()
        const val DIM = 0xFF8A93B2.toInt()
        const val WHITE = 0xFFFFFFFF.toInt()
        const val ICE = 0xFFBDE8FF.toInt()
        const val SHIELD = 0xFF5CC8FF.toInt()

        val PALETTE = intArrayOf(
            0xFF2EC4B6.toInt(), 0xFFFF6B6B.toInt(), 0xFF9B5DE5.toInt(),
            0xFFF4A261.toInt(), 0xFF4CC9F0.toInt(), 0xFFF15BB5.toInt(), ICE
        )
        const val ICE_IDX = 6

        // Icons
        const val I_PLAY = 0
        const val I_SHOP = 1
        const val I_TROPHY = 2
        const val I_CHART = 3
        const val I_GEAR = 4
        const val I_CROWN = 5
        const val I_LOCK = 6
        const val I_CHECK = 7
        const val I_SHIELD = 8
        const val I_MAGNET = 9
        const val I_HEART = 10
        const val I_INFINITY = 11
        const val I_PLUS = 12
        const val I_SOUND = 13
        const val I_MUSIC = 14
        const val I_VIBRATE = 15
        const val I_SPEED = 16
        const val I_EYE = 17
        const val I_WHEEL = 18
        const val I_TARGET = 19
        const val I_SHAKE = 20
        const val I_GLOBE = 21
        const val I_CHEST = 22
        const val I_LIST = 23
    }

    private fun font(ctx: Context, file: String, fallback: Typeface): Typeface = try {
        Typeface.createFromAsset(ctx.assets, "fonts/$file")
    } catch (_: Exception) { fallback }

    // Outfit für Deutsch/Englisch, Manrope (mit kyrillischen Buchstaben) für Russisch
    private val outfitBold = font(context, "Outfit-ExtraBold.ttf", Typeface.DEFAULT_BOLD)
    private val outfitReg = font(context, "Outfit-Medium.ttf", Typeface.DEFAULT)
    private val manropeBold = font(context, "Manrope-ExtraBold.ttf", Typeface.DEFAULT_BOLD)
    private val manropeReg = font(context, "Manrope-SemiBold.ttf", Typeface.DEFAULT)

    val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
    private val grad = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val bmp = Paint(Paint.FILTER_BITMAP_FLAG)
    private val bold = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = outfitBold }
    private val reg = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = outfitReg }

    /** Schrift passend zur Sprache wählen. */
    fun applyLanguage(lang: Int) {
        val ru = lang == L.RU
        bold.typeface = if (ru) manropeBold else outfitBold
        reg.typeface = if (ru) manropeReg else outfitReg
    }
    val rect = RectF()

    val starPath = Path().apply {
        moveTo(0f, -1f)
        quadTo(0.18f, -0.18f, 1f, 0f)
        quadTo(0.18f, 0.18f, 0f, 1f)
        quadTo(-0.18f, 0.18f, -1f, 0f)
        quadTo(-0.18f, -0.18f, 0f, -1f)
        close()
    }
    private val unitCircle = Path().apply { addCircle(0f, 0f, 1f, Path.Direction.CW) }
    private val heartPath = Path().apply {
        moveTo(0f, 0.85f)
        cubicTo(-1.25f, 0.0f, -0.9f, -1.05f, 0f, -0.45f)
        cubicTo(0.9f, -1.05f, 1.25f, 0.0f, 0f, 0.85f)
        close()
    }
    private val hexPath = Path().apply {
        for (k in 0 until 6) {
            val a = (k * 60.0 - 90.0) * kotlin.math.PI / 180.0
            val x = cos(a).toFloat(); val y = sin(a).toFloat()
            if (k == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    private val crownPath = Path().apply {
        moveTo(-1f, 0.6f); lineTo(-1f, -0.45f); lineTo(-0.5f, 0.05f); lineTo(0f, -0.75f)
        lineTo(0.5f, 0.05f); lineTo(1f, -0.45f); lineTo(1f, 0.6f); close()
    }
    private val shieldPath = Path().apply {
        moveTo(0f, -1f); lineTo(0.85f, -0.62f); lineTo(0.75f, 0.25f); quadTo(0.5f, 0.75f, 0f, 1f)
        quadTo(-0.5f, 0.75f, -0.75f, 0.25f); lineTo(-0.85f, -0.62f); close()
    }
    private val playPath = Path().apply { moveTo(-0.42f, -0.62f); lineTo(0.68f, 0f); lineTo(-0.42f, 0.62f); close() }

    private val nebulaCols = intArrayOf(0xFFF15BB5.toInt(), 0xFF7B61FF.toInt(), 0xFF4CC9F0.toInt(), 0xFFFF9F1C.toInt())
    val rainbow = IntArray(36) { Color.HSVToColor(floatArrayOf(it * 10f, 0.6f, 1f)) }

    val planetGlow = Array(PALETTE.size) { makeGlow(PALETTE[it], 0x80) }
    val starGlow = makeGlow(GOLD, 0x70)
    val holeGlow = makeGlow(0xFF7B2CBF.toInt(), 0xA0)
    val goalGlow = makeGlow(GREEN, 0x90)
    val shieldGlow = makeGlow(SHIELD, 0x90)
    val fireGlow = makeGlow(0xFFFF7A00.toInt(), 0x90)
    val whiteGlow = makeGlow(WHITE, 0x90)
    val skinGlow = Array(Skins.skins.size) { makeGlow(Skins.skins[it].glow, 0xA0) }
    private val bodyGlow = arrayOf(
        planetGlow[0], makeGlow(0xFF4C9BE8.toInt(), 0x90), makeGlow(0xFFC9CED6.toInt(), 0x70),
        makeGlow(0xFFE07A4F.toInt(), 0x80), makeGlow(0xFF9C8B78.toInt(), 0x60),
        makeGlow(0xFFE0B98A.toInt(), 0x80), makeGlow(0xFFEED9A6.toInt(), 0x80),
        makeGlow(0xFF9FE7E7.toInt(), 0x80), makeGlow(0xFF3F6BFF.toInt(), 0x90),
        makeGlow(0xFFD9C3A5.toInt(), 0x60), makeGlow(0xFF7FE7FF.toInt(), 0x90),
        makeGlow(0xFFB388FF.toInt(), 0xB0), makeGlow(0xFF7FE7FF.toInt(), 0xC0),
        makeGlow(0xFFF15BB5.toInt(), 0x90), makeGlow(0xFFFFD166.toInt(), 0xC0),
        makeGlow(0xFF9B5DE5.toInt(), 0xC0), makeGlow(0xFFFFFFFF.toInt(), 0xD0),
        makeGlow(0xFF00E5FF.toInt(), 0xB0), makeGlow(0xFFF15BB5.toInt(), 0xC0),
        makeGlow(0xFFE0F7FF.toInt(), 0x90), makeGlow(0xFF9BE564.toInt(), 0xB0),
        makeGlow(0xFF7B61FF.toInt(), 0xD0),
        makeGlow(0xFFB0BEC5.toInt(), 0x70), makeGlow(0xFF2EE5C8.toInt(), 0x90),
        makeGlow(0xFF7B2CBF.toInt(), 0x80), makeGlow(0xFF2EE5C8.toInt(), 0x70),
        makeGlow(0xFF9B5DE5.toInt(), 0xB0),
        makeGlow(0xFFFF7A00.toInt(), 0x90), makeGlow(0xFFFFB703.toInt(), 0x90),
        makeGlow(0xFFFF3D00.toInt(), 0xA0), makeGlow(0xFFFF5C8A.toInt(), 0xA0),
        makeGlow(0xFFFFFFFF.toInt(), 0xE0),
        makeGlow(0xFFBDE8FF.toInt(), 0x90), makeGlow(0xFF8FD3FF.toInt(), 0x90),
        makeGlow(0xFFE0F7FF.toInt(), 0x70), makeGlow(0xFF2EE59D.toInt(), 0xA0),
        makeGlow(0xFFBDE8FF.toInt(), 0xC0),
        makeGlow(0xFFE040FB.toInt(), 0xB0), makeGlow(0xFF00E5FF.toInt(), 0xC0),
        makeGlow(0xFF76FF03.toInt(), 0x90), makeGlow(0xFFFFFFFF.toInt(), 0xC0),
        makeGlow(0xFFE040FB.toInt(), 0xE0),
        makeGlow(0xFF64FFDA.toInt(), 0xB0), makeGlow(0xFFFFFFFF.toInt(), 0xC0), makeGlow(0xFF1DE9B6.toInt(), 0x90),
        makeGlow(0xFF00B8D4.toInt(), 0xA0), makeGlow(0xFF64FFDA.toInt(), 0xE0),
        makeGlow(0xFF7C4DFF.toInt(), 0x90), makeGlow(0xFFFF1744.toInt(), 0xA0), makeGlow(0xFFD500F9.toInt(), 0xA0),
        makeGlow(0xFF311B92.toInt(), 0xC0), makeGlow(0xFFFFFFFF.toInt(), 0xE0),
        makeGlow(0xFF90A4AE.toInt(), 0xA0), makeGlow(0xFF4FC3F7.toInt(), 0xA0), makeGlow(0xFFB0BEC5.toInt(), 0x90),
        makeGlow(0xFF4FC3F7.toInt(), 0xB0), makeGlow(0xFFECEFF1.toInt(), 0xC0),
        makeGlow(0xFFFFD54F.toInt(), 0xB0), makeGlow(0xFFFF6E40.toInt(), 0xB0), makeGlow(0xFFE040FB.toInt(), 0xB0),
        makeGlow(0xFFFFFFFF.toInt(), 0xC0), makeGlow(0xFFFFD54F.toInt(), 0xF0),
        makeGlow(0xFF80DEEA.toInt(), 0xA0), makeGlow(0xFF26C6DA.toInt(), 0xB0), makeGlow(0xFFFF8A80.toInt(), 0xA0),
        makeGlow(0xFF006064.toInt(), 0xC0), makeGlow(0xFF00E5FF.toInt(), 0xC0),
        makeGlow(0xFFFF4081.toInt(), 0xB0), makeGlow(0xFF7C4DFF.toInt(), 0xB0), makeGlow(0xFFE1BEE7.toInt(), 0xB0),
        makeGlow(0xFFFF4081.toInt(), 0xC0), makeGlow(0xFFFFFFFF.toInt(), 0xF0),
        *Array(30) { makeGlow(PROC_COL[it * 2], if (it % 5 == 4) 0xE0 else 0xA0) }
    )
    val nebulaExtra = Array(6) { d ->
        arrayOf(makeGlow(PROC_COL[d * 10], 0x40), makeGlow(PROC_COL[d * 10 + 1], 0x55), makeGlow(PROC_COL[d * 10 + 4], 0x28), makeGlow(PROC_COL[d * 10 + 6], 0x40))
    }
    val nebula5 = arrayOf(
        makeGlow(0xFF8FD3FF.toInt(), 0x40), makeGlow(0xFF1E5EFF.toInt(), 0x40),
        makeGlow(0xFFE0F7FF.toInt(), 0x25), makeGlow(0xFF4CC9F0.toInt(), 0x35)
    )
    val nebula6 = arrayOf(
        makeGlow(0xFFE040FB.toInt(), 0x45), makeGlow(0xFF00E5FF.toInt(), 0x40),
        makeGlow(0xFF76FF03.toInt(), 0x25), makeGlow(0xFF651FFF.toInt(), 0x50)
    )
    val nebula7 = arrayOf(
        makeGlow(0xFF64FFDA.toInt(), 0x40), makeGlow(0xFFFFFFFF.toInt(), 0x20),
        makeGlow(0xFF1DE9B6.toInt(), 0x35), makeGlow(0xFF00B8D4.toInt(), 0x40)
    )
    val nebula8 = arrayOf(
        makeGlow(0xFFFF1744.toInt(), 0x35), makeGlow(0xFF7C4DFF.toInt(), 0x45),
        makeGlow(0xFF311B92.toInt(), 0x60), makeGlow(0xFFD500F9.toInt(), 0x30)
    )
    val nebula9 = arrayOf(
        makeGlow(0xFF90A4AE.toInt(), 0x40), makeGlow(0xFF37474F.toInt(), 0x60),
        makeGlow(0xFF4FC3F7.toInt(), 0x30), makeGlow(0xFFB0BEC5.toInt(), 0x30)
    )
    val nebula11 = arrayOf(
        makeGlow(0xFF26C6DA.toInt(), 0x40), makeGlow(0xFF006064.toInt(), 0x60),
        makeGlow(0xFF80DEEA.toInt(), 0x28), makeGlow(0xFF1565C0.toInt(), 0x40)
    )
    val nebula12 = arrayOf(
        makeGlow(0xFFFF4081.toInt(), 0x3C), makeGlow(0xFF7C4DFF.toInt(), 0x48),
        makeGlow(0xFFE1BEE7.toInt(), 0x25), makeGlow(0xFF311B92.toInt(), 0x55)
    )
    val nebula10 = arrayOf(
        makeGlow(0xFFFFD54F.toInt(), 0x40), makeGlow(0xFFFF6E40.toInt(), 0x35),
        makeGlow(0xFFFFFFFF.toInt(), 0x25), makeGlow(0xFFE040FB.toInt(), 0x35)
    )
    val nebula4 = arrayOf(
        makeGlow(0xFFFF7A00.toInt(), 0x45), makeGlow(0xFFFF3D00.toInt(), 0x40),
        makeGlow(0xFFFFD166.toInt(), 0x30), makeGlow(0xFFB3261E.toInt(), 0x45)
    )
    val nebula3 = arrayOf(
        makeGlow(0xFF1B4D4A.toInt(), 0x60), makeGlow(0xFF2A1B4D.toInt(), 0x60),
        makeGlow(0xFF2EE5C8.toInt(), 0x20), makeGlow(0xFF3D1B4D.toInt(), 0x55)
    )
    val nebula2 = arrayOf(
        makeGlow(0xFFF15BB5.toInt(), 0x50), makeGlow(0xFF00E5FF.toInt(), 0x45),
        makeGlow(0xFF9BE564.toInt(), 0x30), makeGlow(0xFF7B61FF.toInt(), 0x45)
    )
    val nebula = arrayOf(
        makeGlow(0xFF7B2CBF.toInt(), 0x55), makeGlow(0xFF1E5EFF.toInt(), 0x45),
        makeGlow(0xFF00B4A0.toInt(), 0x35), makeGlow(0xFFF15BB5.toInt(), 0x35)
    )

    // ================================================================ Grundformen

    fun glow(c: Canvas, b: Bitmap, x: Float, y: Float, r: Float) {
        rect.set(x - r, y - r, x + r, y + r)
        c.drawBitmap(b, null, rect, bmp)
    }

    fun glowA(c: Canvas, b: Bitmap, x: Float, y: Float, r: Float, alpha: Int) {
        bmp.alpha = alpha
        glow(c, b, x, y, r)
        bmp.alpha = 255
    }

    fun circle(c: Canvas, x: Float, y: Float, r: Float, color: Int, alpha: Int = 255) {
        fill.color = color; fill.alpha = alpha
        c.drawCircle(x, y, r, fill)
    }

    fun ring(c: Canvas, x: Float, y: Float, r: Float, color: Int, width: Float, alpha: Int = 255) {
        stroke.color = color; stroke.alpha = alpha; stroke.strokeWidth = width
        c.drawCircle(x, y, r, stroke)
    }

    fun roundRect(c: Canvas, l: Float, t: Float, r: Float, b: Float, rad: Float, color: Int, alpha: Int = 255) {
        fill.color = color; fill.alpha = alpha
        rect.set(l, t, r, b)
        c.drawRoundRect(rect, rad, rad, fill)
    }

    fun strokeRoundRect(c: Canvas, l: Float, t: Float, r: Float, b: Float, rad: Float, color: Int, width: Float, alpha: Int = 255) {
        stroke.color = color; stroke.alpha = alpha; stroke.strokeWidth = width
        rect.set(l, t, r, b)
        c.drawRoundRect(rect, rad, rad, stroke)
    }

    /** Moderne Glas-Fläche. */
    fun glass(c: Canvas, l: Float, t: Float, r: Float, b: Float, rad: Float, alpha: Int = 255, border: Int = WHITE) {
        roundRect(c, l, t, r, b, rad, PANEL, (215 * alpha) / 255)
        roundRect(c, l, t, r, t + (b - t) * 0.5f, rad, WHITE, (10 * alpha) / 255)
        strokeRoundRect(c, l, t, r, b, rad, border, 2.5f, (40 * alpha) / 255)
    }

    fun gradient(l: Float, t: Float, r: Float, b: Float, c1: Int, c2: Int): Shader =
        LinearGradient(l, t, r, b, c1, c2, Shader.TileMode.CLAMP)

    fun gradRoundRect(c: Canvas, l: Float, t: Float, r: Float, b: Float, rad: Float, shader: Shader, alpha: Int = 255) {
        grad.shader = shader; grad.alpha = alpha
        rect.set(l, t, r, b)
        c.drawRoundRect(rect, rad, rad, grad)
    }

    fun gradCircle(c: Canvas, x: Float, y: Float, r: Float, shader: Shader, alpha: Int = 255) {
        grad.shader = shader; grad.alpha = alpha
        c.drawCircle(x, y, r, grad)
    }

    /** Text zeichnen. maxW > 0: Schrift wird verkleinert, falls der Text zu breit ist. */
    fun text(
        c: Canvas, s: String, x: Float, y: Float, size: Float, color: Int,
        isBold: Boolean = true, align: Paint.Align = Paint.Align.CENTER, alpha: Int = 255, maxW: Float = 0f
    ) {
        val p = if (isBold) bold else reg
        p.textSize = size
        if (maxW > 0f) {
            val w = p.measureText(s)
            if (w > maxW) p.textSize = size * maxW / w
        }
        p.color = color; p.alpha = alpha; p.textAlign = align
        c.drawText(s, x, y, p)
    }

    /** Text mit Zeichenabstand (für Überschriften). */
    fun spaced(c: Canvas, s: String, x: Float, y: Float, size: Float, color: Int, spacing: Float, alpha: Int = 255) {
        bold.letterSpacing = spacing
        text(c, s, x, y, size, color, true, Paint.Align.CENTER, alpha)
        bold.letterSpacing = 0f
    }

    fun textWidth(s: String, size: Float, isBold: Boolean = true): Float {
        val p = if (isBold) bold else reg
        p.textSize = size
        return p.measureText(s)
    }

    fun starShape(c: Canvas, x: Float, y: Float, size: Float, rotDeg: Float, color: Int, alpha: Int = 255) {
        shape(c, starPath, x, y, size, rotDeg, color, alpha)
    }

    private fun shape(c: Canvas, p: Path, x: Float, y: Float, size: Float, rotDeg: Float, color: Int, alpha: Int = 255) {
        c.save()
        c.translate(x, y)
        if (rotDeg != 0f) c.rotate(rotDeg)
        c.scale(size, size)
        fill.color = color; fill.alpha = alpha
        c.drawPath(p, fill)
        c.restore()
    }

    fun lerpColor(a: Int, b: Int, f: Float): Int {
        val r = (Color.red(a) + (Color.red(b) - Color.red(a)) * f).toInt()
        val g = (Color.green(a) + (Color.green(b) - Color.green(a)) * f).toInt()
        val bl = (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * f).toInt()
        return Color.rgb(r, g, bl)
    }

    /** Sterne-Anzeige als Pille: ★ 1234 */
    fun pill(c: Canvas, right: Float, cy: Float, label: String, icon: Int, iconColor: Int) {
        val tw = textWidth(label, 40f)
        val w = tw + 110f
        glass(c, right - w, cy - 42f, right, cy + 42f, 42f)
        if (icon < 0) starShape(c, right - w + 46f, cy, 20f, 0f, iconColor)
        else icon(c, icon, right - w + 46f, cy, 22f, iconColor)
        text(c, label, right - 32f, cy + 14f, 40f, WHITE, align = Paint.Align.RIGHT)
    }

    // ================================================================ Icons

    fun icon(c: Canvas, id: Int, x: Float, y: Float, s: Float, color: Int, alpha: Int = 255) {
        line.color = color; line.alpha = alpha; line.strokeWidth = s * 0.18f
        fill.color = color; fill.alpha = alpha
        when (id) {
            I_PLAY -> shape(c, playPath, x, y, s, 0f, color, alpha)
            I_SHOP -> {
                rect.set(x - s * 0.8f, y - s * 0.35f, x + s * 0.8f, y + s * 0.9f)
                c.drawRoundRect(rect, s * 0.18f, s * 0.18f, fill)
                rect.set(x - s * 0.42f, y - s * 0.95f, x + s * 0.42f, y + s * 0.1f)
                c.drawArc(rect, 180f, 180f, false, line)
            }
            I_TROPHY -> {
                rect.set(x - s * 0.62f, y - s * 1.05f, x + s * 0.62f, y + s * 0.25f)
                c.drawArc(rect, 0f, 180f, true, fill)
                c.drawRect(x - s * 0.62f, y - s * 0.9f, x + s * 0.62f, y - s * 0.4f, fill)
                c.drawRect(x - s * 0.12f, y + s * 0.2f, x + s * 0.12f, y + s * 0.6f, fill)
                rect.set(x - s * 0.5f, y + s * 0.6f, x + s * 0.5f, y + s * 0.85f)
                c.drawRoundRect(rect, s * 0.08f, s * 0.08f, fill)
                rect.set(x - s * 0.95f, y - s * 0.8f, x - s * 0.45f, y - s * 0.2f)
                c.drawArc(rect, 90f, 180f, false, line)
                rect.set(x + s * 0.45f, y - s * 0.8f, x + s * 0.95f, y - s * 0.2f)
                c.drawArc(rect, 270f, 180f, false, line)
            }
            I_CHART -> {
                val w = s * 0.38f
                rect.set(x - s * 0.85f, y - s * 0.1f, x - s * 0.85f + w, y + s * 0.85f); c.drawRoundRect(rect, 4f, 4f, fill)
                rect.set(x - w / 2f, y - s * 0.85f, x + w / 2f, y + s * 0.85f); c.drawRoundRect(rect, 4f, 4f, fill)
                rect.set(x + s * 0.85f - w, y - s * 0.45f, x + s * 0.85f, y + s * 0.85f); c.drawRoundRect(rect, 4f, 4f, fill)
            }
            I_GEAR -> {
                for (k in 0 until 8) {
                    c.save(); c.translate(x, y); c.rotate(k * 45f)
                    rect.set(-s * 0.2f, -s * 0.98f, s * 0.2f, -s * 0.5f)
                    c.drawRoundRect(rect, 3f, 3f, fill)
                    c.restore()
                }
                c.drawCircle(x, y, s * 0.68f, fill)
                circle(c, x, y, s * 0.28f, PANEL)
                fill.color = color; fill.alpha = alpha
            }
            I_CROWN -> shape(c, crownPath, x, y, s, 0f, color, alpha)
            I_LOCK -> {
                rect.set(x - s * 0.7f, y - s * 0.15f, x + s * 0.7f, y + s * 0.9f)
                c.drawRoundRect(rect, s * 0.15f, s * 0.15f, fill)
                rect.set(x - s * 0.45f, y - s * 0.9f, x + s * 0.45f, y + s * 0.1f)
                c.drawArc(rect, 180f, 180f, false, line)
                c.drawLine(x - s * 0.45f, y - s * 0.4f, x - s * 0.45f, y - s * 0.15f, line)
                c.drawLine(x + s * 0.45f, y - s * 0.4f, x + s * 0.45f, y - s * 0.15f, line)
            }
            I_CHECK -> {
                line.strokeWidth = s * 0.25f
                c.drawLine(x - s * 0.7f, y, x - s * 0.2f, y + s * 0.5f, line)
                c.drawLine(x - s * 0.2f, y + s * 0.5f, x + s * 0.75f, y - s * 0.55f, line)
            }
            I_SHIELD -> shape(c, shieldPath, x, y, s, 0f, color, alpha)
            I_MAGNET -> {
                line.strokeWidth = s * 0.42f; line.strokeCap = Paint.Cap.BUTT
                rect.set(x - s * 0.65f, y - s * 0.55f, x + s * 0.65f, y + s * 0.75f)
                c.drawArc(rect, 0f, 180f, false, line)
                c.drawLine(x - s * 0.65f, y + s * 0.1f, x - s * 0.65f, y - s * 0.55f, line)
                c.drawLine(x + s * 0.65f, y + s * 0.1f, x + s * 0.65f, y - s * 0.55f, line)
                line.color = WHITE; line.alpha = alpha
                c.drawLine(x - s * 0.65f, y - s * 0.55f, x - s * 0.65f, y - s * 0.9f, line)
                c.drawLine(x + s * 0.65f, y - s * 0.55f, x + s * 0.65f, y - s * 0.9f, line)
                line.strokeCap = Paint.Cap.ROUND
            }
            I_HEART -> shape(c, heartPath, x, y, s, 0f, color, alpha)
            I_INFINITY -> {
                line.strokeWidth = s * 0.2f
                rect.set(x - s * 0.95f, y - s * 0.45f, x, y + s * 0.45f); c.drawOval(rect, line)
                rect.set(x, y - s * 0.45f, x + s * 0.95f, y + s * 0.45f); c.drawOval(rect, line)
            }
            I_PLUS -> {
                line.strokeWidth = s * 0.3f
                c.drawLine(x - s * 0.6f, y, x + s * 0.6f, y, line)
                c.drawLine(x, y - s * 0.6f, x, y + s * 0.6f, line)
            }
            I_SOUND -> {
                c.drawRect(x - s * 0.8f, y - s * 0.3f, x - s * 0.4f, y + s * 0.3f, fill)
                line.strokeWidth = s * 0.16f
                c.drawLine(x - s * 0.4f, y - s * 0.3f, x + s * 0.05f, y - s * 0.75f, line)
                c.drawLine(x + s * 0.05f, y - s * 0.75f, x + s * 0.05f, y + s * 0.75f, line)
                c.drawLine(x + s * 0.05f, y + s * 0.75f, x - s * 0.4f, y + s * 0.3f, line)
                rect.set(x - s * 0.1f, y - s * 0.55f, x + s * 0.65f, y + s * 0.55f)
                c.drawArc(rect, -45f, 90f, false, line)
                rect.set(x - s * 0.1f, y - s * 0.9f, x + s * 0.95f, y + s * 0.9f)
                c.drawArc(rect, -45f, 90f, false, line)
            }
            I_MUSIC -> {
                c.drawCircle(x - s * 0.45f, y + s * 0.55f, s * 0.3f, fill)
                c.drawCircle(x + s * 0.55f, y + s * 0.35f, s * 0.3f, fill)
                line.strokeWidth = s * 0.16f
                c.drawLine(x - s * 0.18f, y + s * 0.55f, x - s * 0.18f, y - s * 0.7f, line)
                c.drawLine(x + s * 0.82f, y + s * 0.35f, x + s * 0.82f, y - s * 0.9f, line)
                line.strokeWidth = s * 0.28f
                c.drawLine(x - s * 0.18f, y - s * 0.7f, x + s * 0.82f, y - s * 0.9f, line)
            }
            I_VIBRATE -> {
                rect.set(x - s * 0.35f, y - s * 0.75f, x + s * 0.35f, y + s * 0.75f)
                c.drawRoundRect(rect, s * 0.12f, s * 0.12f, fill)
                line.strokeWidth = s * 0.14f
                c.drawLine(x - s * 0.62f, y - s * 0.4f, x - s * 0.62f, y + s * 0.4f, line)
                c.drawLine(x + s * 0.62f, y - s * 0.4f, x + s * 0.62f, y + s * 0.4f, line)
                c.drawLine(x - s * 0.88f, y - s * 0.22f, x - s * 0.88f, y + s * 0.22f, line)
                c.drawLine(x + s * 0.88f, y - s * 0.22f, x + s * 0.88f, y + s * 0.22f, line)
            }
            I_SPEED -> {
                line.strokeWidth = s * 0.16f
                rect.set(x - s * 0.9f, y - s * 0.8f, x + s * 0.9f, y + s * 1.0f)
                c.drawArc(rect, 180f, 180f, false, line)
                c.drawLine(x, y + s * 0.1f, x + s * 0.45f, y - s * 0.45f, line)
                c.drawCircle(x, y + s * 0.1f, s * 0.14f, fill)
            }
            I_WHEEL -> {
                line.strokeWidth = s * 0.16f
                c.drawCircle(x, y, s * 0.85f, line.apply { style = Paint.Style.STROKE })
                for (k in 0 until 4) {
                    val a = k * 0.785f
                    c.drawLine(x - cos(a) * s * 0.85f, y - sin(a) * s * 0.85f, x + cos(a) * s * 0.85f, y + sin(a) * s * 0.85f, line)
                }
                c.drawCircle(x, y, s * 0.25f, fill)
            }
            I_TARGET -> {
                line.strokeWidth = s * 0.16f
                c.drawCircle(x, y, s * 0.85f, line)
                c.drawCircle(x, y, s * 0.5f, line)
                c.drawCircle(x, y, s * 0.18f, fill)
            }
            I_SHAKE -> {
                line.strokeWidth = s * 0.14f
                rect.set(x - s * 0.5f, y - s * 0.7f, x + s * 0.5f, y + s * 0.7f)
                c.save(); c.rotate(-12f, x, y); c.drawRoundRect(rect, s * 0.12f, s * 0.12f, line); c.restore()
                c.drawLine(x - s * 0.9f, y - s * 0.5f, x - s * 0.75f, y - s * 0.2f, line)
                c.drawLine(x + s * 0.9f, y + s * 0.5f, x + s * 0.75f, y + s * 0.2f, line)
            }
            I_CHEST -> {
                rect.set(x - s * 0.9f, y - s * 0.1f, x + s * 0.9f, y + s * 0.8f)
                c.drawRoundRect(rect, s * 0.12f, s * 0.12f, fill)
                rect.set(x - s * 0.9f, y - s * 0.75f, x + s * 0.9f, y + s * 0.2f)
                c.drawArc(rect, 180f, 180f, true, fill)
                fill.color = PANEL; fill.alpha = alpha
                c.drawRect(x - s * 0.9f, y - s * 0.12f, x + s * 0.9f, y + s * 0.02f, fill)
                c.drawRect(x - s * 0.15f, y - s * 0.25f, x + s * 0.15f, y + s * 0.2f, fill)
                fill.color = color
            }
            I_LIST -> {
                line.strokeWidth = s * 0.18f
                for (k in -1..1) {
                    c.drawCircle(x - s * 0.7f, y + k * s * 0.6f, s * 0.13f, fill)
                    c.drawLine(x - s * 0.35f, y + k * s * 0.6f, x + s * 0.85f, y + k * s * 0.6f, line)
                }
            }
            I_GLOBE -> {
                line.strokeWidth = s * 0.14f
                c.drawCircle(x, y, s * 0.85f, line)
                rect.set(x - s * 0.38f, y - s * 0.85f, x + s * 0.38f, y + s * 0.85f)
                c.drawOval(rect, line)
                c.drawLine(x - s * 0.85f, y, x + s * 0.85f, y, line)
            }
            I_EYE -> {
                line.strokeWidth = s * 0.14f
                rect.set(x - s * 0.95f, y - s * 0.55f, x + s * 0.95f, y + s * 0.55f)
                c.drawOval(rect, line)
                c.drawCircle(x, y, s * 0.3f, fill)
            }
        }
    }

    // ================================================================ Planeten

    private fun shade(c: Canvas, x: Float, y: Float, r: Float, col: Int) {
        circle(c, x + r * 0.18f, y + r * 0.18f, r * 0.82f, Color.BLACK, 50)
        circle(c, x - r * 0.06f, y - r * 0.06f, r * 0.80f, col)
    }

    private fun highlight(c: Canvas, x: Float, y: Float, r: Float) {
        circle(c, x - r * 0.35f, y - r * 0.35f, r * 0.22f, Color.WHITE, 60)
    }

    fun drawPlanet(c: Canvas, type: Int, colorIdx: Int, x: Float, y: Float, r: Float, reduced: Boolean) {
        val col = PALETTE[colorIdx]
        if (!reduced) glow(c, planetGlow[colorIdx], x, y, r * 2.3f)
        if (type == 2) ringBack(c, x, y, r, lighten(col), -18f)
        circle(c, x, y, r, col)
        shade(c, x, y, r, col)
        if (type == 1) {
            line.color = Color.WHITE; line.alpha = 110; line.strokeWidth = 4f
            c.drawLine(x - r * 0.5f, y - r * 0.2f, x + r * 0.1f, y + r * 0.45f, line)
            c.drawLine(x + r * 0.1f, y - r * 0.55f, x + r * 0.45f, y + r * 0.1f, line)
        }
        highlight(c, x, y, r)
        if (type == 2) ringFront(c, x, y, r, lighten(col), -18f)
    }

    private fun lighten(col: Int) = lerpColor(col, Color.WHITE, 0.45f)

    private fun ringBack(c: Canvas, x: Float, y: Float, r: Float, col: Int, rot: Float) {
        c.save(); c.translate(x, y); c.rotate(rot)
        stroke.color = col; stroke.alpha = 170; stroke.strokeWidth = r * 0.12f
        rect.set(-r * 1.75f, -r * 0.45f, r * 1.75f, r * 0.45f)
        c.drawArc(rect, 180f, 180f, false, stroke)
        c.restore()
    }

    private fun ringFront(c: Canvas, x: Float, y: Float, r: Float, col: Int, rot: Float) {
        c.save(); c.translate(x, y); c.rotate(rot)
        stroke.color = col; stroke.alpha = 220; stroke.strokeWidth = r * 0.12f
        rect.set(-r * 1.75f, -r * 0.45f, r * 1.75f, r * 0.45f)
        c.drawArc(rect, 0f, 180f, false, stroke)
        c.restore()
    }

    private fun banded(c: Canvas, x: Float, y: Float, r: Float, base: Int, b1: Int, b2: Int, spot: Int) {
        c.save()
        c.translate(x, y); c.scale(r, r)
        c.clipPath(unitCircle)
        fill.color = base; fill.alpha = 255
        c.drawRect(-1f, -1f, 1f, 1f, fill)
        fill.color = b1
        c.drawRect(-1f, -0.55f, 1f, -0.38f, fill)
        c.drawRect(-1f, 0.05f, 1f, 0.22f, fill)
        c.drawRect(-1f, 0.5f, 1f, 0.62f, fill)
        fill.color = b2
        c.drawRect(-1f, -0.2f, 1f, -0.08f, fill)
        c.drawRect(-1f, 0.32f, 1f, 0.42f, fill)
        if (spot != 0) {
            fill.color = spot; fill.alpha = 220
            rect.set(0.15f, 0.12f, 0.55f, 0.32f)
            c.drawOval(rect, fill)
        }
        fill.color = Color.BLACK; fill.alpha = 45
        c.drawCircle(0.22f, 0.22f, 0.9f, fill)
        c.restore()
        highlight(c, x, y, r)
    }

    /** Echte Himmelskörper der Reise. */
    fun drawBody(c: Canvas, body: Int, x: Float, y: Float, r: Float, t: Float, reduced: Boolean) {
        if (!reduced && body != Levels.B_ANDROMEDA) glow(c, bodyGlow[body], x, y, r * 2.2f)
        when (body) {
            Levels.B_EARTH -> {
                ring(c, x, y, r * 1.06f, 0xFF8FD3FF.toInt(), r * 0.08f, 120)
                circle(c, x, y, r, 0xFF2B6CB0.toInt())
                val g = 0xFF3FA34D.toInt()
                circle(c, x - r * 0.32f, y - r * 0.18f, r * 0.36f, g)
                circle(c, x - r * 0.12f, y - r * 0.42f, r * 0.22f, g)
                circle(c, x + r * 0.30f, y + r * 0.30f, r * 0.30f, g)
                circle(c, x + r * 0.45f, y - r * 0.30f, r * 0.16f, g)
                circle(c, x - r * 0.2f, y + r * 0.5f, r * 0.2f, Color.WHITE, 130)
                circle(c, x + r * 0.1f, y - r * 0.05f, r * 0.14f, Color.WHITE, 110)
                circle(c, x + r * 0.2f, y + r * 0.2f, r * 0.85f, Color.BLACK, 35)
                highlight(c, x, y, r)
            }
            Levels.B_MOON -> {
                val col = 0xFFC9CED6.toInt()
                circle(c, x, y, r, col); shade(c, x, y, r, col)
                val cr = 0xFF9AA0AA.toInt()
                circle(c, x - r * 0.3f, y - r * 0.25f, r * 0.2f, cr)
                circle(c, x + r * 0.3f, y + r * 0.15f, r * 0.26f, cr)
                circle(c, x - r * 0.1f, y + r * 0.45f, r * 0.12f, cr)
                circle(c, x + r * 0.35f, y - r * 0.4f, r * 0.1f, cr)
                highlight(c, x, y, r)
            }
            Levels.B_MARS -> {
                val col = 0xFFD9653B.toInt()
                circle(c, x, y, r, col); shade(c, x, y, r, col)
                val dk = 0xFFA8432A.toInt()
                circle(c, x - r * 0.25f, y + r * 0.1f, r * 0.3f, dk, 160)
                circle(c, x + r * 0.35f, y - r * 0.1f, r * 0.2f, dk, 160)
                circle(c, x, y - r * 0.82f, r * 0.17f, Color.WHITE, 220)
                highlight(c, x, y, r)
            }
            Levels.B_CERES -> {
                val col = 0xFF8D7B68.toInt()
                circle(c, x, y, r, col); shade(c, x, y, r, col)
                val cr = 0xFF6B5B4B.toInt()
                circle(c, x - r * 0.3f, y - r * 0.2f, r * 0.22f, cr)
                circle(c, x + r * 0.28f, y + r * 0.3f, r * 0.18f, cr)
                highlight(c, x, y, r)
                for (k in 0 until 7) {
                    val a = t * 0.6f + k * 0.8976f
                    val d = r * (1.45f + 0.12f * sin(k * 2.1f))
                    circle(c, x + cos(a) * d, y + sin(a) * d * 0.55f, r * (0.07f + 0.03f * (k % 3)), 0xFFA89A88.toInt())
                }
            }
            Levels.B_JUPITER -> banded(c, x, y, r, 0xFFD8B48A.toInt(), 0xFFB5835A.toInt(), 0xFFEFDCBB.toInt(), 0xFFC1440E.toInt())
            Levels.B_SATURN -> {
                ringBack(c, x, y, r, 0xFFF5E6C4.toInt(), -18f)
                banded(c, x, y, r, 0xFFE3C98F.toInt(), 0xFFC9A96E.toInt(), 0xFFF2E2B8.toInt(), 0)
                ringFront(c, x, y, r, 0xFFF5E6C4.toInt(), -18f)
            }
            Levels.B_URANUS -> {
                ringBack(c, x, y, r, 0xFFDFFFFF.toInt(), 80f)
                val col = 0xFF9FE7E7.toInt()
                circle(c, x, y, r, col); shade(c, x, y, r, col)
                circle(c, x, y - r * 0.2f, r * 0.55f, Color.WHITE, 40)
                highlight(c, x, y, r)
                ringFront(c, x, y, r, 0xFFDFFFFF.toInt(), 80f)
            }
            Levels.B_NEPTUNE -> {
                banded(c, x, y, r, 0xFF3F6BFF.toInt(), 0xFF2E50D0.toInt(), 0xFF6C8CFF.toInt(), 0xFF1B2F8A.toInt())
            }
            Levels.B_PLUTO -> {
                val col = 0xFFB89F84.toInt()
                circle(c, x, y, r, col); shade(c, x, y, r, col)
                val light = 0xFFF0E2CF.toInt()
                circle(c, x + r * 0.05f, y + r * 0.15f, r * 0.3f, light)
                circle(c, x + r * 0.35f, y + r * 0.15f, r * 0.3f, light)
                circle(c, x + r * 0.2f, y + r * 0.38f, r * 0.24f, light)
                highlight(c, x, y, r)
            }
            Levels.B_COMET -> {
                // Schweif nach rechts oben
                for (k in 6 downTo 1) {
                    val d = k * r * 0.45f
                    circle(c, x + d, y - d * 0.6f, r * (1f - k * 0.11f), 0xFF7FE7FF.toInt(), 30 + (6 - k) * 12)
                }
                val col = 0xFFD7F3FF.toInt()
                circle(c, x, y, r * 0.8f, col)
                shade(c, x, y, r * 0.8f, col)
                circle(c, x - r * 0.2f, y + r * 0.1f, r * 0.15f, 0xFF9CC6D8.toInt())
                highlight(c, x, y, r * 0.8f)
            }
            Levels.B_ANDROMEDA -> drawGalaxy(c, x, y, r, t, 0xFFB388FF.toInt(), 0xFFFFD6F0.toInt(), reduced)
            Levels.B_PULSAR -> drawPulsar(c, x, y, r, t, 0xFF7FE7FF.toInt())
            Levels.B_NEBULA -> {
                val cols = nebulaCols
                for (k in 0 until 9) {
                    val a = k * 0.7f + t * 0.15f
                    val d = r * (0.25f + 0.55f * ((k * 37) % 10) / 10f)
                    circle(c, x + cos(a) * d, y + sin(a) * d * 0.8f, r * (0.45f - k * 0.025f), cols[k % 4], 70)
                }
                for (k in 0 until 6) circle(c, x + cos(k * 1.9f) * r * 0.6f, y + sin(k * 2.3f) * r * 0.5f, r * 0.05f, Color.WHITE, 220)
                circle(c, x, y, r * 0.18f, Color.WHITE, 200)
            }
            Levels.B_QUASAR -> {
                // Jets nach oben und unten
                for (k in 1..6) {
                    val f = k / 6f
                    val w = r * (0.32f - f * 0.2f)
                    circle(c, x, y - r * f * 1.7f, w, 0xFFFFD166.toInt(), (200 - f * 160).toInt())
                    circle(c, x, y + r * f * 1.7f, w, 0xFFFFD166.toInt(), (200 - f * 160).toInt())
                }
                c.save(); c.translate(x, y); c.scale(1f, 0.32f)
                for (k in 0 until 3) ring(c, 0f, 0f, r * (0.6f + k * 0.18f), 0xFFFF9F1C.toInt(), r * 0.12f, 200 - k * 50)
                c.restore()
                circle(c, x, y, r * 0.3f, Color.WHITE)
            }
            Levels.B_BLACKHOLE -> {
                c.save(); c.translate(x, y); c.rotate(-15f); c.scale(1f, 0.35f)
                for (k in 0 until 4) ring(c, 0f, 0f, r * (0.75f + k * 0.17f), lerpColor(0xFFFFD166.toInt(), 0xFF9B5DE5.toInt(), k / 3f), r * 0.14f, 230 - k * 40)
                c.restore()
                circle(c, x, y, r * 0.55f, Color.BLACK)
                ring(c, x, y, r * 0.58f, 0xFFFFD166.toInt(), r * 0.05f, 220)
                c.save(); c.translate(x, y); c.rotate(-15f); c.scale(1f, 0.35f)
                stroke.color = 0xFFFFE8A3.toInt(); stroke.alpha = 240; stroke.strokeWidth = r * 0.14f
                rect.set(-r * 0.75f, -r * 0.75f, r * 0.75f, r * 0.75f)
                c.drawArc(rect, 0f, 180f, false, stroke)
                c.restore()
            }
            Levels.B_BIGBANG -> {
                for (k in 0 until 24) {
                    val a = k * 0.2618f + t * 0.3f
                    val len = r * (0.9f + 0.35f * sin(t * 3f + k))
                    line.color = rainbow[(k * 3) % 36]; line.alpha = 200; line.strokeWidth = r * 0.06f
                    c.drawLine(x + cos(a) * r * 0.3f, y + sin(a) * r * 0.3f, x + cos(a) * len, y + sin(a) * len, line)
                }
                circle(c, x, y, r * 0.42f, 0xFFFFD166.toInt())
                circle(c, x, y, r * 0.3f, Color.WHITE)
            }
            Levels.B_CRYSTAL -> {
                for (k in 0 until 6) {
                    val a = k * 1.047f + t * 0.3f
                    shape(c, hexPath, x + cos(a) * r * 0.55f, y + sin(a) * r * 0.55f, r * 0.42f, t * 20f + k * 10f, 0xFF7FE7FF.toInt(), 170)
                }
                shape(c, hexPath, x, y, r * 0.6f, -t * 25f, 0xFFE0F7FF.toInt())
                shape(c, hexPath, x, y, r * 0.3f, t * 40f, Color.WHITE)
            }
            Levels.B_NEONSTAR -> {
                for (k in 0 until 3) ring(c, x, y, r * (0.7f + k * 0.2f) + sin(t * 3f + k) * 6f, 0xFFF15BB5.toInt(), r * 0.05f, 200 - k * 50)
                starShape(c, x, y, r * 0.75f, t * 40f, 0xFFF15BB5.toInt())
                starShape(c, x, y, r * 0.45f, -t * 60f, Color.WHITE)
            }
            Levels.B_MIRROR -> {
                circle(c, x, y, r, 0xFFE0F7FF.toInt())
                c.save(); c.clipRect(x, y - r - 2f, x + r + 2f, y + r + 2f)
                circle(c, x, y, r, 0xFF2A2F5A.toInt())
                c.restore()
                circle(c, x - r * 0.4f, y - r * 0.3f, r * 0.2f, 0xFF9AA6C8.toInt())
                circle(c, x + r * 0.4f, y - r * 0.3f, r * 0.2f, 0xFFB8C3E6.toInt())
                line.color = Color.WHITE; line.alpha = 230; line.strokeWidth = r * 0.05f
                c.drawLine(x, y - r * 1.15f, x, y + r * 1.15f, line)
                ring(c, x, y, r, 0xFF9BE564.toInt(), r * 0.05f, 200)
            }
            Levels.B_VORTEX -> {
                drawGalaxy(c, x, y, r, t * 2f, 0xFF9BE564.toInt(), 0xFFE0FFE0.toInt(), true)
                line.color = Color.WHITE; line.alpha = 230; line.strokeWidth = r * 0.06f
                c.drawLine(x, y, x + cos(t * 2f) * r * 0.45f, y + sin(t * 2f) * r * 0.45f, line)
                c.drawLine(x, y, x + cos(t * 0.3f) * r * 0.3f, y + sin(t * 0.3f) * r * 0.3f, line)
            }
            Levels.B_GATE -> {
                circle(c, x, y, r * 0.8f, Color.BLACK)
                stroke.strokeWidth = r * 0.12f
                rect.set(x - r * 0.9f, y - r * 0.9f, x + r * 0.9f, y + r * 0.9f)
                for (k in 0 until 12) {
                    stroke.color = rainbow[(k * 3 + (t * 20f).toInt()) % 36]; stroke.alpha = 230
                    c.drawArc(rect, t * 90f + k * 30f, 22f, false, stroke)
                }
                drawGalaxy(c, x, y, r * 0.55f, -t * 3f, 0xFF7B61FF.toInt(), Color.WHITE, true)
            }
            Levels.B_EMBER -> {
                circle(c, x, y, r, 0xFF8A2A00.toInt())
                for (k in 0 until 7) {
                    val a = k * 0.9f + t * 0.4f
                    circle(c, x + cos(a) * r * 0.45f, y + sin(a) * r * 0.45f, r * (0.18f + 0.06f * sin(t * 3f + k)), 0xFFFF7A00.toInt(), 200)
                }
                circle(c, x, y, r * 0.35f, 0xFFFFD166.toInt())
                highlight(c, x, y, r)
            }
            Levels.B_STORMEYE -> {
                c.save(); c.translate(x, y); c.rotate(t * 60f)
                for (k in 0 until 3) {
                    stroke.color = lerpColor(0xFFFF9F1C.toInt(), 0xFFFFE0B2.toInt(), k / 2f); stroke.alpha = 220; stroke.strokeWidth = r * 0.12f
                    rect.set(-r * (0.4f + k * 0.25f), -r * (0.4f + k * 0.25f), r * (0.4f + k * 0.25f), r * (0.4f + k * 0.25f))
                    c.drawArc(rect, k * 70f, 220f, false, stroke)
                }
                c.restore()
                circle(c, x, y, r * 0.22f, Color.WHITE)
            }
            Levels.B_FIRERING -> {
                for (k in 0 until 18) {
                    val a = k * 0.349f + t
                    val fl = 1f + 0.25f * sin(t * 8f + k * 1.7f)
                    circle(c, x + cos(a) * r * 0.85f, y + sin(a) * r * 0.85f, r * 0.16f * fl, if (k % 2 == 0) 0xFFFF7A00.toInt() else 0xFFFFD166.toInt(), 220)
                }
                circle(c, x, y, r * 0.55f, 0xFF2A0F05.toInt())
                ring(c, x, y, r * 0.55f, 0xFFFF3D00.toInt(), r * 0.06f)
            }
            Levels.B_PHOENIX -> {
                drawGalaxy(c, x, y, r, t * 1.5f, 0xFFFF7A00.toInt(), 0xFFFFE0B2.toInt(), true)
                starShape(c, x, y, r * 0.45f, t * 50f, 0xFFFFD166.toInt(), 220)
            }
            Levels.B_FROSTSTAR -> {
                for (k in 0 until 6) {
                    val a = k * 1.0472f + t * 0.3f
                    line.color = 0xFFE0F7FF.toInt(); line.alpha = 230; line.strokeWidth = r * 0.07f
                    c.drawLine(x, y, x + cos(a) * r, y + sin(a) * r, line)
                    circle(c, x + cos(a) * r * 0.65f, y + sin(a) * r * 0.65f, r * 0.1f, 0xFFBDE8FF.toInt())
                }
                circle(c, x, y, r * 0.35f, 0xFFBDE8FF.toInt())
                circle(c, x, y, r * 0.18f, Color.WHITE)
            }
            Levels.B_ICEGIANT -> {
                val col = 0xFF6FB7E8.toInt()
                circle(c, x, y, r, col); shade(c, x, y, r, col)
                for (k in 0 until 3) circle(c, x - r * 0.4f + k * r * 0.4f, y - r * 0.3f + k * r * 0.25f, r * 0.22f, 0xFFBDE8FF.toInt(), 150)
                ring(c, x, y, r * 1.08f, 0xFFE0F7FF.toInt(), r * 0.05f, 150)
                highlight(c, x, y, r)
            }
            Levels.B_GLACIER -> {
                val col = 0xFFDDEFFA.toInt()
                circle(c, x, y, r, col); shade(c, x, y, r, col)
                line.color = 0xFF8FD3FF.toInt(); line.alpha = 200; line.strokeWidth = r * 0.04f
                c.drawLine(x - r * 0.6f, y - r * 0.2f, x + r * 0.1f, y + r * 0.1f, line)
                c.drawLine(x + r * 0.1f, y + r * 0.1f, x + r * 0.5f, y - r * 0.4f, line)
                c.drawLine(x - r * 0.2f, y + r * 0.5f, x + r * 0.3f, y + r * 0.3f, line)
                highlight(c, x, y, r)
            }
            Levels.B_AURORA -> {
                val col = 0xFF173A5E.toInt()
                circle(c, x, y, r, col)
                for (k in 0 until 4) {
                    val yy = y - r * 0.5f + k * r * 0.3f
                    val w = r * (0.9f - kotlin.math.abs(k - 1.5f) * 0.25f)
                    val cc = if (k % 2 == 0) 0xFF2EE59D.toInt() else 0xFF7B61FF.toInt()
                    rect.set(x - w + sin(t * 2f + k) * r * 0.1f, yy - r * 0.08f, x + w + sin(t * 2f + k) * r * 0.1f, yy + r * 0.08f)
                    fill.color = cc; fill.alpha = 170
                    c.drawOval(rect, fill)
                }
                ring(c, x, y, r, 0xFF2EE59D.toInt(), r * 0.05f, 180)
            }
            Levels.B_ICECROWN -> {
                circle(c, x, y, r * 0.75f, 0xFF8FD3FF.toInt())
                for (k in 0 until 8) {
                    val a = k * 0.7854f - t * 0.4f
                    starShape(c, x + cos(a) * r * 0.85f, y + sin(a) * r * 0.85f, r * 0.2f, t * 40f, 0xFFE0F7FF.toInt(), 230)
                }
                starShape(c, x, y, r * 0.45f, t * 30f, Color.WHITE, 230)
            }
            Levels.B_HYPERGATE -> {
                for (k in 0 until 4) {
                    val f = ((t * 0.6f + k / 4f) % 1f)
                    ring(c, x, y, r * (1.1f - f * 0.8f), if (k % 2 == 0) 0xFFE040FB.toInt() else 0xFF00E5FF.toInt(), r * 0.06f, (230 * (0.3f + f * 0.7f)).toInt())
                }
                circle(c, x, y, r * 0.25f, Color.BLACK)
            }
            Levels.B_QUANTUM -> {
                circle(c, x, y, r * 0.35f, 0xFF00E5FF.toInt())
                for (k in 0 until 3) {
                    c.save(); c.translate(x, y); c.rotate(k * 60f + t * 40f)
                    stroke.color = 0xFFE040FB.toInt(); stroke.alpha = 220; stroke.strokeWidth = r * 0.05f
                    rect.set(-r, -r * 0.35f, r, r * 0.35f)
                    c.drawOval(rect, stroke)
                    c.restore()
                    val a = t * 3f + k * 2.094f
                    circle(c, x + cos(a) * r * 0.9f, y + sin(a) * r * 0.3f, r * 0.09f, Color.WHITE)
                }
            }
            Levels.B_SPIRAL -> {
                drawGalaxy(c, x, y, r, t * 2f, 0xFF76FF03.toInt(), 0xFFE0FFD0.toInt(), true)
                circle(c, x, y, r * 0.2f, Color.WHITE, 230)
            }
            Levels.B_TACHYON -> {
                for (k in 0 until 10) {
                    val a = k * 0.6283f + t * 2f
                    line.color = if (k % 2 == 0) 0xFF00E5FF.toInt() else 0xFFE040FB.toInt(); line.alpha = 200; line.strokeWidth = r * 0.05f
                    c.drawLine(x + cos(a) * r * 0.3f, y + sin(a) * r * 0.3f, x + cos(a + 0.4f) * r, y + sin(a + 0.4f) * r, line)
                }
                starShape(c, x, y, r * 0.5f, t * 120f, Color.WHITE, 240)
            }
            Levels.B_INFINITY -> {
                for (k in 0 until 24) {
                    val a = k * 0.2618f + t * 0.8f
                    val d = sin(a * 2f)
                    val px = x + cos(a) * r * 0.9f
                    val py = y + d * r * 0.4f
                    circle(c, px, py, r * 0.08f, if (k % 3 == 0) 0xFFE040FB.toInt() else if (k % 3 == 1) 0xFF00E5FF.toInt() else Color.WHITE, 230)
                }
                circle(c, x, y, r * 0.18f, Color.WHITE)
            }
            Levels.B_PULSAR2 -> {
                val pm = 0.5f + 0.5f * sin(t * 4f)
                ring(c, x, y, r * (0.6f + pm * 0.5f), 0xFF64FFDA.toInt(), r * 0.05f, (220 * (1f - pm)).toInt() + 30)
                circle(c, x, y, r * 0.45f, 0xFF1DE9B6.toInt())
                line.color = Color.WHITE; line.alpha = 220; line.strokeWidth = r * 0.06f
                c.drawLine(x - cos(t) * r, y - sin(t) * r, x + cos(t) * r, y + sin(t) * r, line)
                circle(c, x, y, r * 0.22f, Color.WHITE)
            }
            Levels.B_NEUTRON -> {
                circle(c, x, y, r * 0.55f, 0xFFB2EBF2.toInt())
                for (k in 0 until 3) ring(c, x, y, r * (0.7f + k * 0.13f), 0xFF00B8D4.toInt(), r * 0.03f, 200 - k * 50)
                highlight(c, x, y, r * 0.55f)
            }
            Levels.B_MAGNETAR -> {
                circle(c, x, y, r * 0.5f, 0xFF00E5FF.toInt())
                for (k in 0 until 6) {
                    val a = k * 1.047f + t
                    stroke.color = 0xFF64FFDA.toInt(); stroke.alpha = 180; stroke.strokeWidth = r * 0.04f
                    rect.set(x - r * 0.9f, y - r * 0.3f, x + r * 0.9f, y + r * 0.3f)
                    c.save(); c.rotate(a * 57.3f, x, y); c.drawOval(rect, stroke); c.restore()
                }
            }
            Levels.B_TWINSTAR -> {
                val a = t * 1.5f
                circle(c, x + cos(a) * r * 0.45f, y + sin(a) * r * 0.45f, r * 0.38f, 0xFFFFF59D.toInt())
                circle(c, x - cos(a) * r * 0.45f, y - sin(a) * r * 0.45f, r * 0.3f, 0xFF64FFDA.toInt())
            }
            Levels.B_STARGATE -> {
                ring(c, x, y, r * 0.9f, 0xFF64FFDA.toInt(), r * 0.12f, 230)
                for (k in 0 until 9) {
                    val a = k * 0.698f + t * 0.5f
                    circle(c, x + cos(a) * r * 0.9f, y + sin(a) * r * 0.9f, r * 0.06f, Color.WHITE)
                }
                circle(c, x, y, r * 0.7f, 0xFF00B8D4.toInt(), 120 + (sin(t * 3f) * 60f).toInt())
            }
            Levels.B_EVENTHORIZON -> {
                ring(c, x, y, r * 0.95f, 0xFFFF6E40.toInt(), r * 0.1f, 200)
                ring(c, x, y, r * 0.75f, 0xFFFF1744.toInt(), r * 0.06f, 220)
                circle(c, x, y, r * 0.62f, Color.BLACK)
            }
            Levels.B_SINGULARITY -> {
                for (k in 0 until 3) {
                    c.save(); c.rotate(t * 50f + k * 120f, x, y)
                    stroke.color = 0xFF7C4DFF.toInt(); stroke.alpha = 200; stroke.strokeWidth = r * 0.07f
                    rect.set(x - r, y - r * 0.25f, x + r, y + r * 0.25f)
                    c.drawOval(rect, stroke); c.restore()
                }
                circle(c, x, y, r * 0.35f, Color.BLACK)
                ring(c, x, y, r * 0.35f, Color.WHITE, r * 0.03f, 200)
            }
            Levels.B_DARKSTAR -> {
                circle(c, x, y, r * 0.8f, 0xFF1A0033.toInt())
                ring(c, x, y, r * 0.8f, 0xFFD500F9.toInt(), r * 0.05f, 220)
                for (k in 0 until 5) starShape(c, x + cos(t + k * 1.26f) * r * 0.5f, y + sin(t + k * 1.26f) * r * 0.5f, r * 0.1f, t * 60f, 0xFFD500F9.toInt(), 200)
            }
            Levels.B_ABYSS -> {
                drawGalaxy(c, x, y, r, -t * 1.5f, 0xFF311B92.toInt(), 0xFFFF1744.toInt(), true)
                circle(c, x, y, r * 0.3f, Color.BLACK)
            }
            Levels.B_OMEGA -> {
                for (k in 0 until 4) ring(c, x, y, r * (0.4f + k * 0.18f), if (k % 2 == 0) 0xFFFF1744.toInt() else 0xFF64FFDA.toInt(), r * 0.04f, 230 - k * 40)
                starShape(c, x, y, r * 0.45f, t * 90f, Color.WHITE, 250)
                circle(c, x, y, r * 0.15f, 0xFFFFD54F.toInt())
            }
            Levels.B_STORMEYE2 -> {
                circle(c, x, y, r * 0.8f, 0xFF455A64.toInt())
                for (k in 0 until 3) { c.save(); c.rotate(-t * 80f + k * 120f, x, y); stroke.color = 0xFFB0BEC5.toInt(); stroke.alpha = 200; stroke.strokeWidth = r * 0.07f
                    rect.set(x - r * 0.75f, y - r * 0.75f, x + r * 0.75f, y + r * 0.75f); c.drawArc(rect, 0f, 120f, false, stroke); c.restore() }
                circle(c, x, y, r * 0.2f, 0xFF4FC3F7.toInt())
            }
            Levels.B_THUNDER -> {
                circle(c, x, y, r * 0.75f, 0xFF263238.toInt())
                line.color = 0xFF4FC3F7.toInt(); line.alpha = if (sin(t * 9f) > 0.3f) 255 else 90; line.strokeWidth = r * 0.07f
                c.drawLine(x - r * 0.1f, y - r * 0.6f, x + r * 0.15f, y - r * 0.05f, line)
                c.drawLine(x + r * 0.15f, y - r * 0.05f, x - r * 0.1f, y + r * 0.05f, line)
                c.drawLine(x - r * 0.1f, y + r * 0.05f, x + r * 0.1f, y + r * 0.6f, line)
                ring(c, x, y, r * 0.75f, 0xFF90A4AE.toInt(), r * 0.04f, 180)
            }
            Levels.B_CYCLONE -> {
                for (k in 0 until 5) ring(c, x + sin(t * 2f + k) * r * 0.08f, y, r * (0.3f + k * 0.14f), 0xFFB0BEC5.toInt(), r * 0.04f, 220 - k * 35)
            }
            Levels.B_AURORA2 -> {
                circle(c, x, y, r * 0.8f, 0xFF102A43.toInt())
                for (k in 0 until 3) { val yy = y - r * 0.3f + k * r * 0.3f
                    rect.set(x - r * 0.7f, yy - r * 0.07f + sin(t * 2f + k) * r * 0.05f, x + r * 0.7f, yy + r * 0.07f + sin(t * 2f + k) * r * 0.05f)
                    fill.color = if (k == 1) 0xFF4FC3F7.toInt() else 0xFF80CBC4.toInt(); fill.alpha = 180; c.drawOval(rect, fill) }
            }
            Levels.B_STORMCROWN -> {
                circle(c, x, y, r * 0.6f, 0xFF607D8B.toInt())
                for (k in 0 until 7) { val a = k * 0.8976f + t * 0.5f
                    starShape(c, x + cos(a) * r * 0.85f, y + sin(a) * r * 0.85f, r * 0.15f, t * 50f, 0xFFECEFF1.toInt(), 230) }
            }
            Levels.B_SUNRISE -> {
                circle(c, x, y, r * 0.65f, 0xFFFFB300.toInt()); circle(c, x, y, r * 0.45f, 0xFFFFE082.toInt())
                line.color = 0xFFFFD54F.toInt(); line.strokeWidth = r * 0.05f; line.alpha = 200
                for (k in 0 until 12) { val a = k * 0.5236f + t * 0.3f; c.drawLine(x + cos(a) * r * 0.72f, y + sin(a) * r * 0.72f, x + cos(a) * r, y + sin(a) * r, line) }
            }
            Levels.B_PRISM -> {
                for (k in 0 until 6) { val a = k * 1.047f + t * 0.4f
                    circle(c, x + cos(a) * r * 0.4f, y + sin(a) * r * 0.4f, r * 0.32f, intArrayOf(0xFFFF5252.toInt(), 0xFFFFAB40.toInt(), 0xFFFFFF00.toInt(), 0xFF69F0AE.toInt(), 0xFF40C4FF.toInt(), 0xFFE040FB.toInt())[k], 160) }
                circle(c, x, y, r * 0.25f, Color.WHITE)
            }
            Levels.B_GENESIS -> {
                for (k in 0 until 20) { val a = k * 0.314f + t; val d = r * (0.2f + (k % 5) * 0.17f)
                    circle(c, x + cos(a) * d, y + sin(a) * d, r * 0.06f, if (k % 2 == 0) 0xFFFFD54F.toInt() else 0xFFFF6E40.toInt(), 220) }
                circle(c, x, y, r * 0.2f, Color.WHITE)
            }
            Levels.B_BIGBANG2 -> {
                val f = (t * 0.5f) % 1f
                for (k in 0 until 3) ring(c, x, y, r * (0.2f + ((f + k / 3f) % 1f) * 0.85f), 0xFFFFD54F.toInt(), r * 0.05f, (230 * (1f - (f + k / 3f) % 1f)).toInt())
                circle(c, x, y, r * 0.22f, Color.WHITE)
            }
            Levels.B_ORIGIN -> {
                drawGalaxy(c, x, y, r, t * 1.2f, 0xFFFFD54F.toInt(), 0xFFE040FB.toInt(), true)
                starShape(c, x, y, r * 0.35f, t * 70f, Color.WHITE, 250)
            }
            // ---- Dimension 11: Gezeiten
            Levels.B_TIDEMOON -> {
                circle(c, x, y, r, 0xFF4DD0E1.toInt())
                val tide = 0.5f + 0.5f * sin(t * 1.3f)
                circle(c, x, y + r * (0.55f - 0.25f * tide), r * 0.75f, 0xFF00838F.toInt(), 190)
                circle(c, x - r * 0.3f, y - r * 0.35f, r * 0.18f, 0xFFB2EBF2.toInt(), 200)
                circle(c, x + r * 0.25f, y - r * 0.1f, r * 0.12f, 0xFFB2EBF2.toInt(), 170)
                ring(c, x, y, r * (1.12f + 0.08f * tide), 0xFF80DEEA.toInt(), r * 0.05f, 150)
            }
            Levels.B_WAVESTAR -> {
                for (k in 0 until 4) {
                    val f = ((t * 0.45f + k / 4f) % 1f)
                    ring(c, x, y, r * (0.45f + f * 0.85f), 0xFF26C6DA.toInt(), r * 0.05f, (200 * (1f - f)).toInt())
                }
                starShape(c, x, y, r * 0.55f, t * 30f, 0xFF84FFFF.toInt(), 240)
                circle(c, x, y, r * 0.22f, Color.WHITE)
            }
            Levels.B_CORAL -> {
                for (k in 0 until 7) {
                    val a = k * 0.8976f + t * 0.25f
                    val len = r * (0.75f + 0.2f * sin(t * 2f + k))
                    line.color = if (k % 2 == 0) 0xFFFF8A80.toInt() else 0xFFFFAB91.toInt(); line.alpha = 220; line.strokeWidth = r * 0.12f
                    c.drawLine(x, y, x + cos(a) * len, y + sin(a) * len, line)
                    circle(c, x + cos(a) * len, y + sin(a) * len, r * 0.11f, 0xFFFFCCBC.toInt(), 230)
                }
                circle(c, x, y, r * 0.38f, 0xFFFF7043.toInt())
                circle(c, x, y, r * 0.18f, Color.WHITE, 220)
            }
            Levels.B_DEEPSEA -> {
                circle(c, x, y, r, 0xFF004D60.toInt())
                circle(c, x, y, r * 0.78f, 0xFF006978.toInt())
                for (k in 0 until 5) {
                    val by = y + r * 0.6f - ((t * 0.35f + k * 0.2f) % 1f) * r * 1.3f
                    circle(c, x + sin(k * 2.3f + t) * r * 0.4f, by, r * (0.06f + k * 0.012f), 0xFFB2EBF2.toInt(), 170)
                }
                ring(c, x, y, r, 0xFF26C6DA.toInt(), r * 0.04f, 200)
            }
            Levels.B_MAELSTROM -> {
                drawGalaxy(c, x, y, r, t * 2.2f, 0xFF00E5FF.toInt(), 0xFF1565C0.toInt(), true)
                circle(c, x, y, r * 0.22f, 0xFF001E26.toInt())
                ring(c, x, y, r * 0.24f, 0xFF84FFFF.toInt(), r * 0.04f, 220)
            }
            // ---- Dimension 12: Portalwelt
            Levels.B_PORTAL -> {
                ring(c, x, y, r * 0.95f, 0xFFFF4081.toInt(), r * 0.16f, 230)
                ring(c, x, y, r * 0.95f, Color.WHITE, r * 0.04f, 160)
                circle(c, x, y, r * 0.75f, 0xFF1A0033.toInt())
                for (k in 0 until 3) {
                    val f = ((t * 0.6f + k / 3f) % 1f)
                    ring(c, x, y, r * 0.75f * (1f - f), 0xFF7C4DFF.toInt(), r * 0.04f, (200 * f).toInt())
                }
            }
            Levels.B_TWINGATE -> {
                for (side in 0 until 2) {
                    val ox = if (side == 0) -r * 0.45f else r * 0.45f
                    ring(c, x + ox, y, r * 0.48f, if (side == 0) 0xFFFF4081.toInt() else 0xFF7C4DFF.toInt(), r * 0.1f, 230)
                    circle(c, x + ox, y, r * 0.36f, 0xFF12002A.toInt())
                }
                val a = t * 3f
                circle(c, x + cos(a) * r * 0.45f, y + sin(a) * r * 0.2f, r * 0.12f, Color.WHITE, 230)
            }
            Levels.B_MIRRORCORE -> {
                c.save(); c.translate(x, y); c.rotate(t * 25f)
                for (k in 0 until 6) {
                    c.save(); c.rotate(k * 60f)
                    fill.color = if (k % 2 == 0) 0xFFE1BEE7.toInt() else 0xFFCE93D8.toInt(); fill.alpha = 230
                    c.drawRect(-r * 0.18f, -r * 0.95f, r * 0.18f, -r * 0.3f, fill)
                    c.restore()
                }
                c.restore()
                circle(c, x, y, r * 0.42f, 0xFFF3E5F5.toInt())
                circle(c, x, y, r * 0.2f, Color.WHITE)
            }
            Levels.B_LOOP -> {
                for (k in 0 until 40) {
                    val u = k / 40f * 6.2832f
                    val a = u + t * 1.5f
                    val px = x + r * 0.95f * cos(a) / (1f + sin(a) * sin(a))
                    val py = y + r * 0.95f * sin(a) * cos(a) / (1f + sin(a) * sin(a))
                    circle(c, px, py, r * 0.07f, if (k % 2 == 0) 0xFFFF4081.toInt() else 0xFF7C4DFF.toInt(), 230)
                }
                circle(c, x, y, r * 0.12f, Color.WHITE)
            }
            Levels.B_ZENITH -> {
                for (k in 0 until 20) {
                    val a = k * 0.31416f + t * 0.6f
                    val len = r * (1.0f + 0.3f * sin(t * 3f + k * 1.7f))
                    line.color = when (k % 4) { 0 -> 0xFFFF4081.toInt(); 1 -> 0xFF7C4DFF.toInt(); 2 -> 0xFF26C6DA.toInt(); else -> 0xFFFFD54F.toInt() }
                    line.alpha = 220; line.strokeWidth = r * 0.06f
                    c.drawLine(x + cos(a) * r * 0.5f, y + sin(a) * r * 0.5f, x + cos(a) * len, y + sin(a) * len, line)
                }
                circle(c, x, y, r * 0.55f, Color.WHITE, 240)
                starShape(c, x, y, r * 0.45f, -t * 50f, 0xFFFFD54F.toInt(), 255)
            }
            Levels.B_SOLARCORE -> {
                for (k in 0 until 16) {
                    val a = k * 0.3927f + t * 0.5f
                    val len = r * (1.05f + 0.25f * sin(t * 4f + k * 2f))
                    line.color = if (k % 2 == 0) 0xFFFFB703.toInt() else 0xFFFF7A00.toInt(); line.alpha = 220; line.strokeWidth = r * 0.08f
                    c.drawLine(x + cos(a) * r * 0.6f, y + sin(a) * r * 0.6f, x + cos(a) * len, y + sin(a) * len, line)
                }
                circle(c, x, y, r * 0.7f, 0xFFFF9F1C.toInt())
                circle(c, x, y, r * 0.5f, 0xFFFFD166.toInt())
                circle(c, x, y, r * 0.3f, Color.WHITE)
            }
            Levels.B_SILENT -> {
                for (k in 0 until 3) {
                    val f = ((t * 0.3f + k / 3f) % 1f)
                    ring(c, x, y, r * (0.5f + f * 0.9f), 0xFFB0BEC5.toInt(), r * 0.03f, (180 * (1f - f)).toInt())
                }
                starShape(c, x, y, r * 0.7f, 45f, 0xFFB0BEC5.toInt(), 220)
                circle(c, x, y, r * 0.22f, Color.WHITE, 230)
            }
            Levels.B_VOIDEYE -> {
                circle(c, x, y, r, 0xFF0A0F1A.toInt())
                ring(c, x, y, r, 0xFF2EE5C8.toInt(), r * 0.05f, 200)
                val lx = cos(t * 0.7f) * r * 0.2f; val ly = sin(t * 0.9f) * r * 0.12f
                circle(c, x + lx, y + ly, r * 0.45f, 0xFF2EE5C8.toInt(), 220)
                circle(c, x + lx, y + ly, r * 0.22f, Color.BLACK)
                circle(c, x + lx - r * 0.1f, y + ly - r * 0.1f, r * 0.07f, Color.WHITE)
            }
            Levels.B_SHADOWMOON -> {
                val col = 0xFF2A1B4D.toInt()
                circle(c, x, y, r, col)
                ring(c, x - r * 0.04f, y - r * 0.04f, r * 0.97f, 0xFF2EE5C8.toInt(), r * 0.05f, 170)
                val cr = 0xFF3D2A66.toInt()
                circle(c, x - r * 0.3f, y - r * 0.25f, r * 0.2f, cr)
                circle(c, x + r * 0.3f, y + r * 0.15f, r * 0.26f, cr)
                circle(c, x - r * 0.1f, y + r * 0.45f, r * 0.12f, cr)
            }
            Levels.B_ECHO -> {
                for (k in 0 until 5) {
                    val f = ((t * 0.5f + k / 5f) % 1f)
                    ring(c, x, y, r * (0.2f + f * 1.1f), if (k % 2 == 0) 0xFF2EE5C8.toInt() else Color.WHITE, r * 0.04f, (220 * (1f - f)).toInt())
                }
                circle(c, x, y, r * 0.2f, Color.WHITE)
            }
            Levels.B_VOIDHEART -> {
                val p = 1f + 0.08f * sin(t * 4f)
                shape(c, heartPath, x, y, r * 1.05f * p, 0f, 0xFF2EE5C8.toInt(), 120)
                shape(c, heartPath, x, y, r * 0.95f * p, 0f, 0xFF2A1B4D.toInt())
                shape(c, heartPath, x, y, r * 0.45f * p, 0f, 0xFF9B5DE5.toInt(), 200)
            }
            else -> if (body >= Levels.B_PROC_FROM) drawProcBody(c, body - Levels.B_PROC_FROM, x, y, r, t) else drawPlanet(c, 0, 0, x, y, r, reduced)
        }
    }

    /** Himmelskörper der Dimensionen 13–18: sechs Bauformen, jede mit eigenen Farben. */
    private fun drawProcBody(c: Canvas, k: Int, x: Float, y: Float, r: Float, t: Float) {
        val a = PROC_COL[k * 2]; val b = PROC_COL[k * 2 + 1]
        when (k % 6) {
            0 -> { // Gasriese mit Bändern
                circle(c, x, y, r, b)
                for (i in 0 until 5) {
                    val yy = y - r * 0.7f + i * r * 0.35f
                    val hw = sqrt(kotlin.math.max(0f, r * r - (yy - y) * (yy - y)))
                    line.color = if (i % 2 == 0) a else Color.WHITE; line.alpha = if (i % 2 == 0) 200 else 60; line.strokeWidth = r * 0.16f
                    val sh = sin(t * 0.8f + i) * r * 0.05f
                    c.drawLine(x - hw * 0.95f + sh, yy, x + hw * 0.95f + sh, yy, line)
                }
                circle(c, x - r * 0.35f, y - r * 0.35f, r * 0.2f, Color.WHITE, 70)
            }
            1 -> { // Ringplanet
                circle(c, x, y, r * 0.78f, a)
                circle(c, x - r * 0.25f, y - r * 0.25f, r * 0.25f, Color.WHITE, 80)
                rect.set(x - r * 1.35f, y - r * 0.32f, x + r * 1.35f, y + r * 0.32f)
                stroke.color = b; stroke.alpha = 220; stroke.strokeWidth = r * 0.12f
                c.drawOval(rect, stroke)
                stroke.color = Color.WHITE; stroke.alpha = 90; stroke.strokeWidth = r * 0.04f
                c.drawOval(rect, stroke)
            }
            2 -> { // Stern mit Strahlen
                for (i in 0 until 12) {
                    val an = i * 0.5236f + t * 0.4f
                    val len = r * (1.0f + 0.25f * sin(t * 4f + i * 1.3f))
                    line.color = if (i % 2 == 0) a else b; line.alpha = 220; line.strokeWidth = r * 0.08f
                    c.drawLine(x + cos(an) * r * 0.55f, y + sin(an) * r * 0.55f, x + cos(an) * len, y + sin(an) * len, line)
                }
                circle(c, x, y, r * 0.62f, a)
                circle(c, x, y, r * 0.35f, Color.WHITE, 230)
            }
            3 -> { // Spiralgalaxie
                drawGalaxy(c, x, y, r, t * 1.4f, a, b, true)
            }
            4 -> { // Kristall
                starShape(c, x, y, r, t * 20f, a, 230)
                starShape(c, x, y, r * 0.6f, -t * 30f, b, 240)
                circle(c, x, y, r * 0.18f, Color.WHITE)
            }
            else -> { // Nebel mit Wellenringen
                for (i in 0 until 4) {
                    val f = ((t * 0.4f + i / 4f) % 1f)
                    ring(c, x, y, r * (0.3f + f), if (i % 2 == 0) a else b, r * 0.07f, (210 * (1f - f)).toInt())
                }
                circle(c, x, y, r * 0.3f, a)
                starShape(c, x, y, r * 0.25f, t * 60f, Color.WHITE, 240)
            }
        }
    }

    fun drawPulsar(c: Canvas, x: Float, y: Float, r: Float, t: Float, col: Int) {
        c.save(); c.translate(x, y); c.rotate(t * 120f)
        for (side in 0..1) {
            for (k in 1..5) {
                val f = k / 5f
                circle(c, 0f, (if (side == 0) -1f else 1f) * r * f * 1.6f, r * (0.22f - f * 0.15f), col, (230 - f * 180).toInt())
            }
        }
        c.restore()
        ring(c, x, y, r * 0.55f, col, r * 0.06f, 160)
        circle(c, x, y, r * 0.38f, col)
        circle(c, x, y, r * 0.25f, Color.WHITE)
    }

    fun drawGalaxy(c: Canvas, x: Float, y: Float, r: Float, t: Float, col: Int, core: Int, reduced: Boolean) {
        if (!reduced) {
            glowA(c, bodyGlow[Levels.B_ANDROMEDA], x, y, r * 2.4f, 255)
        }
        c.save()
        c.translate(x, y)
        c.rotate(-25f)
        c.scale(1f, 0.55f)
        for (arm in 0 until 2) {
            for (k in 0 until 14) {
                val f = k / 14f
                val a = t * 0.4f + arm * 3.1416f + f * 4.2f
                val d = r * (0.15f + f * 1.05f)
                circle(c, cos(a) * d, sin(a) * d, r * (0.13f - f * 0.07f), lerpColor(core, col, f), (230 - f * 160).toInt())
            }
        }
        c.restore()
        circle(c, x, y, r * 0.28f, core)
        circle(c, x, y, r * 0.16f, Color.WHITE)
    }

    // ================================================================ Spieler-Skins

    fun skinColor(idx: Int, t: Float): Int {
        val sk = Skins.skins[idx]
        return if (sk.style == Skins.RAINBOW) rainbow[(((t * 14f).toInt() % 36) + 36) % 36] else sk.color
    }

    fun drawSkin(c: Canvas, idx: Int, x: Float, y: Float, s: Float, t: Float, reduced: Boolean) {
        val sk = Skins.skins[idx]
        val col = skinColor(idx, t)
        if (!reduced) glow(c, skinGlow[idx], x, y, 55f * s)
        when (sk.style) {
            Skins.PLAIN -> circle(c, x, y, 14f * s, col)
            Skins.PULSE -> {
                val r = 14f * s * (1f + 0.18f * sin(t * 6f))
                ring(c, x, y, r * 1.7f, col, 3f * s, 120)
                circle(c, x, y, r, col)
                circle(c, x, y, r * 0.45f, Color.WHITE, 200)
            }
            Skins.RING -> {
                circle(c, x, y, 13f * s, col)
                c.save(); c.translate(x, y); c.rotate(-25f)
                stroke.color = sk.color2; stroke.alpha = 255; stroke.strokeWidth = 3.5f * s
                rect.set(-27f * s, -9f * s, 27f * s, 9f * s)
                c.drawOval(rect, stroke)
                c.restore()
            }
            Skins.DIAMOND -> {
                c.save(); c.translate(x, y); c.rotate(t * 90f)
                fill.color = col; fill.alpha = 255
                c.drawRect(-12f * s, -12f * s, 12f * s, 12f * s, fill)
                fill.color = Color.WHITE; fill.alpha = 110
                c.drawRect(-5f * s, -5f * s, 5f * s, 5f * s, fill)
                c.restore()
            }
            Skins.STAR -> {
                starShape(c, x, y, 22f * s, t * 120f, col)
                circle(c, x, y, 5f * s, Color.WHITE, 230)
            }
            Skins.RAINBOW -> {
                circle(c, x, y, 14f * s, col)
                circle(c, x, y, 6f * s, Color.WHITE, 220)
            }
            Skins.HOLE -> {
                ring(c, x, y, 15f * s, sk.color, 4f * s)
                circle(c, x, y, 13f * s, Color.BLACK)
                stroke.color = 0xFFB388FF.toInt(); stroke.alpha = 200; stroke.strokeWidth = 3f * s
                rect.set(x - 24f * s, y - 24f * s, x + 24f * s, y + 24f * s)
                c.drawArc(rect, t * 220f, 80f, false, stroke)
                c.drawArc(rect, t * 220f + 180f, 80f, false, stroke)
            }
            Skins.HEART -> {
                val p = 1f + 0.12f * sin(t * 8f).let { it * it }
                shape(c, heartPath, x, y, 17f * s * p, 0f, col)
                circle(c, x - 6f * s, y - 5f * s, 3.5f * s, Color.WHITE, 160)
            }
            Skins.HEX -> {
                shape(c, hexPath, x, y, 16f * s, t * 60f, col)
                shape(c, hexPath, x, y, 8f * s, -t * 90f, Color.WHITE, 140)
            }
            Skins.ATOM -> {
                circle(c, x, y, 7f * s, col)
                stroke.color = sk.color2; stroke.strokeWidth = 2.2f * s
                for (k in 0 until 3) {
                    c.save(); c.translate(x, y); c.rotate(k * 60f + t * 30f)
                    stroke.alpha = 200
                    rect.set(-24f * s, -8f * s, 24f * s, 8f * s)
                    c.drawOval(rect, stroke)
                    val a = t * 5f + k * 2.1f
                    circle(c, cos(a) * 24f * s, sin(a) * 8f * s, 3.5f * s, Color.WHITE)
                    c.restore()
                }
            }
            Skins.SAUCER -> {
                val bob = sin(t * 4f) * 2f * s
                fill.color = sk.color2; fill.alpha = 150
                rect.set(x - 8f * s, y - 14f * s + bob, x + 8f * s, y + 2f * s + bob)
                c.drawOval(rect, fill)
                fill.color = col; fill.alpha = 255
                rect.set(x - 24f * s, y - 5f * s + bob, x + 24f * s, y + 7f * s + bob)
                c.drawOval(rect, fill)
                for (k in 0 until 4) {
                    val on = ((t * 6f).toInt() + k) % 4 == 0
                    circle(c, x - 15f * s + k * 10f * s, y + 1f * s + bob, 2.5f * s, if (on) GOLD else Color.WHITE, if (on) 255 else 120)
                }
            }
            Skins.TWIN -> {
                val a = t * 6f
                val d = 11f * s
                circle(c, x + cos(a) * d, y + sin(a) * d, 9f * s, col)
                circle(c, x - cos(a) * d, y - sin(a) * d, 9f * s, sk.color2)
            }
            Skins.EYE -> {
                circle(c, x, y, 16f * s, Color.WHITE)
                val lx = cos(t * 1.7f) * 4f * s; val ly = sin(t * 2.3f) * 3f * s
                circle(c, x + lx, y + ly, 9f * s, sk.color2)
                circle(c, x + lx, y + ly, 4.5f * s, Color.BLACK)
                circle(c, x + lx - 2.5f * s, y + ly - 2.5f * s, 1.8f * s, Color.WHITE)
                // Blinzeln
                val blink = (t % 4f) > 3.85f
                if (blink) circle(c, x, y, 16.5f * s, sk.glow)
            }
            Skins.GALAXY -> drawGalaxy(c, x, y, 20f * s, t * 3f, sk.color, sk.color2, true)
            Skins.MOON -> {
                circle(c, x, y, 15f * s, col)
                circle(c, x + 7f * s, y - 4f * s, 13f * s, PANEL)
            }
            Skins.FIREBALL -> {
                for (k in 0 until 5) {
                    val a = t * 9f + k * 1.26f
                    circle(c, x + cos(a) * 6f * s, y + sin(a) * 6f * s, (10f - k) * s, if (k % 2 == 0) col else sk.color2, 170)
                }
                circle(c, x, y, 8f * s, Color.WHITE, 230)
            }
            Skins.SNOWFLAKE -> {
                c.save(); c.translate(x, y); c.rotate(t * 40f)
                line.color = col; line.alpha = 255; line.strokeWidth = 3.2f * s
                for (k in 0 until 6) {
                    c.drawLine(0f, 0f, 0f, -18f * s, line)
                    c.drawLine(0f, -11f * s, -5f * s, -15f * s, line)
                    c.drawLine(0f, -11f * s, 5f * s, -15f * s, line)
                    c.rotate(60f)
                }
                c.restore()
                circle(c, x, y, 4f * s, Color.WHITE)
            }
            Skins.ROCKET -> {
                c.save(); c.translate(x, y); c.rotate(sin(t * 2f) * 25f)
                val fl = 1f + 0.3f * sin(t * 30f)
                fill.color = 0xFFFF9F1C.toInt(); fill.alpha = 230
                rect.set(-5f * s, 10f * s, 5f * s, (18f + 8f * fl) * s); c.drawOval(rect, fill)
                fill.color = sk.color2; fill.alpha = 255
                c.drawRect(-11f * s, 4f * s, -5f * s, 14f * s, fill)
                c.drawRect(5f * s, 4f * s, 11f * s, 14f * s, fill)
                fill.color = col
                rect.set(-7f * s, -20f * s, 7f * s, 14f * s); c.drawOval(rect, fill)
                circle(c, 0f, -4f * s, 3.5f * s, ACCENT)
                c.restore()
            }
            Skins.CUBE -> {
                val a = t * 1.3f
                val ca = cos(a); val sa = sin(a)
                val e = 11f * s
                line.color = col; line.alpha = 255; line.strokeWidth = 2.6f * s
                for (k in 0 until 4) {
                    val k2 = (k + 1) % 4
                    val ax = if (k == 0 || k == 3) -e else e; val az = if (k < 2) -e else e
                    val bx = if (k2 == 0 || k2 == 3) -e else e; val bz = if (k2 < 2) -e else e
                    val px1 = ax * ca - az * sa; val pz1 = ax * sa + az * ca
                    val px2 = bx * ca - bz * sa; val pz2 = bx * sa + bz * ca
                    val y1 = -e * 0.8f + pz1 * 0.35f; val y2 = -e * 0.8f + pz2 * 0.35f
                    val y3 = e * 0.8f + pz1 * 0.35f; val y4 = e * 0.8f + pz2 * 0.35f
                    c.drawLine(x + px1, y + y1, x + px2, y + y2, line)
                    c.drawLine(x + px1, y + y3, x + px2, y + y4, line)
                    c.drawLine(x + px1, y + y1, x + px1, y + y3, line)
                }
                circle(c, x, y, 4f * s, sk.color2)
            }
            Skins.SATELLITE -> {
                c.save(); c.translate(x, y); c.rotate(t * 30f)
                fill.color = sk.color2; fill.alpha = 255
                c.drawRect(-26f * s, -6f * s, -10f * s, 6f * s, fill)
                c.drawRect(10f * s, -6f * s, 26f * s, 6f * s, fill)
                fill.color = col
                c.drawRect(-9f * s, -9f * s, 9f * s, 9f * s, fill)
                line.color = col; line.alpha = 255; line.strokeWidth = 2f * s
                c.drawLine(0f, -9f * s, 0f, -17f * s, line)
                c.restore()
                circle(c, x, y, 3f * s, RED, if ((t * 3f).toInt() % 2 == 0) 255 else 80)
            }
            Skins.PULSAR -> drawPulsar(c, x, y, 18f * s, t * 2f, sk.color2)
            Skins.BIGBANG -> {
                for (k in 0 until 12) {
                    val a = k * 0.5236f + t * 2f
                    val len = (16f + 6f * sin(t * 8f + k)) * s
                    line.color = rainbow[(k * 3 + (t * 20f).toInt()) % 36]; line.alpha = 230; line.strokeWidth = 3f * s
                    c.drawLine(x, y, x + cos(a) * len, y + sin(a) * len, line)
                }
                circle(c, x, y, 7f * s, Color.WHITE)
            }
            Skins.PRISM -> {
                c.save(); c.translate(x, y); c.rotate(t * 70f)
                for (k in 0 until 3) {
                    c.save(); c.rotate(k * 120f)
                    fill.color = rainbow[(k * 12 + (t * 20f).toInt()) % 36]; fill.alpha = 220
                    c.drawRect(-4f * s, -20f * s, 4f * s, -4f * s, fill)
                    c.restore()
                }
                c.restore()
                shape(c, hexPath, x, y, 9f * s, -t * 90f, Color.WHITE)
            }
            Skins.MIRROR -> {
                circle(c, x, y, 15f * s, sk.color)
                c.save(); c.clipRect(x, y - 16f * s, x + 16f * s, y + 16f * s)
                circle(c, x, y, 15f * s, sk.color2)
                c.restore()
                ring(c, x, y, 15f * s, sk.glow, 2.5f * s)
                val o = sin(t * 3f) * 6f * s
                circle(c, x - 6f * s, y + o, 3.5f * s, sk.color2)
                circle(c, x + 6f * s, y - o, 3.5f * s, sk.color)
            }
            Skins.FLOWER -> {
                c.save(); c.translate(x, y); c.rotate(t * 40f)
                for (k in 0 until 6) {
                    fill.color = col; fill.alpha = 235
                    rect.set(-5f * s, -21f * s, 5f * s, -5f * s)
                    c.drawOval(rect, fill)
                    c.rotate(60f)
                }
                c.restore()
                circle(c, x, y, 6.5f * s, sk.color2)
            }
            Skins.DONUT -> {
                ring(c, x, y, 11f * s, 0xFFE0A96D.toInt(), 9f * s)
                ring(c, x, y, 11f * s, col, 6f * s)
                for (k in 0 until 6) {
                    val a = k * 1.047f + 0.4f
                    fill.color = rainbow[(k * 6) % 36]; fill.alpha = 255
                    c.save(); c.translate(x + cos(a) * 11f * s, y + sin(a) * 11f * s); c.rotate(k * 50f)
                    c.drawRect(-2.5f * s, -0.9f * s, 2.5f * s, 0.9f * s, fill)
                    c.restore()
                }
            }
            Skins.SHURIKEN -> {
                c.save(); c.translate(x, y); c.rotate(t * 400f)
                for (k in 0 until 4) {
                    shape(c, crownPath, 0f, -11f * s, 6f * s, 0f, col)
                    c.rotate(90f)
                }
                c.restore()
                circle(c, x, y, 4f * s, PANEL)
            }
            Skins.CLOCK -> {
                circle(c, x, y, 16f * s, col)
                ring(c, x, y, 16f * s, sk.color2, 2.5f * s)
                line.color = PANEL; line.alpha = 255; line.strokeWidth = 2.5f * s
                c.drawLine(x, y, x + cos(t * 3f) * 12f * s, y + sin(t * 3f) * 12f * s, line)
                c.drawLine(x, y, x + cos(t * 0.25f) * 8f * s, y + sin(t * 0.25f) * 8f * s, line)
                circle(c, x, y, 2.5f * s, RED)
            }
            Skins.BEE -> {
                val wing = 0.6f + 0.4f * sin(t * 40f)
                fill.color = Color.WHITE; fill.alpha = 160
                rect.set(x - 12f * s, y - 16f * s * wing - 4f * s, x - 1f * s, y - 4f * s); c.drawOval(rect, fill)
                rect.set(x + 1f * s, y - 16f * s * wing - 4f * s, x + 12f * s, y - 4f * s); c.drawOval(rect, fill)
                fill.color = col; fill.alpha = 255
                rect.set(x - 15f * s, y - 10f * s, x + 15f * s, y + 10f * s); c.drawOval(rect, fill)
                fill.color = Color.BLACK
                c.drawRect(x - 4f * s, y - 9f * s, x + 1f * s, y + 9f * s, fill)
                c.drawRect(x + 6f * s, y - 7f * s, x + 10f * s, y + 7f * s, fill)
            }
            Skins.GHOST -> {
                val bob = sin(t * 3f) * 3f * s
                fill.color = col; fill.alpha = 215
                rect.set(x - 13f * s, y - 16f * s + bob, x + 13f * s, y + 10f * s + bob)
                c.drawRoundRect(rect, 13f * s, 13f * s, fill)
                for (k in 0 until 3) circle(c, x - 8.5f * s + k * 8.5f * s, y + 10f * s + bob, 4.4f * s, col, 215)
                circle(c, x - 5f * s, y - 5f * s + bob, 3f * s, Color.BLACK)
                circle(c, x + 5f * s, y - 5f * s + bob, 3f * s, Color.BLACK)
            }
            Skins.ORB -> {
                circle(c, x, y, 17f * s, sk.color2, 90)
                drawGalaxy(c, x, y, 12f * s, t * 3f, col, Color.WHITE, true)
                ring(c, x, y, 17f * s, Color.WHITE, 2f * s, 160)
                circle(c, x - 6f * s, y - 7f * s, 4f * s, Color.WHITE, 150)
            }
            Skins.VOID -> {
                circle(c, x, y, 15f * s, 0xFF05070D.toInt())
                ring(c, x, y, 15f * s + sin(t * 4f) * 1.5f * s, sk.color2, 3f * s)
                for (k in 0 until 3) {
                    val a = t * 2f + k * 2.094f
                    circle(c, x + cos(a) * 21f * s, y + sin(a) * 21f * s, 2.5f * s, sk.color2, 200)
                }
            }
            Skins.PUMPKIN -> {
                fill.color = col; fill.alpha = 255
                for (k in -1..1) { rect.set(x - 9f * s + k * 7f * s, y - 13f * s, x + 9f * s + k * 7f * s, y + 13f * s); c.drawOval(rect, fill) }
                fill.color = Color.BLACK; fill.alpha = 70
                c.drawRect(x - 1f * s, y - 12f * s, x + 1f * s, y + 12f * s, fill)
                fill.color = sk.color2; fill.alpha = 255
                c.drawRect(x - 2f * s, y - 19f * s, x + 2f * s, y - 12f * s, fill)
                val glow = if ((t * 2f).toInt() % 2 == 0) GOLD else 0xFFFFE08A.toInt()
                circle(c, x - 5f * s, y - 3f * s, 2.5f * s, glow); circle(c, x + 5f * s, y - 3f * s, 2.5f * s, glow)
                c.drawRect(x - 6f * s, y + 4f * s, x + 6f * s, y + 6f * s, fill.apply { color = glow })
            }
            Skins.DROP -> {
                c.save(); c.translate(x, y + sin(t * 3f) * 2f * s)
                fill.color = col; fill.alpha = 240
                c.drawCircle(0f, 4f * s, 12f * s, fill)
                c.rotate(45f)
                c.drawRect(-8.5f * s, -8.5f * s, 3f * s, 3f * s, fill)
                c.restore()
                circle(c, x - 4f * s, y + 1f * s, 3f * s, Color.WHITE, 170)
            }
            Skins.ELECTRIC -> {
                circle(c, x, y, 11f * s, col, 200)
                line.color = sk.color2; line.alpha = 230; line.strokeWidth = 2f * s
                for (k in 0 until 4) {
                    val a = k * 1.57f + (t * 7f).toInt() * 0.9f
                    val mx = x + cos(a + 0.3f) * 15f * s; val my = y + sin(a + 0.3f) * 15f * s
                    c.drawLine(x + cos(a) * 8f * s, y + sin(a) * 8f * s, mx, my, line)
                    c.drawLine(mx, my, x + cos(a - 0.2f) * 23f * s, y + sin(a - 0.2f) * 23f * s, line)
                }
                circle(c, x, y, 5f * s, Color.WHITE)
            }
            Skins.YINYANG -> {
                c.save(); c.translate(x, y); c.rotate(t * 90f)
                circle(c, 0f, 0f, 15f * s, col)
                rect.set(-15f * s, -15f * s, 15f * s, 15f * s)
                fill.color = sk.color2; fill.alpha = 255
                c.drawArc(rect, 90f, 180f, true, fill)
                circle(c, 0f, -7.5f * s, 7.5f * s, col)
                circle(c, 0f, 7.5f * s, 7.5f * s, sk.color2)
                circle(c, 0f, -7.5f * s, 2.5f * s, sk.color2)
                circle(c, 0f, 7.5f * s, 2.5f * s, col)
                c.restore()
                ring(c, x, y, 15f * s, sk.glow, 1.5f * s)
            }
            Skins.ROBOT -> {
                rect.set(x - 13f * s, y - 11f * s, x + 13f * s, y + 13f * s)
                fill.color = col; fill.alpha = 255
                c.drawRoundRect(rect, 5f * s, 5f * s, fill)
                line.color = col; line.alpha = 255; line.strokeWidth = 2f * s
                c.drawLine(x, y - 11f * s, x, y - 18f * s, line)
                circle(c, x, y - 19f * s, 2.5f * s, RED, if ((t * 3f).toInt() % 2 == 0) 255 else 90)
                val blink = (t % 3f) > 2.85f
                if (!blink) { circle(c, x - 5f * s, y - 1f * s, 3f * s, sk.color2); circle(c, x + 5f * s, y - 1f * s, 3f * s, sk.color2) }
                fill.color = PANEL; c.drawRect(x - 6f * s, y + 6f * s, x + 6f * s, y + 8f * s, fill)
            }
            Skins.BUTTERFLY -> {
                val flap = 0.35f + 0.65f * kotlin.math.abs(sin(t * 9f))
                fill.color = col; fill.alpha = 230
                rect.set(x - 18f * s * flap, y - 15f * s, x, y + 2f * s); c.drawOval(rect, fill)
                rect.set(x, y - 15f * s, x + 18f * s * flap, y + 2f * s); c.drawOval(rect, fill)
                fill.color = sk.color2
                rect.set(x - 12f * s * flap, y - 1f * s, x, y + 12f * s); c.drawOval(rect, fill)
                rect.set(x, y - 1f * s, x + 12f * s * flap, y + 12f * s); c.drawOval(rect, fill)
                fill.color = PANEL; fill.alpha = 255
                rect.set(x - 2f * s, y - 12f * s, x + 2f * s, y + 12f * s); c.drawOval(rect, fill)
            }
            Skins.RINGPLANET -> {
                c.save(); c.translate(x, y); c.rotate(-20f)
                stroke.strokeWidth = 3f * s
                rect.set(-26f * s, -8f * s, 26f * s, 8f * s)
                for (k in 0 until 6) {
                    stroke.color = rainbow[(k * 6 + (t * 25f).toInt()) % 36]; stroke.alpha = 240
                    c.drawArc(rect, 180f + k * 30f, 30f, false, stroke)
                }
                c.restore()
                circle(c, x, y, 12f * s, col)
                circle(c, x - 4f * s, y - 4f * s, 3.5f * s, Color.WHITE, 120)
                c.save(); c.translate(x, y); c.rotate(-20f)
                for (k in 0 until 6) {
                    stroke.color = rainbow[(k * 6 + 18 + (t * 25f).toInt()) % 36]; stroke.alpha = 240
                    c.drawArc(rect, k * 30f, 30f, false, stroke)
                }
                c.restore()
            }
            Skins.EMBER -> {
                for (k in 0 until 6) {
                    val f = ((t * 1.4f + k / 6f) % 1f)
                    circle(c, x + sin(k * 2.3f + t) * 6f * s, y - f * 24f * s, (4f - f * 3f) * s, if (k % 2 == 0) col else sk.color2, (230 * (1f - f)).toInt())
                }
                circle(c, x, y, 12f * s, 0xFF8A2A00.toInt())
                circle(c, x, y, 9f * s * (1f + 0.1f * sin(t * 8f)), col)
                circle(c, x, y, 4.5f * s, sk.color2)
            }
            Skins.EARTH -> {
                circle(c, x, y, 14f * s, col)
                // Kontinente wandern langsam über die Kugel
                for (k in 0 until 3) {
                    val ph = ((t * 0.35f + k / 3f) % 1f)
                    val ox = (ph * 2f - 1f) * 14f * s
                    val oy = (k - 1) * 6f * s
                    val vis = 1f - kotlin.math.abs(ph * 2f - 1f)
                    if (vis > 0.08f) {
                        fill.color = sk.color2; fill.alpha = (235 * vis).toInt()
                        rect.set(x + ox - 6f * s * vis, y + oy - 3.5f * s, x + ox + 6f * s * vis, y + oy + 3.5f * s)
                        c.drawOval(rect, fill)
                    }
                }
                circle(c, x - 4.5f * s, y - 5f * s, 4f * s, Color.WHITE, 90)
                ring(c, x, y, 16.5f * s, sk.glow, 1.5f * s, 150)
            }
            Skins.SPIRAL -> {
                circle(c, x, y, 7f * s, col)
                for (arm in 0 until 3) {
                    var lx = x; var ly = y
                    for (k in 1..8) {
                        val a = t * 4f + arm * 2.094f + k * 0.42f
                        val r = k * 2.4f * s
                        val nx = x + cos(a) * r; val ny = y + sin(a) * r
                        seg(c, lx, ly, nx, ny, if (arm == 0) sk.color2 else col, 255 - k * 22, (4.2f - k * 0.35f) * s)
                        lx = nx; ly = ny
                    }
                }
                circle(c, x, y, 3.5f * s, Color.WHITE, 230)
            }
            Skins.HEXAGRAM -> {
                c.save(); c.translate(x, y)
                for (tri in 0 until 2) {
                    c.save(); c.rotate(t * (if (tri == 0) 60f else -60f) + tri * 60f)
                    stroke.color = if (tri == 0) col else sk.color2; stroke.alpha = 255; stroke.strokeWidth = 3f * s
                    val r = 17f * s
                    val ax = 0f; val ay = -r
                    val bx = r * 0.866f; val by = r * 0.5f
                    val cx2 = -r * 0.866f; val cy2 = r * 0.5f
                    c.drawLine(ax, ay, bx, by, stroke); c.drawLine(bx, by, cx2, cy2, stroke); c.drawLine(cx2, cy2, ax, ay, stroke)
                    c.restore()
                }
                c.restore()
                circle(c, x, y, 6f * s * (1f + 0.15f * sin(t * 5f)), col)
                circle(c, x, y, 2.5f * s, Color.WHITE)
            }
            Skins.MOONS -> {
                circle(c, x, y, 11f * s, col)
                circle(c, x - 3.5f * s, y - 3.5f * s, 3f * s, Color.WHITE, 120)
                for (k in 0 until 3) {
                    val a = t * (2.2f + k * 0.7f) + k * 2.1f
                    val r = (17f + k * 4f) * s
                    circle(c, x + cos(a) * r, y + sin(a) * r * 0.55f, (3.6f - k * 0.6f) * s, if (k == 1) col else sk.color2)
                }
            }
            Skins.SUNBURST -> {
                c.save(); c.translate(x, y); c.rotate(t * 45f)
                for (k in 0 until 12) {
                    c.save(); c.rotate(k * 30f)
                    val len = (if (k % 2 == 0) 23f else 18f) * s * (1f + 0.12f * sin(t * 6f + k))
                    seg(c, 0f, -10f * s, 0f, -len, if (k % 2 == 0) col else sk.color2, 230, 2.8f * s)
                    c.restore()
                }
                c.restore()
                circle(c, x, y, 11f * s, col)
                circle(c, x, y, 6f * s, Color.WHITE, 220)
            }
            Skins.TIDE -> {
                circle(c, x, y, 14f * s, col)
                // Wasserspiegel hebt und senkt sich
                val lvl = sin(t * 2.2f) * 4f * s
                val rr = 14f * s
                var yy = y + lvl
                while (yy < y + rr) {
                    val dy = yy - y
                    val hw = sqrt(kotlin.math.max(0f, rr * rr - dy * dy))
                    seg(c, x - hw, yy, x + hw, yy, sk.color2, 230, 2.4f * s)
                    yy += 2f * s
                }
                for (k in 0 until 2) {
                    val f = ((t * 0.8f + k * 0.5f) % 1f)
                    ring(c, x, y, (15f + f * 9f) * s, sk.glow, 1.6f * s, (180 * (1f - f)).toInt())
                }
                circle(c, x - 4.5f * s, y - 5f * s, 3.5f * s, Color.WHITE, 120)
            }
            Skins.PORTAL -> {
                ring(c, x, y, 13f * s, col, 5f * s, 240)
                circle(c, x, y, 9.5f * s, 0xFF12002A.toInt())
                for (k in 0 until 3) {
                    val f = ((t * 1.2f + k / 3f) % 1f)
                    ring(c, x, y, 9.5f * s * (1f - f), sk.color2, 1.5f * s, (220 * f).toInt())
                }
                val a = t * 4f
                circle(c, x + cos(a) * 13f * s, y + sin(a) * 13f * s, 2.6f * s, Color.WHITE, 230)
            }
            Skins.INFINITY -> {
                for (k in 0 until 18) {
                    val a = k / 18f * 6.2832f + t * 2.5f
                    val d = 1f + sin(a) * sin(a)
                    val px = x + 18f * s * cos(a) / d
                    val py = y + 18f * s * sin(a) * cos(a) / d
                    circle(c, px, py, (if (k % 3 == 0) 3.4f else 2.2f) * s, if (k % 2 == 0) col else sk.color2, 235)
                }
                circle(c, x, y, 4f * s, Color.WHITE, 230)
            }
            Skins.CROWN -> {
                shape(c, crownPath, x, y, 18f * s, sin(t * 3f) * 8f, col)
                circle(c, x, y - 2f * s, 3.5f * s, RED)
                circle(c, x - 10f * s, y + 3f * s, 2.5f * s, ACCENT)
                circle(c, x + 10f * s, y + 3f * s, 2.5f * s, GREEN)
            }
        }
    }

    // ================================================================ Spuren

    fun drawTrail(
        c: Canvas, idx: Int, xs: FloatArray, ys: FloatArray, start: Int, count: Int, size: Int,
        skinCol: Int, t: Float
    ) {
        if (count < 2) return
        val tr = Skins.trails[idx]
        var px = xs[start % size]
        var py = ys[start % size]
        for (i in 1 until count) {
            val k = (start + i) % size
            val x = xs[k]; val y = ys[k]
            val f = i.toFloat() / count
            when (tr.style) {
                Skins.T_LINE -> seg(c, px, py, x, y, if (tr.color == 0) skinCol else tr.color, (f * 150f).toInt(), 3f + 13f * f)
                Skins.T_FIRE -> seg(c, px, py, x, y, lerpColor(0xFFFF3D00.toInt(), GOLD, f), (f * 200f).toInt(), 4f + 18f * f)
                Skins.T_SPARK -> if (i % 2 == 0) {
                    val j = sin(i * 12.99f + t * 20f) * 8f * (1f - f)
                    circle(c, x + j, y - j, 2f + 6f * f, if (i % 4 == 0) GOLD else Color.WHITE, (f * 230f).toInt())
                }
                Skins.T_RAINBOW -> seg(c, px, py, x, y, rainbow[(i * 3 + (t * 30f).toInt()) % 36], (f * 200f).toInt(), 4f + 14f * f)
                Skins.T_GOLD -> {
                    seg(c, px, py, x, y, GOLD, (f * 120f).toInt(), 6f + 20f * f)
                    seg(c, px, py, x, y, Color.WHITE, (f * 220f).toInt(), 2f + 4f * f)
                }
                Skins.T_GHOST -> {
                    seg(c, px, py, x, y, tr.color, (f * 60f).toInt(), 10f + 26f * f)
                    seg(c, px, py, x, y, tr.color, (f * 170f).toInt(), 2f + 3f * f)
                }
                Skins.T_ZIGZAG -> {
                    val dx = x - px; val dy = y - py
                    val len = sqrt(dx * dx + dy * dy) + 0.001f
                    val o = (if (i % 2 == 0) 1f else -1f) * 10f * (1f - f * 0.5f)
                    val mx = (px + x) / 2f - dy / len * o; val my = (py + y) / 2f + dx / len * o
                    seg(c, px, py, mx, my, tr.color, (f * 230f).toInt(), 2f + 4f * f)
                    seg(c, mx, my, x, y, tr.color, (f * 230f).toInt(), 2f + 4f * f)
                }
                Skins.T_BUBBLES -> if (i % 3 == 0) {
                    ring(c, x, y, 3f + 9f * (1f - f) + 3f, tr.color, 2.5f, (f * 220f).toInt())
                }
                Skins.T_DOUBLE -> {
                    val dx = x - px; val dy = y - py
                    val len = sqrt(dx * dx + dy * dy) + 0.001f
                    val ox = -dy / len * 9f * f; val oy = dx / len * 9f * f
                    seg(c, px + ox, py + oy, x + ox, y + oy, tr.color, (f * 200f).toInt(), 2f + 5f * f)
                    seg(c, px - ox, py - oy, x - ox, y - oy, ACCENT, (f * 200f).toInt(), 2f + 5f * f)
                }
                Skins.T_STARDUST -> if (i % 2 == 0) {
                    starShape(c, x, y, 4f + 9f * f, t * 200f + i * 30f, if (i % 4 == 0) GOLD else Color.WHITE, (f * 240f).toInt())
                }
                Skins.T_HEARTS -> if (i % 3 == 0) {
                    shape(c, heartPath, x, y, 4f + 9f * f, sin(t * 4f + i) * 15f, tr.color, (f * 230f).toInt())
                }
                Skins.T_COMET -> {
                    seg(c, px, py, x, y, tr.color, (f * f * 120f).toInt(), 6f + 34f * f)
                    seg(c, px, py, x, y, Color.WHITE, (f * 200f).toInt(), 2f + 6f * f)
                }
                Skins.T_PIXEL -> if (i % 2 == 0) {
                    val sz = 4f + 6f * f
                    fill.color = rainbow[(i * 5) % 36]; fill.alpha = (f * 240f).toInt()
                    c.drawRect(x - sz, y - sz, x + sz, y + sz, fill)
                }
                Skins.T_GALAXY -> if (i % 2 == 0) {
                    val a = t * 6f + i * 0.8f
                    val d = 14f * (1f - f) + 3f
                    circle(c, x + cos(a) * d, y + sin(a) * d, 2f + 5f * f, tr.color, (f * 230f).toInt())
                    circle(c, x - cos(a) * d, y - sin(a) * d, 1.5f + 3f * f, Color.WHITE, (f * 200f).toInt())
                }
                Skins.T_WAVES -> {
                    val dx = x - px; val dy = y - py
                    val len = sqrt(dx * dx + dy * dy) + 0.001f
                    val o = sin(i * 0.9f + t * 10f) * 10f * f
                    val ox = -dy / len * o; val oy = dx / len * o
                    seg(c, px + ox, py + oy, x + ox, y + oy, tr.color, (f * 220f).toInt(), 2f + 5f * f)
                    seg(c, px - ox, py - oy, x - ox, y - oy, Color.WHITE, (f * 150f).toInt(), 1.5f + 3f * f)
                }
                Skins.T_CONFETTI -> if (i % 2 == 0) {
                    c.save(); c.translate(x + sin(i * 7.3f) * 9f, y + cos(i * 5.1f) * 9f); c.rotate(t * 300f + i * 40f)
                    fill.color = rainbow[(i * 7) % 36]; fill.alpha = (f * 255f).toInt()
                    c.drawRect(-5f * f - 2f, -2f, 5f * f + 2f, 2f, fill)
                    c.restore()
                }
                Skins.T_SHADOW -> {
                    seg(c, px, py, x, y, 0xFF2A1B4D.toInt(), (f * 200f).toInt(), 10f + 22f * f)
                    seg(c, px, py, x, y, tr.color, (f * 160f).toInt(), 2f + 2f * f)
                }
                Skins.T_LASER -> {
                    seg(c, px, py, x, y, tr.color, (f * 110f).toInt(), 6f + 8f * f)
                    seg(c, px, py, x, y, Color.WHITE, (f * 255f).toInt(), 1.5f + 2f * f)
                }
                Skins.T_ICE -> if (i % 3 == 0) {
                    shape(c, hexPath, x, y, 3f + 7f * f, t * 60f + i * 20f, tr.color, (f * 230f).toInt())
                }
                Skins.T_DOTS -> if (i % 2 == 0) circle(c, x, y, 2f + 4f * f, tr.color, (f * 240f).toInt())
                Skins.T_EMBERS -> if (i % 2 == 0) {
                    val rise = (1f - f) * 22f
                    circle(c, x + sin(i * 3.1f + t * 5f) * 5f, y - rise, 2f + 4f * f, if (i % 4 == 0) GOLD else tr.color, (f * 240f).toInt())
                }
                Skins.T_AURORA -> {
                    val col = lerpColor(0xFF2EE59D.toInt(), 0xFF7B61FF.toInt(), (sin(t * 2f + i * 0.25f) + 1f) / 2f)
                    seg(c, px, py, x, y, col, (f * 90f).toInt(), 12f + 24f * f)
                    seg(c, px, py, x, y, Color.WHITE, (f * 120f).toInt(), 1.5f + 2f * f)
                }
                Skins.T_HELIX -> {
                    val dx = x - px; val dy = y - py
                    val len = sqrt(dx * dx + dy * dy) + 0.001f
                    val o = sin(i * 0.7f - t * 12f) * 11f * f
                    val ox = -dy / len * o; val oy = dx / len * o
                    if (i % 2 == 0) {
                        circle(c, x + ox, y + oy, 2f + 3.5f * f, tr.color, (f * 240f).toInt())
                        circle(c, x - ox, y - oy, 2f + 3.5f * f, Color.WHITE, (f * 200f).toInt())
                    }
                    if (i % 4 == 0) seg(c, x + ox, y + oy, x - ox, y - oy, tr.color, (f * 90f).toInt(), 1.5f)
                }
                Skins.T_DIAMONDS -> if (i % 3 == 0) {
                    c.save(); c.translate(x, y); c.rotate(45f + t * 90f)
                    val sz = 3f + 6f * f
                    fill.color = tr.color; fill.alpha = (f * 240f).toInt()
                    c.drawRect(-sz, -sz, sz, sz, fill)
                    fill.color = Color.WHITE; fill.alpha = (f * 200f).toInt()
                    c.drawRect(-sz * 0.4f, -sz * 0.4f, sz * 0.4f, sz * 0.4f, fill)
                    c.restore()
                }
                Skins.T_RINGS -> if (i % 4 == 0) {
                    ring(c, x, y, 4f + 16f * (1f - f), tr.color, 2f + 2f * f, (f * 230f).toInt())
                }
                Skins.T_DASH -> if ((i / 2) % 2 == 0) seg(c, px, py, x, y, tr.color, (f * 240f).toInt(), 3f + 5f * f)
                Skins.T_TWISTER -> {
                    val dx = x - px; val dy = y - py
                    val len = sqrt(dx * dx + dy * dy) + 0.001f
                    for (k in 0 until 3) {
                        val o = sin(i * 0.6f - t * 14f + k * 2.094f) * 13f * f
                        if (i % 2 == 0) circle(c, x - dy / len * o, y + dx / len * o, 1.5f + 3.5f * f, rainbow[(k * 12 + i * 2 + (t * 40f).toInt()) % 36], (f * 230f).toInt())
                    }
                }
                Skins.T_ORBS -> if (i % 3 == 0) {
                    val pulse = 1f + 0.25f * sin(t * 8f + i)
                    circle(c, x, y, (4f + 9f * f) * pulse, tr.color, (f * 70f).toInt())
                    circle(c, x, y, (2f + 4f * f) * pulse, Color.WHITE, (f * 230f).toInt())
                }
                Skins.T_WAVE -> {
                    val dx = x - px; val dy = y - py
                    val len = sqrt(dx * dx + dy * dy) + 0.001f
                    val o = sin(i * 0.5f - t * 10f) * 9f * f
                    circle(c, x - dy / len * o, y + dx / len * o, 1.5f + 4f * f, tr.color, (f * 230f).toInt())
                }
                Skins.T_CHECKER -> seg(c, px, py, x, y, if ((i / 3) % 2 == 0) tr.color else Color.WHITE, (f * 230f).toInt(), 3f + 6f * f)
                Skins.T_SPARKLE -> if (i % 2 == 0) {
                    val tw = 0.5f + 0.5f * sin(t * 12f + i * 1.7f)
                    val ox = sin(i * 12.9898f) * 10f; val oy = cos(i * 78.233f) * 10f
                    circle(c, x + ox * (1f - f), y + oy * (1f - f), (1f + 3f * f) * (0.6f + tw), tr.color, (f * 255f * tw).toInt())
                }
                Skins.T_RIBBON -> {
                    seg(c, px, py, x, y, tr.color, (f * 150f).toInt(), 6f + 14f * f)
                    seg(c, px, py, x, y, Color.WHITE, (f * 170f).toInt(), 1.5f + 3f * f)
                }
                Skins.T_MATRIX -> if (i % 2 == 0) {
                    val sz = 3f + 5f * f
                    fill.color = tr.color; fill.alpha = (f * (if (((t * 10f).toInt() + i) % 3 == 0) 255f else 140f)).toInt()
                    c.drawRect(x - sz, y - sz, x + sz, y + sz, fill)
                }
            }
            px = x; py = y
        }
    }

    private fun seg(c: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, color: Int, alpha: Int, w: Float) {
        line.color = color; line.alpha = alpha; line.strokeWidth = w
        c.drawLine(x1, y1, x2, y2, line)
    }

    // ================================================================ Hilfen

    private fun makeGlow(color: Int, alpha: Int): Bitmap {
        val size = 128
        val b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val cv = Canvas(b)
        val r = Color.red(color); val g = Color.green(color); val bl = Color.blue(color)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = RadialGradient(
            size / 2f, size / 2f, size / 2f,
            intArrayOf(Color.argb(alpha, r, g, bl), Color.argb(alpha / 3, r, g, bl), Color.argb(0, r, g, bl)),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
        cv.drawCircle(size / 2f, size / 2f, size / 2f, p)
        return b
    }
}
