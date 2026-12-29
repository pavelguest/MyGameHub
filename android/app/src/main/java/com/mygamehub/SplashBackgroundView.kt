package com.mygamehub

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Animated launch background for MyGameHub.
 *
 * The scene intentionally mirrors the app icon: a neon gamepad floating in a
 * deep-space aurora, with an orbit, twinkling stars and the icon accent colours.
 */
class SplashBackgroundView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private fun dp(value: Float): Float = value * density
    private fun sp(value: Float): Float = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_SP,
        value,
        resources.displayMetrics,
    )

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val sparklePath = Path()
    private val logo: Bitmap = BitmapFactory.decodeResource(resources, R.drawable.splash_logo)

    private data class Star(
        val x: Float,
        val y: Float,
        val radius: Float,
        val phase: Float,
        val speed: Float,
        val alpha: Float,
    )

    private val stars = ArrayList<Star>(120)

    private var startedAt = 0L

    private var backgroundGradient: LinearGradient? = null
    private var violetGlow: RadialGradient? = null
    private var cyanGlow: RadialGradient? = null
    private var magentaGlow: RadialGradient? = null
    private var indigoGlow: RadialGradient? = null
    private var vignette: RadialGradient? = null
    private var logoHalo: RadialGradient? = null
    private var cometGlow: RadialGradient? = null

    private var logoSize = 0f
    private var logoCenterX = 0f
    private var logoCenterY = 0f
    private var orbitRadiusX = 0f
    private var orbitRadiusY = 0f
    private var brandBaseline = 0f
    private var dotsCenterY = 0f

    init {
        val random = Random(20261202)
        repeat(110) {
            stars += Star(
                x = random.nextFloat(),
                y = random.nextFloat(),
                radius = dp(0.7f + random.nextFloat() * 1.8f),
                phase = random.nextFloat() * 6.2831855f,
                speed = 0.35f + random.nextFloat() * 0.9f,
                alpha = 0.12f + random.nextFloat() * 0.45f,
            )
        }
        paint.isFilterBitmap = true
        paint.isDither = true
        starPaint.isFilterBitmap = true
        cometGlow = radialGradient(
            dp(24f),
            intArrayOf(
                argb(0x9BF3FF, 0.60f),
                argb(0x9BF3FF, 0.14f),
                Color.TRANSPARENT,
            ),
        )
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w == 0 || h == 0) return

        val width = w.toFloat()
        val height = h.toFloat()
        val base = minOf(width, height)

        backgroundGradient = LinearGradient(
            0f,
            0f,
            width,
            height,
            intArrayOf(
                Color.rgb(0x2A, 0x18, 0x57),
                Color.rgb(0x17, 0x10, 0x2E),
                Color.rgb(0x07, 0x07, 0x0F),
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
        )

        violetGlow = radialGradient(
            base * 0.64f,
            intArrayOf(argb(0x8B5BFF, 0.55f), argb(0x8B5BFF, 0.22f), Color.TRANSPARENT),
        )
        cyanGlow = radialGradient(
            base * 0.60f,
            intArrayOf(argb(0x18C9E6, 0.40f), argb(0x18C9E6, 0.14f), Color.TRANSPARENT),
        )
        magentaGlow = radialGradient(
            base * 0.40f,
            intArrayOf(argb(0xE0479E, 0.24f), argb(0xE0479E, 0.06f), Color.TRANSPARENT),
        )
        indigoGlow = radialGradient(
            base * 0.45f,
            intArrayOf(argb(0x3552FF, 0.22f), argb(0x3552FF, 0.05f), Color.TRANSPARENT),
        )

        vignette = RadialGradient(
            width / 2f,
            height / 2f,
            maxOf(width, height) * 0.72f,
            intArrayOf(argb(0x05050C, 0f), argb(0x05050C, 0.07f), argb(0x05050C, 0.55f)),
            floatArrayOf(0f, 0.62f, 1f),
            Shader.TileMode.CLAMP,
        )

        logoHalo = radialGradient(
            base * 0.55f,
            intArrayOf(argb(0x8B5BFF, 0.28f), argb(0x22D3EE, 0.10f), Color.TRANSPARENT),
        )

        logoCenterX = width / 2f
        logoCenterY = height * 0.455f
        logoSize = base * 1.05f
        orbitRadiusX = base * 0.45f
        orbitRadiusY = base * 0.17f

        // The logo canvas has generous transparent padding; the emblem itself is
        // roughly 40% of that canvas in height at the scale used for splash_logo.png.
        val emblemHalfHeight = logoSize * (414f / 1024f) / 2f
        brandBaseline = logoCenterY + emblemHalfHeight + dp(32f)
        dotsCenterY = brandBaseline + dp(34f)
    }

    override fun onDraw(canvas: Canvas) {
        if (startedAt == 0L) startedAt = System.nanoTime()
        val time = (System.nanoTime() - startedAt) / 1_000_000_000f
        val width = width.toFloat()
        val height = height.toFloat()

        drawBackground(canvas, width, height, time)
        drawStars(canvas, width, height, time)
        drawOrbit(canvas, time)

        // Soft halo behind the floating gamepad.
        canvas.save()
        canvas.translate(logoCenterX, logoCenterY)
        paint.shader = logoHalo
        paint.alpha = (155f + 55f * sin(time * 1.1f)).toInt().coerceIn(0, 255)
        canvas.drawCircle(0f, 0f, minOf(width, height) * 0.55f, paint)
        canvas.restore()
        paint.alpha = 255

        drawLogo(canvas, time)
        drawBranding(canvas)
        drawLoadingDots(canvas, time)

        postInvalidateOnAnimation()
    }

    private fun drawBackground(canvas: Canvas, width: Float, height: Float, time: Float) {
        paint.alpha = 255
        paint.style = Paint.Style.FILL
        paint.shader = backgroundGradient
        canvas.drawRect(0f, 0f, width, height, paint)

        drawGlow(
            canvas,
            violetGlow,
            width * (0.22f + 0.05f * sin(time * 0.18f)),
            height * (0.20f + 0.03f * cos(time * 0.15f)),
            width * 0.64f,
            0.86f + 0.14f * sin(time * 0.40f),
        )
        drawGlow(
            canvas,
            cyanGlow,
            width * (0.82f + 0.04f * cos(time * 0.13f)),
            height * (0.72f + 0.04f * sin(time * 0.17f)),
            width * 0.60f,
            0.86f + 0.14f * cos(time * 0.35f),
        )
        drawGlow(
            canvas,
            magentaGlow,
            width * 0.86f,
            height * 0.08f,
            width * 0.40f,
            0.75f + 0.25f * sin(time * 0.50f),
        )
        drawGlow(
            canvas,
            indigoGlow,
            width * 0.08f,
            height * 0.85f,
            width * 0.45f,
            0.80f + 0.20f * cos(time * 0.30f),
        )

        paint.shader = vignette
        paint.alpha = 255
        canvas.drawRect(0f, 0f, width, height, paint)
    }

    private fun drawStars(canvas: Canvas, width: Float, height: Float, time: Float) {
        starPaint.style = Paint.Style.FILL
        for (star in stars) {
            val twinkle = 0.55f + 0.45f * sin(time * star.speed * 2f + star.phase)
            val alpha = (star.alpha * twinkle * 255f).toInt().coerceIn(0, 255)
            starPaint.color = Color.argb(alpha, 255, 255, 255)
            canvas.drawCircle(star.x * width, star.y * height, star.radius, starPaint)
        }

        drawSparkle(
            canvas,
            width * 0.17f,
            height * 0.28f,
            dp(11f),
            0.45f + 0.35f * sin(time * 1.20f),
            time * 12f,
        )
        drawSparkle(
            canvas,
            width * 0.84f,
            height * 0.62f,
            dp(16f),
            0.50f + 0.30f * cos(time * 1.05f),
            -time * 9f,
        )
        drawSparkle(
            canvas,
            width * 0.76f,
            height * 0.17f,
            dp(7f),
            0.30f + 0.25f * sin(time * 1.50f + 1f),
            time * 15f,
        )
    }

    private fun drawOrbit(canvas: Canvas, time: Float) {
        val cx = logoCenterX
        val cy = logoCenterY

        canvas.save()
        canvas.rotate(-9f, cx, cy)
        paint.shader = null
        paint.alpha = 255
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = dp(1.2f)
        paint.color = Color.argb(30, 255, 255, 255)
        canvas.drawOval(
            RectF(cx - orbitRadiusX, cy - orbitRadiusY, cx + orbitRadiusX, cy + orbitRadiusY),
            paint,
        )
        canvas.restore()

        // A bright comet with a short fading tail.
        val headAngle = time * 0.55f
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = dp(1.7f)
        for (i in 0..16) {
            val from = orbitPoint(headAngle - i * 0.022f)
            val to = orbitPoint(headAngle - (i + 1) * 0.022f)
            paint.color = Color.argb(((1f - i / 17f) * 70f).toInt(), 0x7F, 0xED, 0xFF)
            canvas.drawLine(from.x, from.y, to.x, to.y, paint)
        }

        val head = orbitPoint(headAngle)
        canvas.save()
        canvas.translate(head.x, head.y)
        paint.shader = cometGlow
        paint.alpha = 255
        paint.style = Paint.Style.FILL
        canvas.drawCircle(0f, 0f, dp(24f), paint)
        canvas.restore()
        paint.shader = null
        paint.color = Color.argb(245, 235, 255, 255)
        canvas.drawCircle(head.x, head.y, dp(2.4f), paint)

        // Small game tokens orbiting the hub.
        val tokenColors = intArrayOf(0xFF6B8A.toInt(), 0xFFCE5C.toInt(), 0x5BE7B0.toInt())
        paint.style = Paint.Style.FILL
        for (i in tokenColors.indices) {
            val angle = time * 0.12f + 2.2f + i * 2.1f
            val point = orbitPoint(angle)
            paint.color = Color.argb(
                46,
                Color.red(tokenColors[i]),
                Color.green(tokenColors[i]),
                Color.blue(tokenColors[i]),
            )
            canvas.drawCircle(point.x, point.y, dp(7.5f), paint)
            paint.color = tokenColors[i]
            canvas.drawCircle(point.x, point.y, dp(3f), paint)
        }
    }

    private fun drawLogo(canvas: Canvas, time: Float) {
        val bob = sin(time * 1.30f) * dp(5f)
        val tilt = sin(time * 0.55f) * 1.1f

        canvas.save()
        canvas.translate(logoCenterX, logoCenterY + bob)
        canvas.rotate(tilt)
        paint.shader = null
        paint.alpha = 255
        paint.style = Paint.Style.FILL
        val half = logoSize / 2f
        canvas.drawBitmap(logo, null, RectF(-half, -half, half, half), paint)
        canvas.restore()
    }

    private fun drawBranding(canvas: Canvas) {
        paint.shader = null
        paint.alpha = 255
        paint.style = Paint.Style.FILL
        paint.color = Color.argb(215, 255, 255, 255)
        paint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        paint.textSize = sp(13f)
        paint.letterSpacing = 0.26f
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("MY GAME HUB", logoCenterX, brandBaseline, paint)
    }

    private fun drawLoadingDots(canvas: Canvas, time: Float) {
        val colors = intArrayOf(0xFF6B8A.toInt(), 0xFFCE5C.toInt(), 0x5BE7B0.toInt())
        val spacing = dp(14f)
        val totalWidth = spacing * (colors.size - 1)

        paint.shader = null
        paint.style = Paint.Style.FILL
        for (i in colors.indices) {
            val x = logoCenterX - totalWidth / 2f + i * spacing
            val pulse = 0.5f + 0.5f * sin(time * 3.4f - i * 0.9f)
            val radius = dp(2.6f + 1.1f * pulse)
            paint.color = Color.argb(
                (40 + 70 * pulse).toInt(),
                Color.red(colors[i]),
                Color.green(colors[i]),
                Color.blue(colors[i]),
            )
            canvas.drawCircle(x, dotsCenterY, radius * 2.2f, paint)
            paint.color = Color.argb(
                (110 + 145 * pulse).toInt(),
                Color.red(colors[i]),
                Color.green(colors[i]),
                Color.blue(colors[i]),
            )
            canvas.drawCircle(x, dotsCenterY, radius, paint)
        }
    }

    private fun drawGlow(
        canvas: Canvas,
        shader: Shader?,
        cx: Float,
        cy: Float,
        radius: Float,
        alphaScale: Float,
    ) {
        if (shader == null) return
        canvas.save()
        canvas.translate(cx, cy)
        paint.shader = shader
        paint.style = Paint.Style.FILL
        paint.alpha = (255f * alphaScale).toInt().coerceIn(0, 255)
        canvas.drawCircle(0f, 0f, radius, paint)
        canvas.restore()
        paint.alpha = 255
    }

    private fun orbitPoint(angle: Float): PointF {
        val tilt = Math.toRadians(-9.0).toFloat()
        val cosTilt = cos(tilt)
        val sinTilt = sin(tilt)
        val ellipseX = cos(angle) * orbitRadiusX
        val ellipseY = sin(angle) * orbitRadiusY
        return PointF(
            logoCenterX + ellipseX * cosTilt - ellipseY * sinTilt,
            logoCenterY + ellipseX * sinTilt + ellipseY * cosTilt,
        )
    }

    private fun drawSparkle(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        alpha: Float,
        rotation: Float,
    ) {
        starPaint.style = Paint.Style.FILL
        starPaint.color = Color.argb(
            (alpha.coerceIn(0f, 1f) * 255f).toInt(),
            255,
            255,
            255,
        )
        val inner = radius * 0.16f
        sparklePath.reset()
        sparklePath.moveTo(cx, cy - radius)
        sparklePath.lineTo(cx + inner, cy - inner)
        sparklePath.lineTo(cx + radius, cy)
        sparklePath.lineTo(cx + inner, cy + inner)
        sparklePath.lineTo(cx, cy + radius)
        sparklePath.lineTo(cx - inner, cy + inner)
        sparklePath.lineTo(cx - radius, cy)
        sparklePath.lineTo(cx - inner, cy - inner)
        sparklePath.close()
        canvas.save()
        canvas.rotate(rotation, cx, cy)
        canvas.drawPath(sparklePath, starPaint)
        canvas.restore()
    }

    private fun radialGradient(radius: Float, colors: IntArray): RadialGradient =
        RadialGradient(
            0f,
            0f,
            radius,
            colors,
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP,
        )

    private fun argb(color: Int, alpha: Float): Int = Color.argb(
        (alpha * 255f).toInt().coerceIn(0, 255),
        Color.red(color),
        Color.green(color),
        Color.blue(color),
    )
}
