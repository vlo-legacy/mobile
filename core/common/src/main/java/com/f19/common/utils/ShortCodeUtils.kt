package com.f19.common.utils

import android.util.Patterns
import java.util.regex.Pattern

/**
 * Utility class để kiểm tra và xử lý short code numbers
 * Logic giống hệt project Messages: chỉ kiểm tra có chữ cái hay không
 */
object ShortCodeUtils {
    
    /**
     * Kiểm tra xem một số có phải là short code không
     * Logic giống hệt project Messages: chỉ kiểm tra có chữ cái
     */
    fun isShortCode(address: String): Boolean {
        if (address.isBlank()) return false
        
        // Kiểm tra nếu là email (không phải short code) - giống project Messages
        if (Pattern.matches(Patterns.EMAIL_ADDRESS.pattern(), address)) {
            return false
        }
        
        // Chỉ kiểm tra có chữ cái hay không - giống hệt project Messages
        return address.any { it.isLetter() }
    }
    
    /**
     * Kiểm tra xem có thể trả lời short code không
     * Tất cả short code đều không cho phép trả lời
     */
    fun canReplyToShortCode(address: String): Boolean {
        if (!isShortCode(address)) return true
        
        // Tất cả short code đều không thể trả lời
        return false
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