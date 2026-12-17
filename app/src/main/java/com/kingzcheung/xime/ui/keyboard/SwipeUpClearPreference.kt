package com.kingzcheung.xime.ui.keyboard

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.kingzcheung.xime.settings.SettingsPreferences

/**
 * 观察「关闭上滑清空」开关；设置页切换后键盘即时生效。
 */
@Composable
internal fun rememberSwipeUpClearDisabled(): Boolean {
    val context = LocalContext.current
    var disabled by remember(context) {
        mutableStateOf(SettingsPreferences.isSwipeUpClearDisabled(context))
    }
    DisposableEffect(context) {
        val prefs = SettingsPreferences.getPrefsPublic(context)
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == SettingsPreferences.KEY_DISABLE_SWIPE_UP_CLEAR) {
                disabled = SettingsPreferences.isSwipeUpClearDisabled(context)
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return disabled
}

/** 观察删除拖动的触发距离与每字距离；设置页调整后键盘即时生效。 */
@Composable
internal fun rememberDeleteDragSettings(): Pair<Float, Float> {
    val context = LocalContext.current
    var engageDp by remember(context) {
        mutableStateOf(SettingsPreferences.getDeleteDragEngageDp(context))
    }
    var stepDp by remember(context) {
        mutableStateOf(SettingsPreferences.getDeleteDragStepDp(context))
    }
    DisposableEffect(context) {
        val prefs = SettingsPreferences.getPrefsPublic(context)
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            when (key) {
                SettingsPreferences.KEY_DELETE_DRAG_ENGAGE_DP ->
                    engageDp = SettingsPreferences.getDeleteDragEngageDp(context)
                SettingsPreferences.KEY_DELETE_DRAG_STEP_DP ->
                    stepDp = SettingsPreferences.getDeleteDragStepDp(context)
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return engageDp to stepDp
}

/** 观察光标移动灵敏度滑条；设置页调整后键盘即时生效。 */
@Composable
internal fun rememberCursorMoveStepDp(): Float {
    val context = LocalContext.current
    var stepDp by remember(context) {
        mutableStateOf(SettingsPreferences.getCursorMoveStepDp(context))
    }
    DisposableEffect(context) {
        val prefs = SettingsPreferences.getPrefsPublic(context)
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == SettingsPreferences.KEY_CURSOR_MOVE_STEP_DP) {
                stepDp = SettingsPreferences.getCursorMoveStepDp(context)
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return stepDp
}

/** 观察「小地球在逗号右边」开关；设置页切换后键盘即时生效。 */
@Composable
internal fun rememberEarthAfterComma(): Boolean {
    val context = LocalContext.current
    var enabled by remember(context) {
        mutableStateOf(SettingsPreferences.isEarthAfterComma(context))
    }
    DisposableEffect(context) {
        val prefs = SettingsPreferences.getPrefsPublic(context)
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == SettingsPreferences.KEY_EARTH_AFTER_COMMA) {
                enabled = SettingsPreferences.isEarthAfterComma(context)
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return enabled
}
