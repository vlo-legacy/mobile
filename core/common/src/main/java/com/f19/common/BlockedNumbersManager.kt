package com.f19.common

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object BlockedNumbersManager {
    private const val TAG = "BlockedNumbersManager"
    private const val PREF_NAME = "blocked_numbers_objectbox_prefs"
    private const val KEY_BLOCKED_NUMBERS = "blocked_numbers"
    private const val KEY_BLOCKED_TIMESTAMPS = "blocked_timestamps"
    private const val KEY_BLOCKED_REASONS = "blocked_reasons"
    
    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }
    
    /**
     * Thêm số điện thoại vào danh sách chặn
     */
    suspend fun addBlockedNumber(context: Context, phoneNumber: String, reason: String = ""): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val prefs = getPreferences(context)
                val blockedNumbers = getBlockedNumbers(context).toMutableSet()
                
                // Kiểm tra xem số đã bị chặn chưa
                if (blockedNumbers.contains(phoneNumber)) {
                    android.util.Log.d(TAG, "Số $phoneNumber đã bị chặn trước đó")
                    return@withContext true
                }
                
                // Thêm số mới vào danh sách chặn
                blockedNumbers.add(phoneNumber)
                prefs.edit()
                    .putStringSet(KEY_BLOCKED_NUMBERS, blockedNumbers)
                    .putLong("${KEY_BLOCKED_TIMESTAMPS}_$phoneNumber", System.currentTimeMillis())
                    .putString("${KEY_BLOCKED_REASONS}_$phoneNumber", reason)
                    .apply()
                
                android.util.Log.d(TAG, "Đã chặn số $phoneNumber")
                return@withContext true
                
            } catch (e: Exception) {
                android.util.Log.e(TAG, "Lỗi khi chặn số $phoneNumber: ${e.message}")
                return@withContext false
            }
        }
    }
    
    /**
     * Bỏ chặn số điện thoại
     */
    suspend fun removeBlockedNumber(context: Context, phoneNumber: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val prefs = getPreferences(context)
                val blockedNumbers = getBlockedNumbers(context).toMutableSet()
                
                if (!blockedNumbers.contains(phoneNumber)) {
                    android.util.Log.d(TAG, "Số $phoneNumber không có trong danh sách chặn")
                    return@withContext false
                }
                
                // Xóa số khỏi danh sách chặn
                blockedNumbers.remove(phoneNumber)
                prefs.edit()
                    .putStringSet(KEY_BLOCKED_NUMBERS, blockedNumbers)
                    .remove("${KEY_BLOCKED_TIMESTAMPS}_$phoneNumber")
                    .remove("${KEY_BLOCKED_REASONS}_$phoneNumber")
                    .apply()
                
                android.util.Log.d(TAG, "Đã bỏ chặn số $phoneNumber")
                return@withContext true
                
            } catch (e: Exception) {
                android.util.Log.e(TAG, "Lỗi khi bỏ chặn số $phoneNumber: ${e.message}")
                return@withContext false
            }
        }
    }
    
    /**
     * Kiểm tra số điện thoại có bị chặn không
     */
    suspend fun isNumberBlocked(context: Context, phoneNumber: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val blockedNumbers = getBlockedNumbers(context)
                val isBlocked = blockedNumbers.contains(phoneNumber)
                android.util.Log.d(TAG, "Kiểm tra số $phoneNumber: ${if (isBlocked) "BỊ CHẶN" else "KHÔNG BỊ CHẶN"}")
                return@withContext isBlocked
                
            } catch (e: Exception) {
                android.util.Log.e(TAG, "Lỗi khi kiểm tra số $phoneNumber: ${e.message}")
                return@withContext false
            }
        }
    }
    
    /**
     * Lấy danh sách tất cả số bị chặn
     */
    suspend fun getAllBlockedNumbers(context: Context): List<String> {
        return withContext(Dispatchers.IO) {
            try {
                val blockedNumbers = getBlockedNumbers(context)
                android.util.Log.d(TAG, "Lấy được ${blockedNumbers.size} số bị chặn")
                return@withContext blockedNumbers.toList()
                
            } catch (e: Exception) {
                android.util.Log.e(TAG, "Lỗi khi lấy danh sách số bị chặn: ${e.message}")
                return@withContext emptyList()
            }
        }
    }
    
    /**
     * Xóa tất cả số bị chặn
     */
    suspend fun clearAllBlockedNumbers(context: Context): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val prefs = getPreferences(context)
                prefs.edit().clear().apply()
                
                android.util.Log.d(TAG, "Đã xóa tất cả số bị chặn")
                return@withContext true
                
            } catch (e: Exception) {
                android.util.Log.e(TAG, "Lỗi khi xóa tất cả số bị chặn: ${e.message}")
                return@withContext false
            }
        }
    }
    
    /**
     * Lấy thông tin chi tiết của số bị chặn
     */
    suspend fun getBlockedNumberInfo(context: Context, phoneNumber: String): BlockedNumberInfo? {
        return withContext(Dispatchers.IO) {
            try {
                val prefs = getPreferences(context)
                val blockedNumbers = getBlockedNumbers(context)
                
                if (!blockedNumbers.contains(phoneNumber)) {
                    return@withContext null
                }
                
                val blockedAt = prefs.getLong("${KEY_BLOCKED_TIMESTAMPS}_$phoneNumber", 0L)
                val reason = prefs.getString("${KEY_BLOCKED_REASONS}_$phoneNumber", "") ?: ""
                
                return@withContext BlockedNumberInfo(phoneNumber, blockedAt, reason)
                
            } catch (e: Exception) {
                android.util.Log.e(TAG, "Lỗi khi lấy thông tin số $phoneNumber: ${e.message}")
                return@withContext null
            }
        }
    }
    
    /**
     * Lấy danh sách số bị chặn từ SharedPreferences
     */
    private fun getBlockedNumbers(context: Context): Set<String> {
        return getPreferences(context).getStringSet(KEY_BLOCKED_NUMBERS, emptySet()) ?: emptySet()
    }
    
    /**
     * Data class cho thông tin số bị chặn
     */
    data class BlockedNumberInfo(
        val phoneNumber: String,
        val blockedAt: Long,
        val reason: String
    )
}