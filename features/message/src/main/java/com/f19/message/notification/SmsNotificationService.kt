package com.f19.message.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.compose.ui.res.stringResource
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.Person
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.IconCompat
import com.f19.common.utils.ContactUtils.getContactNameFromPhoneNumber
import com.f19.message.sms.DirectReplyReceiver
import com.f19.message.sms.MarkAsReadReceiver
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import java.text.SimpleDateFormat
import java.util.*
import com.f19.l10n.R.string as stringR

@Singleton
class SmsNotificationService @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        const val CHANNEL_ID = "message_channel"
        private const val READ_ACTION = "sms.action.mark_as_read"
        private const val REPLY_ACTION = "sms.action.reply"

        const val EXTRA_NAVIGATE_TO = "navigate_to"
        const val EXTRA_THREAD_ID = "THREAD_ID"
        const val EXTRA_ADDRESS = "ADDRESS"
        const val EXTRA_CONTACT_NAME = "contact_name"
        const val EXTRA_CONTACT_ADDRESS = "contact_address"
        const val EXTRA_SUBSCRIPTION_ID = "SUBSCRIPTION_ID"

        const val REMOTE_INPUT_REPLY = "REPLY_TEXT"
        const val DESTINATION_MESSAGE_DETAIL = "message_detail"
        const val CLASS_NAME = "com.f19.truecaller.MainActivity"
    }

    private val messagingStyles = mutableMapOf<Long, NotificationCompat.MessagingStyle>()

    private val notificationManager by lazy {
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    }

    fun showNotification(
        context: Context,
        threadId: Long,
        address: String,
        body: String,
        contactName: String?,
        subscriptionId: Int? = null,
        isReply: Boolean = false
    ) {
        val notificationId = threadId.hashCode()

        if (!notificationManager.activeNotifications.any { it.id == notificationId }) {
            clearMessagingStyle(threadId)
        }

        val displayName = contactName ?: getContactNameFromPhoneNumber(context, address) ?: address

        val messageIntent = Intent().apply {
            setClassName(context, CLASS_NAME)
            putExtra(EXTRA_NAVIGATE_TO, DESTINATION_MESSAGE_DETAIL)
            putExtra(EXTRA_THREAD_ID, threadId)
            putExtra(EXTRA_CONTACT_ADDRESS, address)
            putExtra(EXTRA_CONTACT_NAME, displayName)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            threadId.hashCode(),
            messageIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val senderPerson = Person.Builder()
            .setName(displayName)
            .setKey(address)
            .build()

        val userPerson = Person.Builder()
            .setName(context.getString(stringR.notification_title_replyUser))
            .setKey(context.getString(stringR.notification_title_replyUser))
            .build()

        val messagingStyle = messagingStyles[threadId] ?: run {
            NotificationCompat.MessagingStyle(userPerson)
                .setConversationTitle(displayName)
                .setGroupConversation(false)
        }

        if (!isReply) {
            messagingStyle.addMessage(
                NotificationCompat.MessagingStyle.Message(
                    body,
                    System.currentTimeMillis(),
                    senderPerson
                )
            )
        }

        messagingStyles[threadId] = messagingStyle

        val remoteInput = RemoteInput.Builder(REMOTE_INPUT_REPLY)
            .setLabel(context.getString(stringR.notification_action_reply_hint))
            .build()

        val replyIntent = Intent(context, DirectReplyReceiver::class.java).apply {
            putExtra(EXTRA_THREAD_ID, threadId)
            putExtra(EXTRA_ADDRESS, address)
            subscriptionId?.let {
                putExtra(EXTRA_SUBSCRIPTION_ID, it)
            }
            action = REPLY_ACTION
        }
        val replyPendingIntent = PendingIntent.getBroadcast(
            context,
            threadId.hashCode(),
            replyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )

        val replyAction = NotificationCompat.Action.Builder(
            IconCompat.createWithResource(context, android.R.drawable.ic_menu_send),
            context.getString(stringR.notification_action_reply),
            replyPendingIntent
        ).addRemoteInput(remoteInput)
            .setSemanticAction(NotificationCompat.Action.SEMANTIC_ACTION_REPLY)
            .setShowsUserInterface(false)
            .setAllowGeneratedReplies(true)
            .build()

        val markAsReadIntent = Intent(context, MarkAsReadReceiver::class.java).apply {
            putExtra(EXTRA_THREAD_ID, threadId)
            action = READ_ACTION
        }
        val markAsReadPendingIntent = PendingIntent.getBroadcast(
            context,
            threadId.hashCode(),
            markAsReadIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val markAsReadAction = NotificationCompat.Action.Builder(
            IconCompat.createWithResource(context, android.R.drawable.ic_menu_view),
            context.getString(stringR.notification_action_mark_as_read),
            markAsReadPendingIntent
        ).build()

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.sym_action_chat)
            .setContentTitle(displayName)
            .setContentIntent(contentPendingIntent)
            .setStyle(messagingStyle)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setSilent(isReply)
            .setAutoCancel(true)
            .setGroup(address)
            .setGroupSummary(true)
            .setShowWhen(true)
            .setWhen(System.currentTimeMillis())
            .addAction(replyAction)
            .addAction(markAsReadAction)
            .build()

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            with(NotificationManagerCompat.from(context)) {
                notify(notificationId, notification)
            }
        }
    }

    fun addReplyToNotification(threadId: Long, replyText: String) {
        val messagingStyle = messagingStyles[threadId]
        if (messagingStyle != null) {
            val userPerson = Person.Builder()
                .setName(context.getString(stringR.notification_title_replyUser))
                .setKey(context.getString(stringR.notification_title_replyUser))
                .build()

            messagingStyle.addMessage(
                NotificationCompat.MessagingStyle.Message(
                    replyText,
                    System.currentTimeMillis(),
                    userPerson
                )
            )
            messagingStyles[threadId] = messagingStyle
        }
    }

    fun getMessagingStyle(threadId: Long): NotificationCompat.MessagingStyle? {
        return messagingStyles[threadId]
    }

    private fun clearMessagingStyle(threadId: Long) {
        messagingStyles.remove(threadId)
    }
}