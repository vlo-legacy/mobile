package com.f19.chat.message_delete.util

import android.content.Context
import androidx.work.*
import androidx.work.WorkManager
import com.f19.chat.message_delete.worker.MessageDeleteWorker
import java.util.concurrent.TimeUnit

object MessageDeleteUtil {
    
    /**
     * Lấy thời gian xóa tính bằng milliseconds
     */
    fun getDeleteTimeInMillis(option: String): Long {
        return when (option) {
            "1 phút" -> 1 * 60 * 1000L // 1 phút
            "1 ngày" -> 24 * 60 * 60 * 1000L // 1 ngày
            "7 ngày" -> 7 * 24 * 60 * 60 * 1000L // 7 ngày
            "15 ngày" -> 15 * 24 * 60 * 60 * 1000L // 15 ngày
            else -> -1L // Không bao giờ
        }
    }
    
    /**
     * Lên lịch xóa tin nhắn tự động
     */
    fun scheduleMessageDelete(
        context: Context,
        messageId: String,
        messageType: String, // "OTP" hoặc "SPAM"
        deleteOption: String
    ) {
        val deleteTimeMillis = getDeleteTimeInMillis(deleteOption)
        
        android.util.Log.d("MessageDeleteUtil", "Scheduling delete for message: $messageId")
        android.util.Log.d("MessageDeleteUtil", "Delete option: $deleteOption")
        android.util.Log.d("MessageDeleteUtil", "Delete time in millis: $deleteTimeMillis")
        
        // Nếu là "Không bao giờ" thì không lên lịch
        if (deleteTimeMillis == -1L) {
            android.util.Log.d("MessageDeleteUtil", "Skipping delete - option is 'Không bao giờ'")
            return
        }
        
        // Tạo input data cho WorkManager
        val inputData = Data.Builder()
            .putString("messageId", messageId)
            .putString("messageType", messageType)
            .build()
        
        // Tạo OneTimeWorkRequest
        val deleteWorkRequest = OneTimeWorkRequestBuilder<MessageDeleteWorker>()
            .setInputData(inputData)
            .setInitialDelay(deleteTimeMillis, TimeUnit.MILLISECONDS)
            .addTag("message_delete_$messageId")
            .build()
        
        android.util.Log.d("MessageDeleteUtil", "Created work request with delay: ${deleteTimeMillis}ms")
        
        // Lên lịch work
        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                "delete_message_$messageId",
                ExistingWorkPolicy.REPLACE,
                deleteWorkRequest
            )
        
        android.util.Log.d("MessageDeleteUtil", "✅ Scheduled delete for message: $messageId in ${deleteTimeMillis}ms")
    }
    
    /**
     * Hủy lịch xóa tin nhắn
     */
    fun cancelMessageDelete(context: Context, messageId: String) {
        WorkManager.getInstance(context)
            .cancelUniqueWork("delete_message_$messageId")
    }
    
    /**
     * Cập nhật lịch xóa khi thay đổi option
     */
    fun updateMessageDeleteSchedule(
        context: Context,
        messageId: String,
        messageType: String,
        newDeleteOption: String
    ) {
        // Hủy lịch cũ
        cancelMessageDelete(context, messageId)
        
        // Tạo lịch mới
        scheduleMessageDelete(context, messageId, messageType, newDeleteOption)
    }
} 