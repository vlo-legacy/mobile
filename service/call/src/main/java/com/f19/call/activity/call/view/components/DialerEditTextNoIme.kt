package com.f19.call.activity.call.view.components

import android.text.Editable
import android.text.TextWatcher
import android.text.method.DigitsKeyListener
import android.view.Gravity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun DialerEditTextNoIme(
    state: TextFieldValue,
    onStateChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color.White,
    onViewReady: (NoImeEditText) -> Unit = {}
) {
    val context = LocalContext.current
    var suppressTextCallback by remember { mutableStateOf(false) }

    AndroidView(
        factory = {
            NoImeEditText(context).apply {
                isSingleLine = true
                gravity = Gravity.CENTER_HORIZONTAL or Gravity.CENTER_VERTICAL
                setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 34.09f)
                setTextColor(0xFF24A85D.toInt())
                background = null
                showSoftInputOnFocus = false
                keyListener = DigitsKeyListener.getInstance("0123456789*#+")
                isLongClickable = true
                setTextIsSelectable(true)

                setText(state.text)
                setSelection(
                    state.selection.start.coerceIn(0, state.text.length),
                    state.selection.end.coerceIn(0, state.text.length)
                )

                addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                        if (suppressTextCallback) return
                        val filtered = s?.filter { it.isDigit() || it=='*' || it=='#' || it=='+' }?.toString() ?: ""
                        if (filtered != s.toString()) {
                            // Tạm thời vô hiệu hóa logic con trỏ của NoImeEditText
                            suppressSelectionCallback = true
                            suppressTextCallback = true
                            setText(filtered)
                            suppressTextCallback = false
                            suppressSelectionCallback = false
                        }
                        // Chỉ cập nhật state, không can thiệp vào selection
                        // Để NoImeEditText tự xử lý vị trí con trỏ
                        onStateChange(
                            TextFieldValue(
                                text = filtered,
                                selection = TextRange(
                                    selectionStart.coerceIn(0, filtered.length),
                                    selectionEnd.coerceIn(0, filtered.length)
                                )
                            )
                        )
                    }
                    override fun afterTextChanged(s: Editable?) {}
                })

                onSelectionChangedListener = { selStart, selEnd ->
                    val t = text?.toString() ?: ""
                    onStateChange(
                        TextFieldValue(
                            text = t,
                            selection = TextRange(
                                selStart.coerceIn(0, t.length),
                                selEnd.coerceIn(0, t.length)
                            )
                        )
                    )
                }
            }.also(onViewReady)
        },
        update = { edit ->
            val t = state.text
            if (edit.text.toString() != t) {
                // Vô hiệu hóa cả TextWatcher và logic con trỏ khi cập nhật từ bên ngoài
                suppressTextCallback = true
                edit.suppressSelectionCallback = true
                edit.text?.replace(0, edit.text?.length ?: 0, t)
                suppressTextCallback = false
                edit.suppressSelectionCallback = false
            }
            val s = state.selection.start.coerceIn(0, t.length)
            val e = state.selection.end.coerceIn(0, t.length)
            if (edit.selectionStart != s || edit.selectionEnd != e) {
                edit.suppressSelectionCallback = true
                edit.setSelection(s, e)
                edit.suppressSelectionCallback = false
            }
        },
        modifier = modifier
            .height(56.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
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