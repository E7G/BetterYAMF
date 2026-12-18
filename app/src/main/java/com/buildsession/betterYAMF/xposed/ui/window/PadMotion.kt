package com.buildsession.betterYAMF.xposed.ui.window

import kotlin.math.abs

/** Geometry in real display pixels. The threshold argument is density-scaled. */
internal object PadMotion {
    const val CLOSE = -1
    const val STAY = 0
    const val FULL = 1

    fun action(dx: Float, dy: Float, threshold: Float, cancelled: Boolean): Int {
        if (cancelled || !dx.isFinite() || !dy.isFinite() || threshold <= 0f ||
            abs(dy) < threshold || abs(dy) < abs(dx) * 1.25f) return STAY
        return if (dy > 0f) FULL else CLOSE
    }

    // Only full-size windows have a swipe handle. Leave room for the gesture
    // to start outside the system-owned bottom strip and continue downwards.
    fun usableHeight(height: Int, top: Int, bottom: Int, density: Float, handle: Boolean): Int {
        val reserve = if (handle) maxOf(48f * density, bottom + 16f * density).toInt()
            else bottom.coerceAtLeast(0)
        return (height - top.coerceAtLeast(0) - reserve).coerceAtLeast(1)
    }

    fun downThreshold(remaining: Float, density: Float): Float =
        (remaining * 0.75f).coerceIn(24f * density, 76f * density)

    fun clamp(value: Int, screen: Int, size: Int, margin: Int): Int {
        val span = (screen - size).coerceAtLeast(0)
        val gap = margin.coerceIn(0, span / 2)
        return value.coerceIn(gap, span - gap)
    }

    fun edge(x: Int, screen: Int, size: Int, margin: Int): Int =
        clamp(if (x + size / 2 < screen / 2) 0 else screen, screen, size, margin)
}
