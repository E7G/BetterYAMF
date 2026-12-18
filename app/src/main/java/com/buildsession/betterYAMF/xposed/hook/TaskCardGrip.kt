package com.buildsession.betterYAMF.xposed.hook

/**
 * One grip per claimed Quickstep gesture. Position is evaluated directly from
 * the most recent finger sample; only the grip, never the finger, is clamped.
 * The system can already have shrunk the card far away before we take over.
 */
internal class TaskCardGrip(
    x: Float, y: Float, left: Float, top: Float,
    width: Float, height: Float, density: Float
) {
    private val gripX = fraction(x - left, width, density)
    private val gripY = fraction(y - top, height, density)

    fun left(x: Float, width: Float, displayWidth: Int): Float =
        origin(x, width, gripX, 0, displayWidth)

    fun top(y: Float, height: Float, statusBar: Int, displayHeight: Int): Float =
        origin(y, height, gripY, statusBar, displayHeight)

    private fun fraction(offset: Float, span: Float, density: Float): Float {
        if (span <= 0f || !span.isFinite() || !offset.isFinite()) return .5f
        // Keep a small area under the fingertip even when grabbing a rounded corner.
        val inset = minOf(.10f, 24f * density / span)
        return (offset / span).coerceIn(inset, 1f - inset)
    }

    private fun origin(finger: Float, size: Float, grip: Float, start: Int, end: Int): Float {
        val limit = end - size
        return (finger - size * grip).coerceIn(minOf(start.toFloat(), limit), limit)
    }
}
