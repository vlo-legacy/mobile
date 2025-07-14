package com.f19.message.msg

import android.app.Service
import android.content.Intent
import android.net.Uri
import android.telephony.SmsManager
import android.util.Log
import kotlin.text.isNullOrEmpty
import kotlin.text.trim

class HeadlessSmsSendService : Service() {
    override fun onBind(intent: Intent?) = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            if (intent == null) {
                Log.e(TAG, "Intent is null")
                return START_NOT_STICKY
            }

            // Kiểm tra hành động Intent
            if (intent.action == "android.intent.action.RESPOND_VIA_MESSAGE") {
                // Lấy số điện thoại từ URI (sms:// hoặc smsto://)
                val number = intent.data?.schemeSpecificPart?.trim()
                // Lấy nội dung tin nhắn từ Intent
                val text = intent.getStringExtra(Intent.EXTRA_TEXT)

                if (!number.isNullOrEmpty() && !text.isNullOrEmpty()) {
                    // Gửi SMS
                    sendSms(number, text)
                    Log.d(TAG, "Sent SMS to $number: $text")
                } else {
                    Log.e(TAG, "Invalid number or text: number=$number, text=$text")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error sending SMS: ${e.message}")
        }

        return START_NOT_STICKY
    }

    private fun sendSms(number: String, message: String) {
        try {
            val smsManager = SmsManager.getDefault()
            smsManager.sendTextMessage(number, null, message, null, null)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send SMS: ${e.message}")
        }
    }

    companion object {
        private const val TAG = "HeadlessSmsSendService"
    }
}