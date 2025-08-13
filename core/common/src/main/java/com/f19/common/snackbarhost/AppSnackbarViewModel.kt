package com.f19.common.snackbarhost

import androidx.lifecycle.ViewModel
import javax.inject.Inject

class AppSnackbarViewModel @Inject constructor() : ViewModel() {
    // Đơn giản hóa - chỉ để tương thích với code cũ
    // Không còn sử dụng cho network connectivity nữa
    
    fun showError(message: String, retryAction: (() -> Unit)? = null) {
        // Không làm gì - chỉ để tương thích
    }
    
    fun showSuccess(message: String) {
        // Không làm gì - chỉ để tương thích
    }
}
