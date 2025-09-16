package com.f19.message.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.f19.common.utils.SmsUtils.isDefaultSmsApp
import com.f19.message.domain.repository.MessageRepository
import com.f19.message.notification.SmsNotificationService.Companion.EXTRA_THREAD_ID
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MarkAsReadReceiver : BroadcastReceiver() {

    @Inject
    lateinit var repository: MessageRepository

    companion object {
        private const val READ_ACTION = "sms.action.mark_as_read"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (!isDefaultSmsApp(context)) {
            return
        }
        if (intent.action == READ_ACTION) {
            val pendingResult = goAsync()
            try {
                val threadId = intent.getLongExtra(EXTRA_THREAD_ID, 0L)

                val notificationManager = NotificationManagerCompat.from(context)
                val notificationId = threadId.hashCode()
                notificationManager.cancel(notificationId)

                CoroutineScope(Dispatchers.IO).launch {
                    repository.markThreadAsRead(threadId)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
