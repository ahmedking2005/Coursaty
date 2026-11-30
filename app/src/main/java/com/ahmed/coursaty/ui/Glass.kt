package com.ahmed.coursaty.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

/** iPhone-glass palette. Brand blue #1D6FB8 is the primary accent (Ahmed's spec). */
class Palette(val dark: Boolean) {
    val bg: Int = if (dark) Color.rgb(8, 13, 24) else Color.rgb(238, 244, 251)
    val card: Int = if (dark) Color.argb(168, 30, 41, 59) else Color.argb(196, 255, 255, 255)
    val cardSolid: Int = if (dark) Color.rgb(30, 41, 59) else Color.WHITE
    val stroke: Int = if (dark) Color.argb(64, 255, 255, 255) else Color.argb(120, 255, 255, 255)
    val text: Int = if (dark) Color.rgb(241, 245, 249) else Color.rgb(15, 30, 48)
    val subtext: Int = if (dark) Color.rgb(148, 163, 184) else Color.rgb(90, 110, 135)
    val accent: Int = Color.rgb(29, 111, 184)
    val accentBright: Int = if (dark) Color.rgb(56, 150, 226) else Color.rgb(29, 111, 184)
    val chipBg: Int = if (dark) Color.argb(120, 51, 65, 85) else Color.argb(170, 226, 236, 246)
    val track: Int = if (dark) Color.argb(90, 100, 116, 139) else Color.argb(90, 29, 111, 184)
    val glowA: Int = if (dark) Color.argb(120, 29, 111, 184) else Color.argb(110, 96, 165, 250)
    val glowB: Int = if (dark) Color.argb(90, 124, 77, 255) else Color.argb(80, 167, 139, 250)
    val glowC: Int = if (dark) Color.argb(80, 0, 150, 136) else Color.argb(70, 45, 212, 191)
}

fun dp(ctx: Context, v: Int): Int = (v * ctx.resources.displayMetrics.density).toInt()

fun cardDrawable(ctx: Context, p: Palette, radiusDp: Int = 20, fill: Int = p.card): GradientDrawable =
    GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(ctx, radiusDp).toFloat()
        setColor(fill)
        setStroke(dp(ctx, 1).coerceAtLeast(1), p.stroke)
    }

fun capsuleDrawable(ctx: Context, fill: Int, stroke: Int? = null): GradientDrawable =
    GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(ctx, 100).toFloat()
        setColor(fill)
        if (stroke != null) setStroke(dp(ctx, 1).coerceAtLeast(1), stroke)
    }

fun tv(
    ctx: Context, text: String, sizeSp: Float, color: Int,
    bold: Boolean = false, gravity: Int = Gravity.START
): TextView = TextView(ctx).apply {
    this.text = text
    textSize = sizeSp
    setTextColor(color)
    this.gravity = gravity
    if (bold) setTypeface(typeface, Typeface.BOLD)
    layoutDirection = View.LAYOUT_DIRECTION_RTL
}

fun vSpace(ctx: Context, hDp: Int): View = View(ctx).apply {
    layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(ctx, hDp))
}

fun hSpace(ctx: Context, wDp: Int): View = View(ctx).apply {
    layoutParams = LinearLayout.LayoutParams(dp(ctx, wDp), 1)
}

/** Soft coloured glow orbs behind everything — the content layer the glass floats over. */
class GlowView(ctx: Context, private val p: Palette) : View(ctx) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        setBackgroundColor(p.bg)
        val w = width.toFloat()
        val h = height.toFloat()
        drawOrb(canvas, w * 0.12f, h * 0.06f, w * 0.62f, p.glowA)
        drawOrb(canvas, w * 0.95f, h * 0.34f, w * 0.55f, p.glowB)
        drawOrb(canvas, w * 0.05f, h * 0.78f, w * 0.5f, p.glowC)
    }

    private fun drawOrb(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        paint.shader = RadialGradient(cx, cy, r, color, Color.TRANSPARENT, Shader.TileMode.CLAMP)
        canvas.drawCircle(cx, cy, r, paint)
        paint.shader = null
    }
}

/** iOS-style capsule button (no ripple, solid accent or frosted chip). */
fun capsuleButton(
    ctx: Context, p: Palette, text: String, filled: Boolean = true, onClick: () -> Unit
): TextView = tv(ctx, text, 14f, if (filled) Color.WHITE else p.accentBright, bold = true, gravity = Gravity.CENTER).apply {
    background = capsuleDrawable(ctx, if (filled) p.accent else p.chipBg, if (filled) null else p.stroke)
    setPadding(dp(ctx, 18), dp(ctx, 10), dp(ctx, 18), dp(ctx, 10))
    isClickable = true
    setOnClickListener { onClick() }
}

/** Rounded horizontal progress bar. */
class BarView(ctx: Context, private val p: Palette, private val accent: Int) : View(ctx) {
    var percent: Int = 0
        set(value) {
            field = value.coerceIn(0, 100)
            invalidate()
        }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val h = height.toFloat()
        val r = h / 2f
        paint.color = p.track
        canvas.drawRoundRect(0f, 0f, width.toFloat(), h, r, r, paint)
        if (percent > 0) {
            paint.color = accent
            val w = (width.toFloat() * percent / 100f).coerceAtLeast(h)
            canvas.drawRoundRect(0f, 0f, w.coerceAtMost(width.toFloat()), h, r, r, paint)
        }
    }
}

/** Circular progress ring with a centred percentage label. */
class RingView(ctx: Context, private val p: Palette, private val accent: Int) : View(ctx) {
    var percent: Int = 0
        set(value) {
            field = value.coerceIn(0, 100)
            invalidate()
        }
    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val stroke = dp(context, 9).toFloat()
        trackPaint.strokeWidth = stroke
        trackPaint.color = p.track
        arcPaint.strokeWidth = stroke
        arcPaint.color = accent
        val inset = stroke / 2 + dp(context, 2)
        val rect = RectF(inset, inset, width - inset, height - inset)
        canvas.drawArc(rect, 0f, 360f, false, trackPaint)
        if (percent > 0) canvas.drawArc(rect, -90f, 360f * percent / 100f, false, arcPaint)
        textPaint.color = p.text
        textPaint.textSize = dp(context, 17).toFloat()
        val label = "$percent٪"
        val y = height / 2f - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(label, width / 2f, y, textPaint)
    }
}
