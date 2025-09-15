package com.f19.message.data.remote

import android.app.PendingIntent
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Telephony
import android.telephony.SmsManager
import com.f19.message.sms.SmsSentReceiver
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class MessageRemoteDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun sendSms(
        address: String,
        messageBody: String,
        messageUri: Uri,
        subscriptionId: Int?
    ) = withContext(Dispatchers.IO) {
        val smsManager = subscriptionId?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                context.getSystemService(SmsManager::class.java).createForSubscriptionId(it)
            else
                SmsManager.getSmsManagerForSubscriptionId(it)
        } ?: context.getSystemService(SmsManager::class.java)
        val messages = smsManager.divideMessage(messageBody)

        val messageId = ContentUris.parseId(messageUri)
        val sentIntent = PendingIntent.getBroadcast(
            context,
            messageId.toInt(),
            Intent(context, SmsSentReceiver::class.java).apply {
                putExtra(SmsSentReceiver.MESSAGE_URI_EXTRA, messageUri.toString())
                putExtra(SmsSentReceiver.MESSAGE_RECIPIENT_EXTRA, address)
            },
            PendingIntent.FLAG_IMMUTABLE
        )

        val sentIntents = ArrayList<PendingIntent>().apply {
            for (i in messages.indices) {
                add(sentIntent)
            }
        }

        if (messages.size == 1) {
            smsManager.sendTextMessage(address, null, messageBody, sentIntent, null)
        } else {
            smsManager.sendMultipartTextMessage(address, null, messages, sentIntents, null)
        }
    }
}