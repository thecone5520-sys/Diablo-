package com.example.engine

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PixelFormat
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.compose.ui.graphics.toArgb
import com.example.model.CrosshairConfig
import com.example.model.CrosshairStyle

/**
 * Standalone, non-touch-intercepting RGB Crosshair system overlay using official
 * Android WindowManager APIs. Completely account-safe: purely visual center reticle,
 * zero game file access, zero touch hijacking.
 */
class OverlayController(private val context: Context) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
    private var reticleView: CrosshairOverlayView? = null

    fun canDrawOverlays(): Boolean = Settings.canDrawOverlays(context)

    fun showOrUpdate(config: CrosshairConfig): Boolean {
        if (!canDrawOverlays() || windowManager == null) return false

        val existing = reticleView
        if (existing != null) {
            existing.updateConfig(config)
            return true
        }

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val density = context.resources.displayMetrics.density
        val sizePx = (config.sizeDp.coerceAtLeast(28f) * density * 2.2f).toInt()

        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        val wm = windowManager ?: return false
        val view = CrosshairOverlayView(context, config)
        return runCatching {
            wm.addView(view, params)
            reticleView = view
            true
        }.getOrDefault(false)
    }

    fun hide() {
        val view = reticleView ?: return
        runCatching { windowManager?.removeView(view) }
        reticleView = null
    }

    private class CrosshairOverlayView(
        context: Context,
        private var config: CrosshairConfig
    ) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeCap = Paint.Cap.ROUND
        }

        fun updateConfig(next: CrosshairConfig) {
            config = next
            invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f
            val cy = height / 2f
            val r = (minOf(width, height) * 0.28f)
            val argb = config.activeColor.copy(alpha = config.alpha).toArgb()

            paint.color = argb
            paint.strokeWidth = 4.5f
            paint.style = Paint.Style.STROKE

            when (config.style) {
                CrosshairStyle.DOT -> {
                    paint.style = Paint.Style.FILL
                    canvas.drawCircle(cx, cy, r * 0.28f, paint)
                }
                CrosshairStyle.PLUS -> {
                    val gap = r * 0.28f
                    canvas.drawLine(cx - r, cy, cx - gap, cy, paint)
                    canvas.drawLine(cx + gap, cy, cx + r, cy, paint)
                    canvas.drawLine(cx, cy - r, cx, cy - gap, paint)
                    canvas.drawLine(cx, cy + gap, cx, cy + r, paint)
                }
                CrosshairStyle.CIRCLE -> {
                    canvas.drawCircle(cx, cy, r * 0.72f, paint)
                    paint.style = Paint.Style.FILL
                    canvas.drawCircle(cx, cy, 4f, paint)
                }
                CrosshairStyle.DYNAMIC -> {
                    canvas.drawCircle(cx, cy, r * 0.65f, paint)
                    val inner = r * 0.3f
                    val outer = r * 1.15f
                    canvas.drawLine(cx - outer, cy, cx - inner, cy, paint)
                    canvas.drawLine(cx + inner, cy, cx + outer, cy, paint)
                    canvas.drawLine(cx, cy - outer, cx, cy - inner, paint)
                    canvas.drawLine(cx, cy + inner, cx, cy + outer, paint)
                    paint.style = Paint.Style.FILL
                    canvas.drawCircle(cx, cy, 4f, paint)
                }
            }
        }
    }
}
