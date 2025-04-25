package com.f19.notification

import android.content.Intent
import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        Log.d("FCM", "---- FULL FCM MESSAGE ----")
        Log.d("FCM", "From: ${message.from}")
        Log.d("FCM", "Message ID: ${message.messageId}")
        Log.d("FCM", "Sent time: ${message.sentTime}")
        Log.d("FCM", "TTL: ${message.ttl}")
        Log.d("FCM", "Collapse Key: ${message.collapseKey}")
        Log.d("FCM", "Message Type: ${message.messageType}")

        message.notification?.let {
            Log.d("FCM", "Notification Title: ${it.title}")
            Log.d("FCM", "Notification Body: ${it.body}")
            Log.d("FCM", "Click Action: ${it.clickAction}")
            Log.d("FCM", "Image URL: ${it.imageUrl}")
            Log.d("FCM", "Sound: ${it.sound}")
            Log.d("FCM", "Icon: ${it.icon}")
        }

        if (message.data.isNotEmpty()) {
            Log.d("FCM", "Data Payload:")
            message.data.forEach { (key, value) ->
                Log.d("FCM", " - $key = $value")
            }
        }

        val intent = Intent(this, DialogActivity::class.java).apply {
            putExtra("fcm_message", message.notification?.body ?: "Không có nội dung")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(intent)
    }



    override fun onNewToken(token: String) {
        super.onNewToken(token)
//        FIREBASE_TOKEN=token
//        Log.d("FCM", "New token: $token")
        // You can send this token to your server
    }
}