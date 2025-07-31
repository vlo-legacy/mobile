package com.f19.common.utils

import java.util.regex.Pattern

/**
 * Utility class để kiểm tra và xử lý short code numbers
 */
object ShortCodeUtils {
    
    /**
     * Kiểm tra xem một số có phải là short code không
     * Short code thường có các đặc điểm:
     * - Có chứa chữ cái (như "INFO", "HELP", "STOP")
     * - Có độ dài ngắn (thường 3-6 ký tự)
     * - Không phải email
     */
    fun isShortCode(address: String): Boolean {
        if (address.isBlank()) return false
        
        // Kiểm tra nếu là email (không phải short code)
        if (Pattern.matches(android.util.Patterns.EMAIL_ADDRESS.pattern(), address)) {
            return false
        }
        
        // Kiểm tra nếu có chứa chữ cái
        if (address.any { it.isLetter() }) {
            return true
        }
        
        // Kiểm tra độ dài ngắn (3-6 ký tự) và chỉ chứa số
        val digitsOnly = address.replace(Regex("[^0-9]"), "")
        if (digitsOnly.length in 3..6 && digitsOnly == address) {
            return true
        }
        
        // Kiểm tra các pattern short code phổ biến
        val shortCodePatterns = listOf(
            "INFO", "HELP", "STOP", "START", "YES", "NO", "OK",
            "SMS", "MMS", "WEB", "APP", "GAME", "NEWS", "WEATHER",
            "MUSIC", "VIDEO", "PHOTO", "CHAT", "CALL", "SEND",
            "VTMONEY", "VIETTEL", "MOMO", "ZALOPAY", "VNPAY", "SHOPEE",
            "BANK", "PAY", "MONEY", "CARD", "CREDIT", "DEBIT"
        )
        
        return shortCodePatterns.any { pattern ->
            address.uppercase().contains(pattern)
        }
    }
    
    /**
     * Kiểm tra xem có thể trả lời short code không
     * Một số short code không cho phép trả lời
     */
    fun canReplyToShortCode(address: String): Boolean {
        if (!isShortCode(address)) return true
        
        // Danh sách các short code không cho phép trả lời
        val nonReplyableShortCodes = listOf(
            "INFO", "HELP", "STOP", "START", "YES", "NO", "OK",
            "SMS", "MMS", "WEB", "APP", "GAME", "NEWS", "WEATHER",
            "VTMONEY", "VIETTEL", "MOMO", "ZALOPAY", "VNPAY", "SHOPEE",
            "BANK", "PAY", "MONEY", "CARD", "CREDIT", "DEBIT"
        )
        
        val upperAddress = address.uppercase()
        return !nonReplyableShortCodes.any { code ->
            upperAddress.contains(code)
        }
    }
    
    /**
     * Lấy thông báo phù hợp cho short code
     */
    fun getShortCodeMessage(address: String): String? {
        if (!isShortCode(address)) return null
        
        return if (canReplyToShortCode(address)) {
            null // Không hiển thị thông báo cho short code có thể trả lời
        } else {
            "Không thể trả lời các mã ngắn như này"
        }
    }
} 