package com.kingzcheung.xime.ui.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeleteDragPolicyTest {

    @Test
    fun `未超过生效距离不删除`() {
        assertEquals(0, DeleteDragPolicy.stepsFor(0f))
        assertEquals(0, DeleteDragPolicy.stepsFor(DeleteDragPolicy.engageDp))
        assertEquals(0, DeleteDragPolicy.stepsFor(DeleteDragPolicy.engageDp + DeleteDragPolicy.stepDp - 0.1f))
    }

    @Test
    fun `超过生效距离后按步长换算删除数量`() {
        assertEquals(
            1,
            DeleteDragPolicy.stepsFor(DeleteDragPolicy.engageDp + DeleteDragPolicy.stepDp),
        )
        assertEquals(
            3,
            DeleteDragPolicy.stepsFor(DeleteDragPolicy.engageDp + DeleteDragPolicy.stepDp * 3 + 1f),
        )
        assertEquals(
            0,
            DeleteDragPolicy.stepsFor(-20f),
        )
    }

    @Test
    fun `组合态按阈值整段清空`() {
        assertFalse(DeleteDragPolicy.shouldClearComposition(DeleteDragPolicy.composeClearDp - 0.1f))
        assertTrue(DeleteDragPolicy.shouldClearComposition(DeleteDragPolicy.composeClearDp))
        assertTrue(DeleteDragPolicy.shouldClearComposition(DeleteDragPolicy.composeClearDp + 50f))
    }
}
