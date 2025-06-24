package com.f19.message.msg

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Telephony
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.f19.chat.conversation.viewmodel.ConversationViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MarkAsReadReceiver @Inject constructor(
    private val viewModel: ConversationViewModel
) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "com.f19.service.message.ACTION_MARK_AS_READ") {
            // Check for READ_SMS and RECEIVE_MMS permissions
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_MMS) != PackageManager.PERMISSION_GRANTED) {
                return
            }

            try {
                val threadId = intent.getLongExtra("THREAD_ID", 0L)
                CoroutineScope(Dispatchers.IO).launch {
                    // Update SMS read status
                    val smsValues = android.content.ContentValues().apply {
                        put(Telephony.Sms.READ, 1)
                    }
                    context.contentResolver.update(
                        Telephony.Sms.CONTENT_URI,
                        smsValues,
                        "${Telephony.Sms.THREAD_ID} = ? AND ${Telephony.Sms.READ} = ?",
                        arrayOf(threadId.toString(), "0")
                    )

                    // Update MMS read status
                    val mmsValues = android.content.ContentValues().apply {
                        put(Telephony.Mms.READ, 1)
                    }
                    context.contentResolver.update(
                        Telephony.Mms.CONTENT_URI,
                        mmsValues,
                        "${Telephony.Mms.THREAD_ID} = ? AND ${Telephony.Mms.READ} = ?",
                        arrayOf(threadId.toString(), "0")
                    )

                    // Update ViewModel
                    viewModel.loadConversations()
                }

                // Cancel notification
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                    @Suppress("MissingPermission")
                    NotificationManagerCompat.from(context).cancel(threadId.hashCode())
                }
            } catch (e: SecurityException) {
                e.printStackTrace()
            }
        }
    }
}