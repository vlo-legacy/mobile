package com.f19.common.utils

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Telephony
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object SmsUtils {

    fun hasReadSmsPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) ==
                PackageManager.PERMISSION_GRANTED
    }


    /**
     * Kiểm tra xem app có phải là SMS mặc định không
     */
    fun isDefaultSmsApp(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(android.app.role.RoleManager::class.java)
            roleManager?.isRoleHeld(android.app.role.RoleManager.ROLE_SMS) ?: false
        } else {
            val defaultSmsPackage = Telephony.Sms.getDefaultSmsPackage(context)
            defaultSmsPackage == context.packageName
        }
    }
    /**
     * Đánh dấu tin nhắn SMS và MMS đã đọc cho một thread
     */
    suspend fun markMessagesAsRead(context: Context, threadId: Long): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                if (!isDefaultSmsApp(context)) {
                    Log.d("SmsUtils", "App không phải SMS mặc định, không thể đánh dấu tin nhắn đã đọc")
                    return@withContext false
                }

                // Đánh dấu tin nhắn SMS là đã đọc
                val smsValues = ContentValues().apply {
                    put(Telephony.Sms.READ, 1)
                }
                val smsRowsUpdated = context.contentResolver.update(
                    Telephony.Sms.CONTENT_URI,
                    smsValues,
                    "${Telephony.Sms.THREAD_ID} = ? AND ${Telephony.Sms.READ} = 0",
                    arrayOf(threadId.toString())
                )
                Log.d("SmsUtils", "Đánh dấu $smsRowsUpdated tin nhắn SMS là đã đọc")

                // Đánh dấu tin nhắn MMS là đã đọc
                val mmsValues = ContentValues().apply {
                    put(Telephony.Mms.READ, 1)
                }
                val mmsRowsUpdated = context.contentResolver.update(
                    Telephony.Mms.CONTENT_URI,
                    mmsValues,
                    "${Telephony.Mms.THREAD_ID} = ? AND ${Telephony.Mms.READ} = 0",
                    arrayOf(threadId.toString())
                )
                Log.d("SmsUtils", "Đánh dấu $mmsRowsUpdated tin nhắn MMS là đã đọc")

                return@withContext true
            } catch (e: Exception) {
                Log.e("SmsUtils", "Error marking messages as read: ${e.message}")
                return@withContext false
            }
        }
    }
    
    /**
     * Đánh dấu tin nhắn SMS và MMS đã đọc cho nhiều thread
     */
    suspend fun markMultipleThreadsAsRead(context: Context, threadIds: List<Long>): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // Kiểm tra xem app có phải là SMS mặc định không
                if (!isDefaultSmsApp(context)) {
                    Log.d("SmsUtils", "App không phải SMS mặc định, không thể đánh dấu tin nhắn đã đọc")
                    return@withContext false
                }

                // Đánh dấu tin nhắn SMS là đã đọc cho tất cả thread
                threadIds.forEach { threadId ->
                    val smsValues = ContentValues().apply {
                        put(Telephony.Sms.READ, 1)
                    }
                    context.contentResolver.update(
                        Telephony.Sms.CONTENT_URI,
                        smsValues,
                        "${Telephony.Sms.THREAD_ID} = ? AND ${Telephony.Sms.READ} = 0",
                        arrayOf(threadId.toString())
                    )
                }

                // Đánh dấu tin nhắn MMS là đã đọc cho tất cả thread
                threadIds.forEach { threadId ->
                    val mmsValues = ContentValues().apply {
                        put(Telephony.Mms.READ, 1)
                    }
                    context.contentResolver.update(
                        Telephony.Mms.CONTENT_URI,
                        mmsValues,
                        "${Telephony.Mms.THREAD_ID} = ? AND ${Telephony.Mms.READ} = 0",
                        arrayOf(threadId.toString())
                    )
                }

                Log.d("SmsUtils", "Đánh dấu tin nhắn đã đọc cho ${threadIds.size} thread thành công")
                return@withContext true
            } catch (e: Exception) {
                Log.e("SmsUtils", "Error marking multiple threads as read: ${e.message}")
                return@withContext false
            }
        }
    }
    
    /**
     * Lưu tin nhắn SMS đã gửi vào database
     */
    suspend fun saveSentSms(
        context: Context, 
        phoneNumber: String, 
        text: String, 
        threadId: Long,
        subscriptionId: Int? = null
    ): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // Kiểm tra xem app có phải là SMS mặc định không
                if (!isDefaultSmsApp(context)) {
                    Log.d("SmsUtils", "App không phải SMS mặc định, không thể lưu tin nhắn đã gửi")
                    return@withContext false
                }

                val values = ContentValues().apply {
                    put(Telephony.Sms.ADDRESS, phoneNumber)
                    put(Telephony.Sms.BODY, text)
                    put(Telephony.Sms.DATE, System.currentTimeMillis())
                    put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_SENT)
                    put(Telephony.Sms.READ, 1)
                    put(Telephony.Sms.THREAD_ID, threadId)
                    subscriptionId?.let { put(Telephony.Sms.SUBSCRIPTION_ID, it) }
                }
                
                val uri = context.contentResolver.insert(Telephony.Sms.CONTENT_URI, values)
                val success = uri != null
                
                if (success) {
                    Log.d("SmsUtils", "Lưu tin nhắn đã gửi thành công: $phoneNumber")
                } else {
                    Log.e("SmsUtils", "Không thể lưu tin nhắn đã gửi")
                }
                
                return@withContext success
            } catch (e: Exception) {
                Log.e("SmsUtils", "Error saving sent SMS: ${e.message}")
                return@withContext false
            }
        }
    }
} 