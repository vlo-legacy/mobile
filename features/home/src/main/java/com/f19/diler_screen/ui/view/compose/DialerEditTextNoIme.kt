package com.f19.diler_screen.ui.view.compose

import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import kotlinx.coroutines.awaitCancellation


@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DisableSoftKeyboard(
    disable: Boolean = true,
    content: @Composable () -> Unit,
) {
    InterceptPlatformTextInput(
        interceptor = { request, nextHandler ->
            if (!disable) {
                nextHandler.startInputMethod(request)
            } else {
                awaitCancellation()
            }
        },
        content = content,
    )
}


fun insertAtCursor(current: TextFieldValue, insert: String): TextFieldValue {
    val ins = insert.filter { it.isDigit() || it == '*' || it == '#' || it == '+' }
    if (ins.isEmpty()) return current
    val r = current.selection
    val base = current.text
    val start = r.start.coerceAtLeast(0)
    val end = r.end.coerceAtMost(base.length)
    val newText = buildString(base.length + ins.length) {
        append(base, 0, start)
        append(ins)
        append(base, end, base.length)
    }
    val newCaret = start + ins.length
    return TextFieldValue(newText, TextRange(newCaret))
}

fun backspaceAtCursor(current: TextFieldValue): TextFieldValue {
    val r = current.selection
    val base = current.text
    if (!r.collapsed) {
        val newText = base.removeRange(r.start, r.end)
        return TextFieldValue(newText, TextRange(r.start))
    }
    if (r.start <= 0) return current
    val i = r.start
    val newText = base.removeRange(i - 1, i)
    return TextFieldValue(newText, TextRange(i - 1))
}
