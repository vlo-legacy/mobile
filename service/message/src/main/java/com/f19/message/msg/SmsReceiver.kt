package com.f19.message.msg

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.os.Build
import android.provider.Telephony
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import com.f19.common.Events
import com.f19.call.extensions.blockContactDB
import com.f19.call.extensions.contactVloBlockDB
import com.f19.call.helpers.SpamHelper
import com.f19.local.security.KeyStoreCrypto
import com.f19.common.utils.HashUtils
import kotlinx.coroutines.runBlocking
import org.greenrobot.eventbus.EventBus

class SmsReceiver : BroadcastReceiver() {

    companion object {
        private const val CHANNEL_ID = "message_channel"
        private const val CHANNEL_NAME = "Tin nhắn"
        private const val READ_ACTION = "com.f19.service.message.ACTION_MARK_AS_READ"
        private const val REPLY_ACTION = "com.f19.message.msg.action.reply"
        private const val DELETE_ACTION = "com.f19.message.msg.action.delete"
    }

    override fun onReceive(context: Context, intent: Intent) {
        android.util.Log.d("SmsReceiver", "Received intent: ${intent.action}")
        if (intent.action == Telephony.Sms.Intents.SMS_DELIVER_ACTION) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED) {
                android.util.Log.d("SmsReceiver", "Missing READ_SMS or RECEIVE_SMS permission")
                return
            }

            try {
                val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
                var address = ""
                var body = ""
                var date = 0L
                var threadId = 0L
                val read = 0
                val subscriptionId = intent.getIntExtra("subscription", -1)

                messages.forEach { sms ->
                    address = sms.originatingAddress ?: return@forEach
                    body += sms.messageBody
                    date = sms.timestampMillis
                    threadId = Telephony.Threads.getOrCreateThreadId(context, address)
                    android.util.Log.d("SmsReceiver", "Processing SMS: address=$address, body=$body")
                }

                if (address.isEmpty() || body.isEmpty()) {
                    android.util.Log.d("SmsReceiver", "No valid messages to process after filtering blocked numbers")
                    return
                }

                // Tạo notification channel
                createNotificationChannel(context)

                // Lưu tin nhắn vào cơ sở dữ liệu hệ thống (kể cả số bị chặn)
                val values = android.content.ContentValues().apply {
                    put(Telephony.Sms.ADDRESS, address)
                    put(Telephony.Sms.BODY, body)
                    put(Telephony.Sms.DATE, date)
                    put(Telephony.Sms.READ, read)
                    put(Telephony.Sms.THREAD_ID, threadId)
                    put(Telephony.Sms.SUBSCRIPTION_ID, subscriptionId)
                }
                val uri = context.contentResolver.insert(Telephony.Sms.Inbox.CONTENT_URI, values)
                val messageId = uri?.lastPathSegment?.toLong() ?: 0L
                android.util.Log.d("SmsReceiver", "Inserted SMS with messageId=$messageId")

                // Gửi sự kiện EventBus để cập nhật hội thoại
                EventBus.getDefault().post(Events.RefreshConversations())
                android.util.Log.d("SmsReceiver", "Posted RefreshConversations event")

                // Chỉ hiển thị thông báo nếu số không bị chặn
                if (!isNumberBlockedForSms(context, address)) {
                    showNotification(context, threadId, address, body, messageId, read == 1)
                } else {
                    android.util.Log.d("SmsReceiver", "Blocked number $address, no notification shown")
                }
            } catch (e: SecurityException) {
                android.util.Log.e("SmsReceiver", "SecurityException: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .build()
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Channel for message notifications"
                setSound(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI, audioAttributes)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 200, 100, 200)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
            android.util.Log.d("SmsReceiver", "Notification channel created/updated: $CHANNEL_ID")
        }
    }

    private fun showNotification(context: Context, threadId: Long, address: String, body: String, messageId: Long, isRead: Boolean) {
        val notificationId = threadId.hashCode()
        android.util.Log.d("SmsReceiver", "App log: Creating notification for address: $address, body: $body")

        // Tạo Intent để mở MessageActivity
        val messageIntent = Intent(context, com.f19.chat.message.activity.MessageActivity::class.java).apply {
            putExtra("THREAD_ID", threadId.toString())
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            threadId.hashCode(),
            messageIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val inboxStyle = NotificationCompat.InboxStyle()
            .setBigContentTitle("Tin nhắn từ $address")
            .setSummaryText("1 tin nhắn mới")
            .addLine(if (isRead) "[Đã đọc] $body" else body)

        val replyIntent = Intent(context, DirectReplyReceiver::class.java).apply {
            putExtra("THREAD_ID", threadId)
            putExtra("ADDRESS", address)
            action = REPLY_ACTION
        }
        val replyPendingIntent = PendingIntent.getBroadcast(
            context,
            threadId.hashCode(),
            replyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
        val replyAction = NotificationCompat.Action.Builder(
            android.R.drawable.ic_menu_send,
            "Trả lời",
            replyPendingIntent
        ).addRemoteInput(
            RemoteInput.Builder("REPLY_TEXT")
                .setLabel("Nhập tin nhắn...")
                .build()
        ).build()

        val markAsReadIntent = Intent(context, MarkAsReadReceiver::class.java).apply {
            putExtra("THREAD_ID", threadId)
            action = READ_ACTION
        }
        val markAsReadPendingIntent = PendingIntent.getBroadcast(
            context,
            threadId.hashCode(),
            markAsReadIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val markAsReadAction = NotificationCompat.Action.Builder(
            android.R.drawable.ic_menu_view,
            "Đánh dấu đã đọc",
            markAsReadPendingIntent
        ).build()

        val deleteIntent = Intent(context, DeleteSmsReceiver::class.java).apply {
            putExtra("THREAD_ID", threadId)
            putExtra("MESSAGE_ID", messageId)
            putExtra("IS_MMS", false)
            action = DELETE_ACTION
        }
        val deletePendingIntent = PendingIntent.getBroadcast(
            context,
            threadId.hashCode(),
            deleteIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
        val deleteAction = NotificationCompat.Action.Builder(
            android.R.drawable.ic_menu_delete,
            "Xóa",
            deletePendingIntent
        ).build()

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.sym_action_chat)
            .setContentTitle("Tin nhắn từ $address")
            .setContentText(body)
            .setContentIntent(contentPendingIntent) // Thêm contentIntent
            .setStyle(inboxStyle)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSound(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI)
            .setVibrate(longArrayOf(0, 200, 100, 200))
            .setAutoCancel(true)
            .setGroup(address)
            .setGroupSummary(true)
            .addAction(replyAction)
            .addAction(markAsReadAction)
            .addAction(deleteAction)
            .build()

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            @Suppress("MissingPermission")
            with(NotificationManagerCompat.from(context)) {
                notify(notificationId, notification)
                android.util.Log.d("SmsReceiver", "Notification posted: threadId=$threadId, notificationId=$notificationId")
            }
        } else {
            android.util.Log.d("SmsReceiver", "Missing POST_NOTIFICATIONS permission")
        }
    }

    /**
     * Kiểm tra số điện thoại có bị chặn không sử dụng cùng logic như call screening
     * Priority: ContactVloBlockDB > BlockContactDB > SharedPreferences
     */
    private fun isNumberBlockedForSms(context: Context, phoneNumber: String): Boolean {
        return try {
            // Chuẩn hóa số điện thoại
            val normalizedNumber = phoneNumber.replace(Regex("[^0-9]"), "")
            
            // Hash số điện thoại như trong SpamHelper
            val hashedPhone = hashPhoneNumber(context, normalizedNumber)
            
            // Priority 1: Check trong ContactVloBlockDB với số đã hash (primary check)
            val isBlockedInVlo = runBlocking {
                context.contactVloBlockDB.isPhoneBlocked(hashedPhone)
            }
            if (isBlockedInVlo) {
                android.util.Log.d("SmsReceiver", "Number $phoneNumber blocked in ContactVloBlockDB")
                return true
            }
            
            // Priority 2: Check trong BlockContactDB với số đã hash
            val isBlockedInLegacy = context.blockContactDB.isPhoneBlocked(hashedPhone)
            if (isBlockedInLegacy) {
                android.util.Log.d("SmsReceiver", "Number $phoneNumber blocked in BlockContactDB")
                return true
            }
            
            // Priority 3: Fallback - check với số gốc nếu hash thất bại
            try {
                val isBlockedInVloOriginal = runBlocking {
                    context.contactVloBlockDB.isPhoneBlocked(normalizedNumber)
                }
                if (isBlockedInVloOriginal) {
                    android.util.Log.d("SmsReceiver", "Number $phoneNumber blocked in ContactVloBlockDB (original)")
                    return true
                }
                
                val isBlockedInLegacyOriginal = context.blockContactDB.isPhoneBlocked(normalizedNumber)
                if (isBlockedInLegacyOriginal) {
                    android.util.Log.d("SmsReceiver", "Number $phoneNumber blocked in BlockContactDB (original)")
                    return true
                }
            } catch (e2: Exception) {
                android.util.Log.e("SmsReceiver", "Error checking with original number", e2)
            }
            
            // Priority 4: Fallback - check SharedPreferences (nếu vẫn còn dùng)
            val blockedNumbers = context.getSharedPreferences("blocked_numbers_prefs", Context.MODE_PRIVATE)
                .getStringSet("blocked_numbers", emptySet()) ?: emptySet()
            
            val isBlockedInPrefs = blockedNumbers.any { 
                it.replace(Regex("[^0-9]"), "") == normalizedNumber 
            }
            
            if (isBlockedInPrefs) {
                android.util.Log.d("SmsReceiver", "Number $phoneNumber blocked in SharedPreferences")
                return true
            }
            
            // Không bị chặn
            false
            
        } catch (e: Exception) {
            android.util.Log.e("SmsReceiver", "Error checking blocked status for $phoneNumber", e)
            // Fallback: return false để cho phép notification nếu có lỗi
            false
        }
    }
    
    /**
     * Hash số điện thoại sử dụng hash key từ server (giống như trong SpamHelper)
     */
    private fun hashPhoneNumber(context: Context, phoneNumber: String): String {
        return try {
            val hashKey = KeyStoreCrypto.unwrapHashKey(context)
            HashUtils.generateXXHash64(phoneNumber, hashKey) ?: phoneNumber
        } catch (e: Exception) {
            android.util.Log.e("SmsReceiver", "Error hashing phone number", e)
            phoneNumber
        }
    }
}