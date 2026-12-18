package com.buildsession.betterYAMF.xposed.hook

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskCardGripTest {
    // MI PAD 4: 1200 x 1920, 280 dpi. Old anchor: (1.35, 1.50).
    private val grip = TaskCardGrip(945f,1378f,349f,395f,442f,655f,1.75f)

    @Test fun portraitHandoffProjectsOutsideFingerIntoCard() {
        val left = grip.left(945f,442f,1200)
        val top = grip.top(1378f,655f,49,1920)
        assertEquals(545f, left, .01f)
        assertEquals(765f, top, .01f)
        assertEquals(42f, left + 442f - 945f, .01f)
        assertEquals(42f, top + 655f - 1378f, .01f)
    }

    @Test fun sameSizeFollowsDeltasWithoutLag() {
        assertEquals(-135f,grip.left(810f,442f,1200)-grip.left(945f,442f,1200),.01f)
        assertEquals(-218f,grip.top(1160f,655f,49,1920)-grip.top(1378f,655f,49,1920),.01f)
    }

    @Test fun interiorGripDoesNotJumpOnTakeover() {
        val g = TaskCardGrip(435f,780f,100f,80f,750f,1160f,1.75f)
        assertEquals(100f,g.left(435f,750f,1200),.01f)
        assertEquals(80f,g.top(780f,1160f,49,1920),.01f)
    }

    @Test fun shrinkingAndTurningBackStayAttached() {
        for (i in 0..200) {
            val t = 1f - kotlin.math.abs(100 - i) / 100f
            val x = 945f + 220f*t
            val y = 1378f - 1290f*t
            checkContact(grip,x,y,442f + 48f*t,655f + 10f*t,1200,1920)
        }
    }

    @Test fun landscapeBoundsAndOffCentreSwipe() {
        val g = TaskCardGrip(1640f,1030f,190f,210f,920f,590f,1.75f)
        for (i in 0..100) {
            val t = i/100f
            checkContact(g,1640f + 260f*t,1030f - 956f*t,920f - 430f*t,590f + 75f*t,1920,1200)
        }
    }

    @Test fun fullDisplayCardAndUpperLeftGrab() {
        val g = TaskCardGrip(1f,1f,120f,150f,490f,665f,1.75f)
        assertEquals(0f,g.left(600f,1200f,1200),.01f)
        assertEquals(0f,g.top(1500f,1920f,49,1920),.01f)
        checkContact(g,2f,50f,490f,665f,1200,1920)
    }

    private fun checkContact(g: TaskCardGrip,x: Float,y: Float,w: Float,h: Float,sw: Int,sh: Int) {
        val l = g.left(x,w,sw)
        val t = g.top(y,h,49,sh)
        assertTrue(l >= 0f && t >= 49f && l+w <= sw+.01f && t+h <= sh+.01f)
        assertTrue(x in l..(l+w) && y in t..(t+h))
    }
}
