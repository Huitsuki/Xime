package com.kingzcheung.xime.ui.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DeleteDragPolicyTest {

    @Before
    fun resetPolicy() {
        DeleteDragPolicy.applySettings(16f, 20f)
    }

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

    @Test
    fun `删除距离滑条联动步长和清空阈值`() {
        DeleteDragPolicy.applySettings(16f, 10f)
        assertEquals(10f, DeleteDragPolicy.stepDp, 0f)
        assertEquals(30f, DeleteDragPolicy.composeClearDp, 0f)

        DeleteDragPolicy.applySettings(16f, 30f)
        assertEquals(30f, DeleteDragPolicy.stepDp, 0f)
        assertEquals(90f, DeleteDragPolicy.composeClearDp, 0f)
    }

    @Test
    fun `删除距离限制在允许范围内`() {
        DeleteDragPolicy.applySettings(16f, 1f)
        assertEquals(10f, DeleteDragPolicy.stepDp, 0f)

        DeleteDragPolicy.applySettings(16f, 99f)
        assertEquals(30f, DeleteDragPolicy.stepDp, 0f)
    }

    @Test
    fun `触发距离可独立调节并限制范围`() {
        DeleteDragPolicy.applySettings(8f, 20f)
        assertEquals(8f, DeleteDragPolicy.engageDp, 0f)
        assertEquals(20f, DeleteDragPolicy.stepDp, 0f)
        assertEquals(0, DeleteDragPolicy.stepsFor(8f))

        DeleteDragPolicy.applySettings(30f, 20f)
        assertEquals(30f, DeleteDragPolicy.engageDp, 0f)
        assertEquals(0, DeleteDragPolicy.stepsFor(29f))

        DeleteDragPolicy.applySettings(1f, 20f)
        assertEquals(8f, DeleteDragPolicy.engageDp, 0f)
        DeleteDragPolicy.applySettings(99f, 20f)
        assertEquals(30f, DeleteDragPolicy.engageDp, 0f)
    }
}
