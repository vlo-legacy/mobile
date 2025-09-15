package com.f19.message.sms

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Telephony
import android.telephony.SmsManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.Person
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import com.f19.common.Events
import com.f19.common.utils.SmsUtils
import com.f19.common.utils.SmsUtils.isDefaultSmsApp
import com.f19.message.data.local.datasource.MessageLocalDataSource
import com.f19.message.data.remote.MessageRemoteDataSource
import com.f19.message.domain.entity.MessageDetailEntity
import com.f19.message.domain.repository.MessageRepository
import com.f19.message.notification.SmsNotificationService
import com.f19.message.notification.SmsNotificationService.Companion.EXTRA_ADDRESS
import com.f19.message.notification.SmsNotificationService.Companion.EXTRA_SUBSCRIPTION_ID
import com.f19.message.notification.SmsNotificationService.Companion.EXTRA_THREAD_ID
import com.f19.message.notification.SmsNotificationService.Companion.REMOTE_INPUT_REPLY
import com.f19.model.response.MessageDomainEntity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.f19.l10n.R

@AndroidEntryPoint
class DirectReplyReceiver : BroadcastReceiver() {

    @Inject
    lateinit var  repository: MessageRepository

    @Inject
    lateinit var notificationService: SmsNotificationService
    companion object {
        private const val REPLY_ACTION = "sms.action.reply"
    }

    override fun onReceive(context: Context, intent: Intent) {

        if (!isDefaultSmsApp(context)) {
            return
        }

        if (intent.action == REPLY_ACTION) {
            try {
                val threadId = intent.getLongExtra(EXTRA_THREAD_ID,0)
                val address = intent.getStringExtra(EXTRA_ADDRESS) ?: return
                val subId = intent.getIntExtra(EXTRA_SUBSCRIPTION_ID,0)
                val remoteInput = RemoteInput.getResultsFromIntent(intent)
                val replyText = remoteInput?.getCharSequence(REMOTE_INPUT_REPLY)?.toString()

                if (replyText.isNullOrBlank()) {
                    return
                }

                val pendingResult = goAsync()

                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        repository.sendNewSms(
                            address = address,
                            messageBody = replyText,
                            subscriptionId = subId
                        )
                        repository.markThreadAsRead(threadId)

                        notificationService.addReplyToNotification(threadId, replyText)

                        val messagingStyle = notificationService.getMessagingStyle(threadId)
                        if (messagingStyle != null) {
                            notificationService.showNotification(
                                context = context,
                                threadId = threadId,
                                address = address,
                                body = replyText,
                                contactName = null,
                                subscriptionId = subId,
                                isReply = true
                            )
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }

            } catch (e: Exception) {
                Log.e("DirectReplyReceiver", "Error in onReceive", e)
            }
        }
    }
}