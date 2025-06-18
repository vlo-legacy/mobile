package com.f19.message.msg

import android.content.Context
import android.content.Intent
import android.provider.Telephony.Sms.Intents.WAP_PUSH_RECEIVED_ACTION
import android.util.Log
import com.f19.service.message.MessageService
import com.f19.service.message.model.NotificationInd
import com.f19.service.message.util.MessageUtils
import com.f19.service.message.util.PduParser

class WapPushReceiver : SmsReceiver() {
    private val TAG = "WapPushReceiver"

    override fun onReceive(ctx: Context, intent: Intent) {
        Log.d(TAG, "App log: WapPushReceiver triggered with action: ${intent.action}")

        if (intent.action != WAP_PUSH_RECEIVED_ACTION) {
            Log.d(TAG, "App log: Incorrect action, exiting")
            return
        }

        val data = intent.extras?.getByteArray("data")
        if (data == null) {
            Log.e(TAG, "App log: PDU data is null, exiting")
            return
        }
        Log.d(TAG, "App log: Received PDU data: ${data.size} bytes")

        val pdu = PduParser(data, true).parse() as? NotificationInd
        if (pdu == null) {
            Log.e(TAG, "App log: Failed to parse PDU or not NotificationInd, exiting")
            return
        }
        Log.d(TAG, "App log: PDU parsed successfully")

        val sender = pdu.from.string
        val transactionId = String(pdu.transactionId)
        Log.d(TAG, "App log: MMS from sender: $sender, transactionId: $transactionId")

        Thread {
            Log.d(TAG, "App log: Starting thread to retrieve MMS content")
            repeat(60) {
                Thread.sleep(1000)
                val message = MessageUtils.retrieveMmsText(ctx, transactionId)
                if (!message.isNullOrBlank()) {
                    Log.d(TAG, "App log: Retrieved MMS content: $message")
                    MessageService.handleMms(ctx, sender, message)
                    Log.d(TAG, "App log: Called MessageService.handleMms for sender: $sender")
                    return@Thread
                } else {
                    Log.d(TAG, "App log: MMS content not available yet, retrying ($it/60)")
                }
            }
            Log.w(TAG, "App log: Failed to retrieve MMS content after 60 attempts")
        }.start()
    }
}