package com.kingzcheung.xime.service

import android.os.Looper
import android.view.KeyEvent
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputConnection
import android.widget.EditText

/**
 * 删除键按住左滑的选区预览与提交。
 *
 * 空闲态：拖动期间只通过 [InputConnection.setSelection] 选中待删文字，松手才真正删除；
 * 组合态由 UI 层处理（整段清空），不在这里操作宿主选区。
 */
internal class DeleteDragPreviewController(private val service: XimeInputMethodService) {
    private class Session(
        val editText: EditText?,
        val ic: InputConnection?,
        val anchor: Int,
        val originalSelStart: Int,
        val originalSelEnd: Int,
        val maxBefore: Int,
        val canPreview: Boolean,
    ) {
        var appliedCount: Int = -1
    }

    private var session: Session? = null

    fun begin() = onMain { beginLocked() }

    fun preview(count: Int) = onMain { previewLocked(count) }

    fun commit(count: Int) = onMain { commitLocked(count) }

    fun cancel() = onMain { cancelLocked() }

    fun onInputFinished() = cancel()

    private fun onMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) block()
        else service.mainHandler.post(block)
    }

    private fun beginLocked() {
        cancelLocked()

        val editText = focusedInternalEditText()
        if (editText != null) {
            val start = editText.selectionStart
            val end = editText.selectionEnd
            if (start < 0 || end < 0) return
            val anchor = minOf(start, end)
            session = Session(
                editText = editText,
                ic = null,
                anchor = anchor,
                originalSelStart = start,
                originalSelEnd = end,
                maxBefore = anchor.coerceAtMost(MAX_PREVIEW_CHARS),
                canPreview = true,
            )
            return
        }

        val ic = service.currentInputConnection ?: return
        if (service.isSecretEditor()) {
            session = Session(
                editText = null,
                ic = ic,
                anchor = 0,
                originalSelStart = 0,
                originalSelEnd = 0,
                maxBefore = MAX_PREVIEW_CHARS,
                canPreview = false,
            )
            return
        }

        val extracted = runCatching { ic.getExtractedText(ExtractedTextRequest(), 0) }.getOrNull()
        if (extracted == null || extracted.selectionStart < 0) {
            session = Session(
                editText = null,
                ic = ic,
                anchor = 0,
                originalSelStart = 0,
                originalSelEnd = 0,
                maxBefore = MAX_PREVIEW_CHARS,
                canPreview = false,
            )
            return
        }

        val anchor = extracted.selectionStart
        session = Session(
            editText = null,
            ic = ic,
            anchor = anchor,
            originalSelStart = extracted.selectionStart,
            originalSelEnd = extracted.selectionEnd,
            maxBefore = anchor.coerceAtMost(MAX_PREVIEW_CHARS),
            canPreview = true,
        )
    }

    private fun previewLocked(count: Int) {
        if (session == null) beginLocked()
        val s = session ?: return
        if (s.ic != null && service.currentInputConnection !== s.ic) {
            cancelLocked()
            return
        }
        val clamped = count.coerceIn(0, if (s.canPreview) s.maxBefore else MAX_PREVIEW_CHARS)
        if (s.appliedCount == clamped) return
        s.appliedCount = clamped
        if (!s.canPreview) return

        val start = (s.anchor - clamped).coerceAtLeast(0)
        if (s.editText != null) {
            runCatching { s.editText.setSelection(start, s.anchor) }
        } else {
            runCatching { s.ic?.setSelection(start, s.anchor) }
        }
    }

    private fun commitLocked(count: Int) {
        val s = session ?: return
        if (s.ic != null && service.currentInputConnection !== s.ic) {
            cancelLocked()
            return
        }
        val clamped = count.coerceIn(0, if (s.canPreview) s.maxBefore else MAX_PREVIEW_CHARS)
        if (clamped <= 0) {
            cancelLocked()
            return
        }

        if (s.canPreview) {
            if (s.editText != null) {
                runCatching { s.editText.setSelection(s.anchor, s.anchor) }
            } else {
                runCatching { s.ic?.setSelection(s.anchor, s.anchor) }
            }
        }

        if (s.editText != null) {
            val text = s.editText.text
            if (text == null) {
                session = null
                return
            }
            val end = s.anchor.coerceIn(0, text.length)
            val start = (end - clamped).coerceAtLeast(0)
            text.delete(start, end)
            runCatching { s.editText.setSelection(start) }
        } else {
            val ic = s.ic
            if (ic == null) {
                session = null
                return
            }
            service.noteSelfWriteCaretDelta(-clamped)
            var deleted = runCatching { ic.deleteSurroundingText(clamped, 0) }.getOrDefault(false)
            if (!deleted) {
                repeat(clamped) {
                    runCatching {
                        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL))
                        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL))
                    }
                }
            }
        }
        session = null
    }

    private fun cancelLocked() {
        val s = session ?: return
        session = null
        if (!s.canPreview) return
        if (s.editText != null) {
            runCatching { s.editText.setSelection(s.originalSelStart, s.originalSelEnd) }
        } else {
            runCatching { s.ic?.setSelection(s.originalSelStart, s.originalSelEnd) }
        }
    }

    private fun focusedInternalEditText(): EditText? {
        val ui = service.uiState.value
        return when {
            ui.quickSendFormFocused && ui.quickSendCodeFocused -> QuickSendFormCodeEditTextHolder.editText
            ui.quickSendFormFocused -> QuickSendFormEditTextHolder.editText
            ui.toolPanelInputFocused -> ToolPanelEditTextHolder.editText
            else -> null
        }
    }

    private companion object {
        const val MAX_PREVIEW_CHARS = 200
    }
}
