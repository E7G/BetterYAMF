package com.buildsession.betterYAMF.xposed.ui.window

import com.buildsession.betterYAMF.xposed.ui.window.PadRelease.Mode
import com.buildsession.betterYAMF.xposed.ui.window.PadRelease.Point
import org.junit.Assert.*
import org.junit.Test

class PadReleaseTest {
    @Test fun velocityIsProjectedOnceAndBounded() {
        assertEquals(100, PadRelease.lead(1680f, 1200, 1.75f))
        assertEquals(-100, PadRelease.lead(-1680f, 1200, 1.75f))
        assertEquals(264, PadRelease.lead(50000f, 1200, 1.75f))
        assertEquals(0, PadRelease.lead(75f, 1200, 1.75f))
        assertEquals(0, PadRelease.lead(Float.NaN, 1200, 1.75f))
        assertEquals(0, PadRelease.lead(Float.POSITIVE_INFINITY, 1200, 1.75f))
    }

    @Test fun nearMidlineFlingChangesMiniCorner() {
        fun release(v: Float) = PadRelease.land(Mode.MINI, 440, 710, 260, 390,
            1200, 1860, 1.75f, v, v)
        assertEquals(Point(21,21), release(0f))
        assertEquals(Point(919,1449), release(1500f))
        assertEquals(Point(21,21), release(-1500f))
    }

    @Test fun rotationKeepsLogicalCorner() {
        for ((w,h) in listOf(1200 to 1860,1920 to 1130)) {
            for (corner in 0..3) {
                val p = PadRelease.land(Mode.MINI, 400, 600, 265, 350, w,h,1.75f, corner = corner)
                assertEquals(corner, PadRelease.corner(p.x + 132, p.y + 175, w,h))
                assertTrue(p.x >= 21 && p.y >= 21 && p.x + 265 <= w - 21 && p.y + 350 <= h - 21)
            }
        }
    }

    @Test fun freeWindowDoesNotBecomeMiniOrBubbleOnFling() {
        assertEquals(Point(340,180), PadRelease.land(Mode.WINDOW,240,280,490,767,1200,1770,1.75f,1680f,-1680f))
        assertEquals(Point(710,0), PadRelease.land(Mode.WINDOW,680,20,490,767,1200,1770,1.75f,1680f,-1680f))
    }

    @Test fun bubbleChoosesEdgeButKeepsHeight() {
        assertEquals(Point(1109,504),PadRelease.land(Mode.BUBBLE,545,504,80,80,1200,1860,1.75f,1380f))
        assertEquals(Point(11,63),PadRelease.land(Mode.BUBBLE,-40,-20,80,80,1200,1860,1.75f))
    }

    @Test fun inactiveCornerDoesNotMaskSide() {
        fun zone(x: Float, y: Float, mini: Boolean = false, preview: Boolean = false) =
            PadRelease.zone(x,y,1200f,1920f,mini,240f,60f,preview)
        assertEquals(0,zone(10f,20f))
        assertEquals(3,zone(1150f,1880f))
        assertEquals(-1,zone(10f,20f,true))
        assertEquals(4,zone(17f,283f))
        assertEquals(5,zone(1180f,960f,true))
        assertEquals(-1,zone(115f,960f))
        assertEquals(4,zone(115f,960f,preview=true))
        assertEquals(-1,zone(Float.NaN,96f))
    }

    @Test fun noOvershootOrRoundingDrift() {
        assertEquals(0f,PadRelease.settle(0f),0f)
        assertEquals(1f,PadRelease.settle(1f),0f)
        for (frame in 1..1000) {
            val t=frame/1000f
            val v=PadRelease.settle(t)
            assertTrue(v in 0f..1f && v>=PadRelease.settle((frame-1)/1000f))
        }
        for (mode in Mode.values()) {
            assertEquals(Point(0,0), PadRelease.land(mode,16,-12,1200,1900,350,580,2f))
        }
    }
}
