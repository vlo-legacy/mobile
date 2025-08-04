package com.f19.chat.message_delete.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.f19.chat.message_delete.util.MessageDeleteUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MessageDeleteWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "MessageDeleteWorker"
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val messageId = inputData.getString("messageId")
            val messageType = inputData.getString("messageType")
            
            Log.d(TAG, "Starting auto delete for message: $messageId, type: $messageType")
            
            if (messageId == null || messageType == null) {
                Log.e(TAG, "Missing required data: messageId or messageType")
                return@withContext Result.failure()
            }
            
            // Thực hiện xóa tin nhắn
            val success = deleteMessage(messageId, messageType)
            
            if (success) {
                Log.d(TAG, "Successfully deleted message: $messageId")
                Result.success()
            } else {
                Log.e(TAG, "Failed to delete message: $messageId")
                Result.retry()
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting message", e)
            Result.failure()
        }
    }
    
    /**
     * Thực hiện xóa tin nhắn từ SMS ContentProvider
     */
    private suspend fun deleteMessage(messageId: String, messageType: String): Boolean {
        return try {
            Log.d(TAG, "🔄 Starting actual deletion for message: $messageId ($messageType)")
            
            // Xóa tin nhắn từ SMS ContentProvider
            val deletedRows = applicationContext.contentResolver.delete(
                android.provider.Telephony.Sms.CONTENT_URI,
                "${android.provider.Telephony.Sms._ID} = ?",
                arrayOf(messageId)
            )
            
            if (deletedRows > 0) {
                Log.d(TAG, "✅ AUTO DELETE: Message $messageId ($messageType) has been deleted from SMS database!")
                
                // Gửi broadcast để refresh UI
                val intent = android.content.Intent("MESSAGE_DELETED")
                intent.putExtra("messageId", messageId)
                intent.putExtra("messageType", messageType)
                applicationContext.sendBroadcast(intent)
                
                true
            } else {
                Log.w(TAG, "⚠️ No message found with ID: $messageId")
                false
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error deleting message: $messageId", e)
            false
        }
    }
} 