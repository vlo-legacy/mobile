package com.f19.message.msg

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.telephony.SmsMessage
import android.util.Log
import com.f19.service.message.MessageService

open class SmsReceiver : BroadcastReceiver() {
    private val TAG = "SmsReceiver"

    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "App log: SmsReceiver triggered with action: ${intent.action}")


        if (intent.action != "android.provider.Telephony.SMS_RECEIVED") {
            Log.d(TAG, "App log: Incorrect action: ${intent.action}, exiting")
            return
        }

        val bundle: Bundle? = intent.extras
        if (bundle == null) {
            Log.e(TAG, "App log: Bundle is null, exiting")
            return
        }
        Log.d(TAG, "App log: Received bundle with extras")

        val pdus = bundle.get("pdus") as? Array<*>
        if (pdus == null) {
            Log.e(TAG, "App log: PDUs array is null, exiting")
            return
        }
        Log.d(TAG, "App log: Received ${pdus.size} PDUs")

        val messages = pdus.map {
            SmsMessage.createFromPdu(it as ByteArray, bundle.getString("format"))
        }
        if (messages.isEmpty()) {
            Log.e(TAG, "App log: No messages parsed, exiting")
            return
        }
        Log.d(TAG, "App log: Parsed ${messages.size} messages")

        val sender = messages.firstOrNull()?.originatingAddress
        if (sender == null) {
            Log.e(TAG, "App log: Sender is null, exiting")
            return
        }
        val content = messages.joinToString("") { it.messageBody }
        Log.d(TAG, "App log: SMS from sender: $sender, content: $content")

        MessageService.handleSms(context, sender, content)
        Log.d(TAG, "App log: Called MessageService.handleSms for sender: $sender")
    }
}