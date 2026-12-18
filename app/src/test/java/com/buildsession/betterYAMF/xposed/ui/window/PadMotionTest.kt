package com.buildsession.betterYAMF.xposed.ui.window

import org.junit.Assert.assertEquals
import org.junit.Test

class PadMotionTest {
    @Test fun verticalActions() {
        assertEquals(PadMotion.CLOSE, PadMotion.action(5f,-76f,76f,false))
        assertEquals(PadMotion.FULL, PadMotion.action(0f,100f,76f,false))
    }
    @Test fun noAccidentalActions() {
        assertEquals(PadMotion.STAY, PadMotion.action(0f,-150f,76f,true))
        assertEquals(PadMotion.STAY, PadMotion.action(0f,75f,76f,false))
        assertEquals(PadMotion.STAY, PadMotion.action(100f,-118f,76f,false))
        assertEquals(PadMotion.STAY, PadMotion.action(Float.NaN,150f,76f,false))
    }
    @Test fun bottomStripOnPad() {
        val usable = PadMotion.usableHeight(1200, 49, 56, 1.75f, true)
        assertEquals(1067, usable)
        val handleY = 49 + usable - 37
        val threshold = PadMotion.downThreshold(1200f - handleY, 1.75f)
        assertEquals(PadMotion.FULL, PadMotion.action(2f, 1185f - handleY, threshold, false))
        assertEquals(PadMotion.STAY, PadMotion.action(2f, 34f, threshold, false))
    }

    @Test fun largerInsetsAndCompactWindows() {
        assertEquals(1095, PadMotion.usableHeight(1200, 49, 56, 1.75f, false))
        assertEquals(1003, PadMotion.usableHeight(1200, 49, 120, 1.75f, true))
        assertEquals(1067, PadMotion.usableHeight(1200, 49, 0, 1.75f, true))
        assertEquals(1, PadMotion.usableHeight(40, 49, 56, 1.75f, true))
        assertEquals(133f, PadMotion.downThreshold(900f, 1.75f), 0.01f)
    }

    @Test fun bottomMiniClearsTabletTaskbar() {
        for (bottom in listOf(0, 56, 120)) {
            val usable = PadMotion.usableHeight(1200, 49, bottom, 1.75f, false)
            val mini = PadRelease.land(PadRelease.Mode.MINI, 0, 0, 260, 390,
                1920, usable, 1.75f, corner = 3)
            assertEquals(1200 - bottom - 21, 49 + mini.y + 390)
        }
    }

    @Test fun snapWithinDisplay() {
        assertEquals(8, PadMotion.edge(30,1920,400,8))
        assertEquals(1512, PadMotion.edge(960,1920,400,8))
        assertEquals(0, PadMotion.clamp(10,1200,1300,8))
        assertEquals(1, PadMotion.clamp(-9,1200,1198,8))
    }
}
