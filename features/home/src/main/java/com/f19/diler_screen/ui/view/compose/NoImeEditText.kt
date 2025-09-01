package com.f19.diler_screen.ui.view.compose
import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatEditText

//class NoImeEditText @JvmOverloads constructor(
//    context: Context, attrs: AttributeSet? = null
//) : AppCompatEditText(context, attrs) {
//    var onSelectionChangedListener: ((Int, Int) -> Unit)? = null
//    var suppressSelectionCallback = false
//    override fun onSelectionChanged(selStart: Int, selEnd: Int) {
//        super.onSelectionChanged(selStart, selEnd)
//        if (!suppressSelectionCallback) onSelectionChangedListener?.invoke(selStart, selEnd)
//    }
//}

class NoImeEditText @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : AppCompatEditText(context, attrs) {

    var onSelectionChangedListener: ((Int, Int) -> Unit)? = null
    var suppressSelectionCallback = false
    private var lastTextLength = 0
    private var lastInputPosition = 0

    override fun onTextChanged(text: CharSequence?, start: Int, lengthBefore: Int, lengthAfter: Int) {
        super.onTextChanged(text, start, lengthBefore, lengthAfter)
        
        // Theo dõi vị trí nhập text từ bàn phím
        if (lengthAfter > 0) { // Có text được thêm vào
            lastInputPosition = start + lengthAfter
            // Đặt con trỏ ngay sau text vừa nhập
            post {
                if (!suppressSelectionCallback) {
                    suppressSelectionCallback = true
                    setSelection(lastInputPosition)
                    suppressSelectionCallback = false
                }
            }
        }
        lastTextLength = text?.length ?: 0
    }

    override fun onSelectionChanged(selStart: Int, selEnd: Int) {
        super.onSelectionChanged(selStart, selEnd)

        if (suppressSelectionCallback) return

        // Chỉ gọi callback, không thay đổi vị trí con trỏ ở đây nữa
        // vì đã xử lý trong onTextChanged
        onSelectionChangedListener?.invoke(selStart, selEnd)
    }
}
