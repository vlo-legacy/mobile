package com.f19.common.utils

import androidx.compose.ui.graphics.Color

/**
 * Utility class chứa các function để lấy màu cho avatar dựa trên chữ cái đầu tiên
 * Sử dụng bảng màu đa dạng với nhiều màu sắc khác nhau
 */
object AvatarColorUtils {

    /**
     * Lấy màu nền cho avatar dựa trên chữ cái đầu tiên của tên
     * Sử dụng bảng màu đa dạng với nhiều màu sắc khác nhau
     */
    fun getAvatarColorForLetter(letter: Char): Color {
        val upperLetter = letter.uppercaseChar()
        return when (upperLetter) {
            'A' -> Color(0xFFE8F5E8) // Xanh lá nhạt
            'B' -> Color(0xFFE3F2FD) // Xanh dương nhạt
            'C' -> Color(0xFFF3E5F5) // Tím nhạt
            'D' -> Color(0xFFFFF3E0) // Cam nhạt
            'E' -> Color(0xFFE8F5E8) // Xanh lá nhạt
            'F' -> Color(0xFFFCE4EC) // Hồng nhạt
            'G' -> Color(0xFFE0F2F1) // Xanh ngọc nhạt
            'H' -> Color(0xFFF1F8E9) // Xanh lá rất nhạt
            'I' -> Color(0xFFE8EAF6) // Tím xanh nhạt
            'J' -> Color(0xFFFFF8E1) // Vàng nhạt
            'K' -> Color(0xFFE0F7FA) // Xanh cyan nhạt
            'L' -> Color(0xFFF9FBE7) // Vàng xanh nhạt
            'M' -> Color(0xFFEFEBE9) // Nâu nhạt
            'N' -> Color(0xFFE8F5E8) // Xanh lá nhạt
            'O' -> Color(0xFFFFEBEE) // Đỏ nhạt
            'P' -> Color(0xFFF3E5F5) // Tím nhạt
            'Q' -> Color(0xFFE0F2F1) // Xanh ngọc nhạt
            'R' -> Color(0xFFFFF3E0) // Cam nhạt
            'S' -> Color(0xFFE3F2FD) // Xanh dương nhạt
            'T' -> Color(0xFFFCE4EC) // Hồng nhạt
            'U' -> Color(0xFFE8EAF6) // Tím xanh nhạt
            'V' -> Color(0xFFFFF8E1) // Vàng nhạt
            'W' -> Color(0xFFE0F7FA) // Xanh cyan nhạt
            'X' -> Color(0xFFF9FBE7) // Vàng xanh nhạt
            'Y' -> Color(0xFFEFEBE9) // Nâu nhạt
            'Z' -> Color(0xFFFFEBEE) // Đỏ nhạt
            else -> Color(0xFFF0F8F0) // Màu mặc định
        }
    }

    /**
     * Lấy màu chữ cho avatar dựa trên chữ cái đầu tiên của tên
     * Màu chữ sẽ tương phản với màu nền
     */
    fun getAvatarTextColorForLetter(letter: Char): Color {
        val upperLetter = letter.uppercaseChar()
        return when (upperLetter) {
            'A' -> Color(0xFF2E7D32) // Xanh lá đậm
            'B' -> Color(0xFF1976D2) // Xanh dương đậm
            'C' -> Color(0xFF7B1FA2) // Tím đậm
            'D' -> Color(0xFFF57C00) // Cam đậm
            'E' -> Color(0xFF2E7D32) // Xanh lá đậm
            'F' -> Color(0xFFC2185B) // Hồng đậm
            'G' -> Color(0xFF00695C) // Xanh ngọc đậm
            'H' -> Color(0xFF558B2F) // Xanh lá đậm
            'I' -> Color(0xFF3F51B5) // Tím xanh đậm
            'J' -> Color(0xFFF9A825) // Vàng đậm
            'K' -> Color(0xFF00ACC1) // Xanh cyan đậm
            'L' -> Color(0xFF827717) // Vàng xanh đậm
            'M' -> Color(0xFF5D4037) // Nâu đậm
            'N' -> Color(0xFF2E7D32) // Xanh lá đậm
            'O' -> Color(0xFFD32F2F) // Đỏ đậm
            'P' -> Color(0xFF7B1FA2) // Tím đậm
            'Q' -> Color(0xFF00695C) // Xanh ngọc đậm
            'R' -> Color(0xFFF57C00) // Cam đậm
            'S' -> Color(0xFF1976D2) // Xanh dương đậm
            'T' -> Color(0xFFC2185B) // Hồng đậm
            'U' -> Color(0xFF3F51B5) // Tím xanh đậm
            'V' -> Color(0xFFF9A825) // Vàng đậm
            'W' -> Color(0xFF00ACC1) // Xanh cyan đậm
            'X' -> Color(0xFF827717) // Vàng xanh đậm
            'Y' -> Color(0xFF5D4037) // Nâu đậm
            'Z' -> Color(0xFFD32F2F) // Đỏ đậm
            else -> Color(0xFF388E3C) // Màu mặc định
        }
    }
}
