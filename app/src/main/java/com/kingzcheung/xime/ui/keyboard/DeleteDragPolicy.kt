package com.kingzcheung.xime.ui.keyboard

/**
 * 删除键手势策略：关闭上滑清空后的左滑删除距离换算。
 *
 * 距离均为 dp，左滑距离指按下点往左的累计位移。
 * 三个参数是可变变量：调整手感时直接改默认值即可（默认值保持当前行为），
 * 后续若要做成设置项，也可在运行时覆盖它们。
 */
internal object DeleteDragPolicy {
    /** 开始生效前的最小左移距离，过滤按压抖动。 */
    var engageDp: Float = 16f

    /** 每多左移这么多距离，多删 1 个字符。 */
    var stepDp: Float = 20f

    /** 组合态：左移到该距离后整段候选拼音一次性清空。 */
    var composeClearDp: Float = 60f

    /** 按设置里的「触发距离」「每字距离」更新策略；组合态清空阈值同步为 3 步。 */
    fun applySettings(engageDp: Float, stepDp: Float) {
        this.engageDp = engageDp.coerceIn(8f, 30f)
        this.stepDp = stepDp.coerceIn(10f, 30f)
        composeClearDp = this.stepDp * 3f
    }

    /** 空闲态：按左移距离换算可删除的字符数（不含 engage 段）。 */
    fun stepsFor(leftDistanceDp: Float): Int {
        if (leftDistanceDp <= engageDp) return 0
        return ((leftDistanceDp - engageDp) / stepDp).toInt()
    }

    /** 组合态是否已达到整段清空阈值。 */
    fun shouldClearComposition(leftDistanceDp: Float): Boolean =
        leftDistanceDp >= composeClearDp
}
