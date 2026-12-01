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
