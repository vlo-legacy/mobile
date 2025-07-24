package com.f19.common

import android.content.Context
import android.content.SharedPreferences
import android.util.Log

/**
 * Quản lý danh sách số spam trong bộ nhớ
 * Sử dụng SharedPreferences để lưu trữ persistent
 */
object SpamMemoryManager {
    private const val PREFS_NAME = "spam_memory_prefs"
    private const val SPAM_NUMBERS_KEY = "spam_numbers"
    private const val TAG = "SpamMemoryManager"
    
    private var spamNumbers: MutableSet<String> = mutableSetOf()
    private var isInitialized = false
    
    /**
     * Khởi tạo và load danh sách spam từ SharedPreferences
     */
    fun initialize(context: Context) {
        if (isInitialized) return
        
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedSpamNumbers = prefs.getStringSet(SPAM_NUMBERS_KEY, emptySet()) ?: emptySet()
        spamNumbers.clear()
        spamNumbers.addAll(savedSpamNumbers)
        isInitialized = true
        
        Log.d(TAG, "Initialized with ${spamNumbers.size} spam numbers: $spamNumbers")
    }
    
    /**
     * Thêm số điện thoại vào danh sách spam
     */
    fun addSpamNumber(context: Context, phoneNumber: String) {
        if (!isInitialized) {
            initialize(context)
        }
        
        val normalizedNumber = phoneNumber.replace(Regex("[^0-9]"), "")
        if (normalizedNumber.isNotEmpty() && spamNumbers.add(normalizedNumber)) {
            saveToPreferences(context)
            Log.d(TAG, "Added spam number: $normalizedNumber, total: ${spamNumbers.size}")
        }
    }
    
    /**
     * Kiểm tra số điện thoại có trong danh sách spam không
     */
    fun isSpamNumber(context: Context, phoneNumber: String): Boolean {
        if (!isInitialized) {
            initialize(context)
        }
        
        val normalizedNumber = phoneNumber.replace(Regex("[^0-9]"), "")
        val isSpam = spamNumbers.contains(normalizedNumber)
        Log.d(TAG, "Checking $normalizedNumber is spam: $isSpam")
        return isSpam
    }
    
    /**
     * Xóa số điện thoại khỏi danh sách spam
     */
    fun removeSpamNumber(context: Context, phoneNumber: String) {
        if (!isInitialized) {
            initialize(context)
        }
        
        val normalizedNumber = phoneNumber.replace(Regex("[^0-9]"), "")
        if (spamNumbers.remove(normalizedNumber)) {
            saveToPreferences(context)
            Log.d(TAG, "Removed spam number: $normalizedNumber, total: ${spamNumbers.size}")
        }
    }
    
    /**
     * Lấy tất cả số spam
     */
    fun getAllSpamNumbers(context: Context): Set<String> {
        if (!isInitialized) {
            initialize(context)
        }
        return spamNumbers.toSet()
    }
    
    /**
     * Xóa tất cả số spam
     */
    fun clearAllSpamNumbers(context: Context) {
        if (!isInitialized) {
            initialize(context)
        }
        
        spamNumbers.clear()
        saveToPreferences(context)
        Log.d(TAG, "Cleared all spam numbers")
    }
    
    /**
     * Lưu danh sách spam vào SharedPreferences
     */
    private fun saveToPreferences(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putStringSet(SPAM_NUMBERS_KEY, spamNumbers.toSet()).apply()
        Log.d(TAG, "Saved ${spamNumbers.size} spam numbers to preferences")
    }
    
    /**
     * Reset trạng thái (chủ yếu cho testing)
     */
    fun reset() {
        spamNumbers.clear()
        isInitialized = false
        Log.d(TAG, "Reset SpamMemoryManager")
    }
} 