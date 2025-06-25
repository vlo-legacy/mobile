package com.f19.common

import android.content.Context
import android.content.SharedPreferences

object BlockedNumbersManager {
    private const val PREF_NAME = "blocked_numbers_prefs"
    private const val KEY_BLOCKED_NUMBERS = "blocked_numbers"

    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    // Kiểm tra xem số có trong danh sách chặn không
    fun isNumberBlocked(context: Context, number: String): Boolean {
        val blockedNumbers = getBlockedNumbers(context)
        // Chuẩn hóa số (loại bỏ khoảng trắng, dấu cộng, v.v.)
        val normalizedNumber = normalizeNumber(number)
        return blockedNumbers.any { normalizeNumber(it) == normalizedNumber }
    }

    // Lấy danh sách số chặn
    fun getBlockedNumbers(context: Context): Set<String> {
        return getPreferences(context).getStringSet(KEY_BLOCKED_NUMBERS, emptySet()) ?: emptySet()
    }

    // Thêm số vào danh sách chặn
    fun addBlockedNumber(context: Context, number: String) {
        val blockedNumbers = getBlockedNumbers(context).toMutableSet()
        blockedNumbers.add(number)
        getPreferences(context).edit().putStringSet(KEY_BLOCKED_NUMBERS, blockedNumbers).apply()
    }

    // Xóa số khỏi danh sách chặn
    fun removeBlockedNumber(context: Context, number: String) {
        val blockedNumbers = getBlockedNumbers(context).toMutableSet()
        blockedNumbers.remove(number)
        getPreferences(context).edit().putStringSet(KEY_BLOCKED_NUMBERS, blockedNumbers).apply()
    }

    // Chuẩn hóa số điện thoại (loại bỏ khoảng trắng, dấu +, v.v.)
    private fun normalizeNumber(number: String): String {
        return number.replace(Regex("[^0-9]"), "")
    }

    // Khởi tạo danh sách số chặn mặc định
    fun initializeDefaultBlockedNumbers(context: Context) {
        val defaultBlockedNumbers = setOf(
            "+84965439690", // Số chặn mẫu 1
            "9876543210",  // Số chặn mẫu 2
            "+5555555555"  // Số chặn mẫu 3
        )
        val currentBlockedNumbers = getBlockedNumbers(context)
        if (currentBlockedNumbers.isEmpty()) {
            getPreferences(context).edit().putStringSet(KEY_BLOCKED_NUMBERS, defaultBlockedNumbers).apply()
            android.util.Log.d("BlockedNumbersManager", "Initialized default blocked numbers: $defaultBlockedNumbers")
        }
    }
}