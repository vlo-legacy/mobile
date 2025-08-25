package com.f19.call.helpers

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat

// Data class để lưu thông tin SIM
data class SimCardInfo(
    val slotIndex: Int,
    val displayName: String,
    val carrierName: String,
    val phoneNumber: String = "",
    val isActive: Boolean = true
)

object SimInfoHelper {
    
    /**
     * Kiểm tra quyền đọc thông tin điện thoại
     */
    fun hasPhoneStatePermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * Lấy thông tin SIM từ thiết bị
     */
    @SuppressLint("MissingPermission")
    fun getSimCardInfo(context: Context): List<SimCardInfo> {
        val simCards = mutableListOf<SimCardInfo>()
        
        if (!hasPhoneStatePermission(context)) {
            // Fallback: tạo 2 SIM mặc định nếu không có quyền
            simCards.add(SimCardInfo(0, "SIM 1", "Unknown", "", false))
            simCards.add(SimCardInfo(1, "SIM 2", "Unknown", "", false))
            return simCards
        }
        
        try {
            val subscriptionManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.getSystemService(SubscriptionManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SubscriptionManager.from(context)
            }
            
            val activeSubscriptions = subscriptionManager.activeSubscriptionInfoList
            
            if (activeSubscriptions.isNullOrEmpty()) {
                // Không có SIM nào hoạt động
                simCards.add(SimCardInfo(0, "SIM 1", "No SIM", "", false))
                simCards.add(SimCardInfo(1, "SIM 2", "No SIM", "", false))
                return simCards
            }
            
            activeSubscriptions.forEach { subscriptionInfo ->
                val slotIndex = subscriptionInfo.simSlotIndex
                val displayName = subscriptionInfo.displayName?.toString() ?: "SIM ${slotIndex + 1}"
                val carrierName = subscriptionInfo.carrierName?.toString() ?: "Unknown"
                val phoneNumber = subscriptionInfo.number ?: ""
                
                simCards.add(
                    SimCardInfo(
                        slotIndex = slotIndex,
                        displayName = displayName,
                        carrierName = carrierName,
                        phoneNumber = phoneNumber,
                        isActive = true
                    )
                )
            }
            
            // Sắp xếp theo slot index
            simCards.sortBy { it.slotIndex }
            
            // Thêm các slot trống nếu cần
            val maxSlot = simCards.maxOfOrNull { it.slotIndex } ?: 0
            for (i in 0..maxSlot) {
                if (simCards.none { it.slotIndex == i }) {
                    simCards.add(SimCardInfo(i, "SIM ${i + 1}", "No SIM", "", false))
                }
            }
            
            // Sắp xếp lại sau khi thêm slot trống
            simCards.sortBy { it.slotIndex }
            
        } catch (e: Exception) {
            // Fallback: tạo 2 SIM mặc định nếu có lỗi
            simCards.add(SimCardInfo(0, "SIM 1", "Unknown", "", false))
            simCards.add(SimCardInfo(1, "SIM 2", "Unknown", "", false))
        }
        
        return simCards
    }
    
    /**
     * Lấy tên hiển thị cho SIM (ưu tiên carrier name, fallback về display name)
     */
    fun getDisplayName(simCard: SimCardInfo): String {
        return if (simCard.carrierName.isNotEmpty() && simCard.carrierName != "Unknown") {
            simCard.carrierName
        } else {
            simCard.displayName
        }
    }
    
    /**
     * Kiểm tra xem thiết bị có hỗ trợ dual SIM không
     */
    fun isDualSimSupported(context: Context): Boolean {
        return try {
            val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                telephonyManager.phoneCount > 1
            } else {
                // Fallback cho Android cũ hơn
                getSimCardInfo(context).size > 1
            }
        } catch (e: Exception) {
            false
        }
    }
}
