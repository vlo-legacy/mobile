package com.f19.message.sms

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import androidx.core.net.toUri
import com.f19.message.data.local.datasource.MessageLocalDataSource
import com.f19.message.domain.entity.MessageDetailEntity
import com.f19.message.presentation.SmsEvent
import com.f19.message.presentation.SmsEventBus
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SmsSentReceiver : BroadcastReceiver() {
    @Inject
    lateinit var localDataSource: MessageLocalDataSource

    override fun onReceive(context: Context, intent: Intent) {
        val messageUriString = intent.getStringExtra(MESSAGE_URI_EXTRA)
        if (messageUriString == null) return
        val recipientAddress = intent.getStringExtra(MESSAGE_RECIPIENT_EXTRA)
        if (recipientAddress == null) return

        val newStatus = when (resultCode) {
            Activity.RESULT_OK -> Telephony.Sms.STATUS_NONE
            else -> Telephony.Sms.STATUS_FAILED
        }

        val pendingResult = goAsync()
        val messageUri = messageUriString.toUri()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                localDataSource.updateMessageStatus(messageUri, newStatus)
                SmsEventBus.postEvent(SmsEvent.MessageStatusChanged(
                    recipientAddress = recipientAddress,
                    messageId = ContentUris.parseId(messageUri),
                    status = when (newStatus) {
                        Telephony.Sms.STATUS_NONE -> MessageDetailEntity.Status.SENT
                        else -> MessageDetailEntity.Status.FAILED
                    }
                ))
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val MESSAGE_URI_EXTRA = "message_uri"
        const val MESSAGE_RECIPIENT_EXTRA = "message_recipient"
    }
}