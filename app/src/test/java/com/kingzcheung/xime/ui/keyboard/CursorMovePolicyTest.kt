package com.kingzcheung.xime.ui.keyboard

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CursorMovePolicyTest {

    @Before
    fun resetPolicy() {
        CursorMovePolicy.activationDp = 60f
        CursorMovePolicy.applySettings(20f)
    }

    @Test
    fun `光标灵敏度限制在允许范围内`() {
        CursorMovePolicy.applySettings(1f)
        assertEquals(8f, CursorMovePolicy.stepDp, 0f)

        CursorMovePolicy.applySettings(99f)
        assertEquals(50f, CursorMovePolicy.stepDp, 0f)

        CursorMovePolicy.applySettings(30f)
        assertEquals(30f, CursorMovePolicy.stepDp, 0f)
    }

    @Test
    fun `横划累计位移按步长换算步进`() {
        assertEquals(4, cursorDragSteps(85f, 20f))
        assertEquals(-4, cursorDragSteps(-85f, 20f))
        assertEquals(0, cursorDragSteps(10f, 20f))
        assertEquals(0, cursorDragSteps(100f, 0f))
    }

    @Test
    fun `光标目标位置夹在文本范围内`() {
        assertEquals(5, cursorMoveTarget(4, 1, 5))
        assertEquals(5, cursorMoveTarget(5, 1, 5))
        assertEquals(0, cursorMoveTarget(0, -1, 5))
        assertEquals(5, cursorMoveTarget(4, 10, 5))
        assertEquals(0, cursorMoveTarget(1, -10, 5))
    }
}
