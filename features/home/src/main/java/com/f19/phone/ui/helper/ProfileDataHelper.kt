package com.f19.phone.ui.helper

import com.f19.call.model.RecentCall

object ProfileDataHelper {
    
    /**
     * Kiểm tra xem RecentCall có thông tin profile đầy đủ không
     */
    fun hasProfileData(recentCall: RecentCall): Boolean {
        return recentCall.userId != null ||
                recentCall.verified != null ||
                recentCall.profileType != null ||
                recentCall.classification != null ||
                recentCall.description != null ||
                recentCall.address != null ||
                recentCall.birthDate != null ||
                recentCall.website != null ||
                recentCall.email != null ||
                recentCall.companyName != null ||
                recentCall.position != null ||
                recentCall.companyAddress != null ||
                recentCall.companyWebsite != null
    }
    
    /**
     * Lấy thông tin tóm tắt profile để hiển thị
     */
    fun getProfileSummary(recentCall: RecentCall): String? {
        return when {
            !recentCall.companyName.isNullOrEmpty() && !recentCall.position.isNullOrEmpty() -> 
                "${recentCall.position} tại ${recentCall.companyName}"
            !recentCall.companyName.isNullOrEmpty() -> recentCall.companyName
            !recentCall.position.isNullOrEmpty() -> recentCall.position
            !recentCall.description.isNullOrEmpty() -> recentCall.description
            !recentCall.address.isNullOrEmpty() -> recentCall.address
            else -> null
        }
    }
    
    /**
     * Kiểm tra loại profile để hiển thị màu sắc phù hợp
     */
    fun getProfileColorType(recentCall: RecentCall): ProfileColorType {
        return when {
            recentCall.verified == true -> ProfileColorType.VERIFIED
            recentCall.classification?.lowercase() == "spam" -> ProfileColorType.SPAM
            recentCall.classification?.lowercase() == "scam" -> ProfileColorType.SCAM
            recentCall.classification?.lowercase() == "warning" -> ProfileColorType.WARNING
            else -> ProfileColorType.NORMAL
        }
    }
    
    enum class ProfileColorType {
        VERIFIED,   // Xanh lá - đã xác minh
        SPAM,       // Đỏ - spam
        SCAM,       // Đỏ đậm - lừa đảo
        WARNING,    // Cam - cảnh báo
        NORMAL      // Đen - bình thường
    }
}
