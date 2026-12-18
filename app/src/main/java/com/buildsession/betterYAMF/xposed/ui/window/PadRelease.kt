package com.buildsession.betterYAMF.xposed.ui.window

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt

/** Screen-space geometry shared by drag previews, releases and rotation. */
internal object PadRelease {
    data class Point(val x: Int, val y: Int)
    enum class Mode { WINDOW, MINI, BUBBLE }

    // Project finger velocity, not the velocity relative to the moving overlay.
    // A mouse or a stationary release must not introduce a drift.
    fun lead(speed: Float, extent: Int, density: Float): Int {
        if (!speed.isFinite() || extent <= 0 || density <= 0f || abs(speed) < 90f * density) return 0
        val limit = minOf(extent * 0.22f, density * 190f)
        return (speed / 16.8f).coerceIn(-limit, limit).roundToInt()
    }

    fun corner(x: Int, y: Int, sw: Int, sh: Int): Int =
        (if (x >= sw / 2) 1 else 0) + (if (y >= sh / 2) 2 else 0)

    fun land(mode: Mode, x: Int, y: Int, w: Int, h: Int, sw: Int, sh: Int,
             density: Float, vx: Float = 0f, vy: Float = 0f, corner: Int? = null): Point {
        val px = x + lead(vx, sw, density)
        val py = y + lead(vy, sh, density)
        fun gap(dp: Int) = (dp * density).roundToInt()
        return when (mode) {
            Mode.WINDOW -> Point(PadMotion.clamp(px, sw, w, 0), PadMotion.clamp(py, sh, h, 0))
            Mode.BUBBLE -> Point(PadMotion.edge(px, sw, w, gap(6)), PadMotion.clamp(py, sh, h, gap(36)))
            Mode.MINI -> {
                val side = corner?.takeIf { it in 0..3 } ?: PadRelease.corner(px + w / 2, py + h / 2, sw, sh)
                Point(PadMotion.clamp(if (side and 1 == 0) 0 else sw, sw, w, gap(12)),
                    PadMotion.clamp(if (side and 2 == 0) 0 else sh, sh, h, gap(12)))
            }
        }
    }

    // A single monotonic, critically damped curve for both axes. Normalize
    // the last sample to land exactly on the target, even on a slow frame.
    fun settle(t: Float): Float {
        if (t <= 0f) return 0f
        if (t >= 1f) return 1f
        val u = 7f * t
        return (1f - (1f + u) * exp(-u)) / (1f - 8f * exp(-7f))
    }

    // Corners have priority only inside the actual trigger. A close but
    // inactive corner must not shadow the adjacent side pin zone.
    fun zone(x: Float, y: Float, sw: Float, sh: Float, mini: Boolean,
             radius: Float, side: Float, preview: Boolean = false): Int {
        if (!x.isFinite() || !y.isFinite() || sw <= 0 || sh <= 0) return -1
        val dx = minOf(x, sw - x).coerceAtLeast(0f)
        val dy = minOf(y, sh - y).coerceAtLeast(0f)
        val reach = if (preview) radius * 1.55f else radius
        if (!mini && dx * dx + dy * dy <= reach * reach)
            return corner(x.roundToInt(), y.roundToInt(), sw.roundToInt(), sh.roundToInt())
        if (dy >= sh * .10f && dx <= side * (if (preview) 2.5f else 1f))
            return if (x < sw / 2f) 4 else 5
        return -1
    }
}
