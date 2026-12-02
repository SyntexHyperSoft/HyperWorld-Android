package com.example.ui.components

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Кастомный View с Canvas, рисующий медленно летящие светящиеся
 * неоновые частицы (золото #FFD76A и циан #7FD8FF) на тёмном фоне #05070F.
 */
class ParticlesView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // Модель отдельной светящейся частицы
    private data class Particle(
        var x: Float,
        var y: Float,
        var radiusPx: Float,
        var speedXPx: Float,
        var speedYPx: Float,
        var baseAlpha: Float,
        var twinklePhase: Float,
        var twinkleSpeed: Float,
        var isGold: Boolean
    )

    private val particles = mutableListOf<Particle>()
    private val particleCount = 58
    private val density = resources.displayMetrics.density

    private val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private var ambientGradient: RadialGradient? = null
    private var lastFrameTimeNs = 0L
    private var elapsedSeconds = 0f

    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 1000L
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            val now = System.nanoTime()
            if (lastFrameTimeNs != 0L) {
                // Ограничиваем шаг времени, чтобы при возврате из фона не было скачка
                val dt = ((now - lastFrameTimeNs) / 1_000_000_000f).coerceIn(0f, 0.05f)
                elapsedSeconds += dt
                updateParticles(dt)
                invalidate()
            }
            lastFrameTimeNs = now
        }
    }

    init {
        setBackgroundColor(COLOR_BG)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w <= 0 || h <= 0) return

        // Мягкое фоновое свечение по центру экрана для глубины сцены
        ambientGradient = RadialGradient(
            w * 0.5f,
            h * 0.42f,
            maxOf(w, h) * 0.72f,
            intArrayOf(
                Color.argb(38, 127, 216, 255),
                Color.argb(24, 255, 215, 106),
                COLOR_BG
            ),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
        bgPaint.shader = ambientGradient

        if (particles.isEmpty()) {
            seedParticles(w.toFloat(), h.toFloat())
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        lastFrameTimeNs = System.nanoTime()
        if (!animator.isStarted) {
            animator.start()
        }
    }

    override fun onDetachedFromWindow() {
        animator.cancel()
        super.onDetachedFromWindow()
    }

    // Первичная генерация частиц равномерно по всей площади Canvas
    private fun seedParticles(width: Float, height: Float) {
        particles.clear()
        val random = Random(System.currentTimeMillis())
        repeat(particleCount) { index ->
            val isGold = index % 2 == 0
            val radiusDp = 1.4f + random.nextFloat() * 2.6f
            particles.add(
                Particle(
                    x = random.nextFloat() * width,
                    y = random.nextFloat() * height,
                    radiusPx = radiusDp * density,
                    speedXPx = (random.nextFloat() - 0.5f) * 14f * density,
                    speedYPx = -(8f + random.nextFloat() * 20f) * density,
                    baseAlpha = 0.35f + random.nextFloat() * 0.55f,
                    twinklePhase = random.nextFloat() * (2f * PI.toFloat()),
                    twinkleSpeed = 0.8f + random.nextFloat() * 1.6f,
                    isGold = isGold
                )
            )
        }
    }

    // Обновление координат частиц с плавным синусоидальным дрейфом
    private fun updateParticles(dt: Float) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        for (p in particles) {
            val driftOffset = cos(elapsedSeconds * 0.7f + p.twinklePhase) * 6f * density * dt
            p.x += p.speedXPx * dt + driftOffset
            p.y += p.speedYPx * dt

            val margin = p.radiusPx * 4f
            if (p.y < -margin) {
                p.y = h + margin
                p.x = Random.nextFloat() * w
            }
            if (p.x < -margin) p.x = w + margin
            if (p.x > w + margin) p.x = -margin
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(COLOR_BG)
        if (ambientGradient != null) {
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
        }

        for (p in particles) {
            val twinkle = 0.55f + 0.45f * sin(elapsedSeconds * p.twinkleSpeed + p.twinklePhase)
            val alpha = (p.baseAlpha * twinkle).coerceIn(0.1f, 1f)

            val r = if (p.isGold) 255 else 127
            val g = if (p.isGold) 215 else 216
            val b = if (p.isGold) 106 else 255

            // Внешнее мягкое неоновое ореольное свечение
            glowPaint.color = Color.argb((alpha * 42).toInt(), r, g, b)
            canvas.drawCircle(p.x, p.y, p.radiusPx * 3.8f, glowPaint)

            // Средний световой слой
            glowPaint.color = Color.argb((alpha * 95).toInt(), r, g, b)
            canvas.drawCircle(p.x, p.y, p.radiusPx * 2.0f, glowPaint)

            // Яркое ядро частицы
            corePaint.color = Color.argb((alpha * 255).toInt(), r, g, b)
            canvas.drawCircle(p.x, p.y, p.radiusPx, corePaint)
        }
    }

    companion object {
        private val COLOR_BG = Color.parseColor("#05070F")
    }
}
