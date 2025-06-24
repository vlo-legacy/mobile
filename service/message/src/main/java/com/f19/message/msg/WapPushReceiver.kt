package com.f19.message.msg

import android.Manifest
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Telephony
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import com.f19.chat.conversation.viewmodel.ConversationViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class WapPushReceiver @Inject constructor(
    private val viewModel: ConversationViewModel
) : BroadcastReceiver() {

    @SuppressLint("Range")
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.WAP_PUSH_DELIVER_ACTION) {
            // Check for RECEIVE_MMS permission
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_MMS) != PackageManager.PERMISSION_GRANTED) {
                return
            }

            try {
                val uri = intent.data ?: return
                val contentResolver = context.contentResolver
                val cursor = contentResolver.query(
                    uri,
                    arrayOf(
                        Telephony.Mms._ID,
                        Telephony.Mms.THREAD_ID,
                        Telephony.Mms.DATE,
                        Telephony.Mms.SUBJECT
                    ),
                    null,
                    null,
                    null
                )

                cursor?.use {
                    if (it.moveToFirst()) {
                        val messageId = it.getLong(it.getColumnIndex(Telephony.Mms._ID))
                        val threadId = it.getLong(it.getColumnIndex(Telephony.Mms.THREAD_ID))
                        val date = it.getLong(it.getColumnIndex(Telephony.Mms.DATE)) * 1000
                        val subject = it.getString(it.getColumnIndex(Telephony.Mms.SUBJECT)) ?: "MMS Content"

                        val address = getMmsAddress(context, messageId) ?: "Unknown"

                        CoroutineScope(Dispatchers.IO).launch {
                            viewModel.loadConversations()
                        }

                        // Show notification
                        showNotification(context, threadId, address, subject, messageId)
                    }
                }
            } catch (e: SecurityException) {
                e.printStackTrace()
            }
        }
    }

    private fun showNotification(context: Context, threadId: Long, address: String, body: String, messageId: Long) {
        val notificationId = threadId.hashCode()
        val channelId = "message_channel"

        val replyAction = createReplyAction(context, threadId, address)
        val markAsReadAction = createMarkAsReadAction(context, threadId)
        val deleteAction = createDeleteAction(context, threadId, messageId)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_email)
            .setContentTitle(address)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .addAction(replyAction)
            .addAction(markAsReadAction)
            .addAction(deleteAction)
            .setAutoCancel(true)
            .build()

        // Check POST_NOTIFICATIONS permission for Android 13+
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            @Suppress("MissingPermission")
            with(NotificationManagerCompat.from(context)) {
                notify(notificationId, notification)
            }
        }
    }

    private fun createReplyAction(context: Context, threadId: Long, address: String): NotificationCompat.Action {
        val remoteInput = RemoteInput.Builder("REPLY_TEXT")
            .setLabel("Nhập tin nhắn...")
            .build()

        val replyIntent = Intent(context, DirectReplyReceiver::class.java).apply {
            putExtra("THREAD_ID", threadId)
            putExtra("ADDRESS", address)
            action = "com.f19.message.msg.action.reply"
        }

        val replyPendingIntent = android.app.PendingIntent.getBroadcast(
            context, threadId.hashCode(), replyIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_MUTABLE
        )

        return NotificationCompat.Action.Builder(
            android.R.drawable.ic_menu_send, "Trả lời", replyPendingIntent
        ).addRemoteInput(remoteInput).build()
    }

    private fun createMarkAsReadAction(context: Context, threadId: Long): NotificationCompat.Action {
        val markAsReadIntent = Intent(context, MarkAsReadReceiver::class.java).apply {
            putExtra("THREAD_ID", threadId)
            action = "com.f19.service.message.ACTION_MARK_AS_READ"
        }

        val markAsReadPendingIntent = android.app.PendingIntent.getBroadcast(
            context, threadId.hashCode(), markAsReadIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_MUTABLE
        )

        return NotificationCompat.Action.Builder(
            android.R.drawable.ic_menu_view, "Đánh dấu đã đọc", markAsReadPendingIntent
        ).build()
    }

    private fun createDeleteAction(context: Context, threadId: Long, messageId: Long): NotificationCompat.Action {
        val deleteIntent = Intent(context, DeleteSmsReceiver::class.java).apply {
            putExtra("THREAD_ID", threadId)
            putExtra("MESSAGE_ID", messageId)
            putExtra("IS_MMS", true)
            action = "com.f19.message.msg.action.delete"
        }

        val deletePendingIntent = android.app.PendingIntent.getBroadcast(
            context, threadId.hashCode(), deleteIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_MUTABLE
        )

        return NotificationCompat.Action.Builder(
            android.R.drawable.ic_menu_delete, "Xóa", deletePendingIntent
        ).build()
    }

    @SuppressLint("Range")
    private fun getMmsAddress(context: Context, messageId: Long): String? {
        val cursor = context.contentResolver.query(
            Uri.parse("content://mms/$messageId/addr"),
            arrayOf(Telephony.Mms.Addr.ADDRESS),
            "${Telephony.Mms.Addr.TYPE} = 137",
            null,
            null
        )
        cursor?.use {
            if (it.moveToFirst()) {
                return it.getString(it.getColumnIndex(Telephony.Mms.Addr.ADDRESS))
            }
        }
        return null
    }
}