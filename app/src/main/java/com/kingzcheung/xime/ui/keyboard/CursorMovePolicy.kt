package com.kingzcheung.xime.ui.keyboard

/**
 * 按住空格/键盘横向拖动移动光标的策略。
 *
 * 距离均为 dp；数值越小越灵敏。
 */
internal object CursorMovePolicy {
    /** 每移动一个字符需要横向滑动的距离。 */
    var stepDp: Float = 20f

    /** 开始移动光标前需要超过的横向距离。 */
    var activationDp: Float = 60f

    /** 空格键上开始接管为光标拖动的横向阈值（比父层整键盘手势更早消费，避免事件漏给其他键）。 */
    var spaceDragActivationDp: Float = 4f

    fun applySettings(stepDp: Float) {
        this.stepDp = stepDp.coerceIn(8f, 50f)
    }
}

/** 横划累计位移换算成整数步进。 */
internal fun cursorDragSteps(accumPx: Float, stepPx: Float): Int =
    if (stepPx <= 0f) 0 else (accumPx / stepPx).toInt()

/** 光标目标位置统一夹在文本范围内。 */
internal fun cursorMoveTarget(current: Int, direction: Int, length: Int): Int =
    (current + direction).coerceIn(0, length.coerceAtLeast(0))
