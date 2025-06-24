package com.f19.message.msg

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class DeleteSmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "com.f19.message.msg.action.delete") {
            Log.d("DeleteSmsReceiver", "Delete SMS request received")
        }
    }
}