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
}
