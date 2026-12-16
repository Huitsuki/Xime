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

    fun applySettings(stepDp: Float) {
        this.stepDp = stepDp.coerceIn(8f, 50f)
    }
}
