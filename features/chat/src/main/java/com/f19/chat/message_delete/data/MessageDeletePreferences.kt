package com.f19.chat.message_delete.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MessageDeletePreferences @Inject constructor(
    private val context: Context
) {
    
    companion object {
        private const val PREF_NAME = "message_delete_settings"
        private const val KEY_OTP_DELETE_OPTION = "otp_delete_option"
        private const val KEY_SPAM_DELETE_OPTION = "spam_delete_option"
        private const val DEFAULT_OPTION = "Không bao giờ"
    }
    
    private fun getPreferences(): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }
    
    /**
     * Lưu lựa chọn xóa tin nhắn OTP
     */
    suspend fun saveOtpDeleteOption(option: String) {
        withContext(Dispatchers.IO) {
            getPreferences().edit()
                .putString(KEY_OTP_DELETE_OPTION, option)
                .apply()
        }
    }
    
    /**
     * Lưu lựa chọn xóa tin nhắn Spam
     */
    suspend fun saveSpamDeleteOption(option: String) {
        withContext(Dispatchers.IO) {
            getPreferences().edit()
                .putString(KEY_SPAM_DELETE_OPTION, option)
                .apply()
        }
    }
    
    /**
     * Lấy lựa chọn xóa tin nhắn OTP
     */
    fun getOtpDeleteOption(): Flow<String> = flow {
        val option = getPreferences().getString(KEY_OTP_DELETE_OPTION, DEFAULT_OPTION) ?: DEFAULT_OPTION
        emit(option)
    }.flowOn(Dispatchers.IO)
    
    /**
     * Lấy lựa chọn xóa tin nhắn Spam
     */
    fun getSpamDeleteOption(): Flow<String> = flow {
        val option = getPreferences().getString(KEY_SPAM_DELETE_OPTION, DEFAULT_OPTION) ?: DEFAULT_OPTION
        emit(option)
    }.flowOn(Dispatchers.IO)
    
    /**
     * Lấy lựa chọn xóa tin nhắn OTP (sync)
     */
    fun getOtpDeleteOptionSync(): String {
        return getPreferences().getString(KEY_OTP_DELETE_OPTION, DEFAULT_OPTION) ?: DEFAULT_OPTION
    }
    
    /**
     * Lấy lựa chọn xóa tin nhắn Spam (sync)
     */
    fun getSpamDeleteOptionSync(): String {
        return getPreferences().getString(KEY_SPAM_DELETE_OPTION, DEFAULT_OPTION) ?: DEFAULT_OPTION
    }
} 