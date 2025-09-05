package com.f19.call.handler

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.telecom.Call
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat.startActivity
import com.f19.call.activity.call.CallActivity
import com.f19.call.extensions.notificationManager
import com.f19.call.extensions.powerManager
import com.f19.call.extensions.setText
import com.f19.call.extensions.setVisibleIf
import com.f19.call.helpers.ACCEPT_CALL
import com.f19.call.helpers.CallContactAvatarHelper
import com.f19.call.helpers.CallManager
import com.f19.call.helpers.DECLINE_CALL
import com.f19.call.helpers.getCallContact
import com.f19.call.helpers.isOreoPlus
import com.f19.call.receiver.CallActionReceiver
import com.f19.designsystem.R

class CallNotificationManager(private val context: Context) {
    private val CALL_NOTIFICATION_ID = 42
    private val ACCEPT_CALL_CODE = 0
    private val DECLINE_CALL_CODE = 1
    private val notificationManager = context.notificationManager
    private val callContactAvatarHelper = CallContactAvatarHelper(context)

    @SuppressLint("NewApi")
    fun setupNotification(forceLowPriority: Boolean = false, onComplete: (() -> Unit)? = null) {
        getCallContact(context.applicationContext, CallManager.getPrimaryCall()) { callContact ->
            val callContactAvatar = callContactAvatarHelper.getCallContactAvatar(callContact)
            val callState = CallManager.getState()
            // Luôn sử dụng low priority để chỉ hiển thị trên thanh tiện ích
            val isHighPriority = false
            val channelId = "simple_dialer_call"
            if (isOreoPlus()) {
                // Sử dụng IMPORTANCE_DEFAULT để không hiển thị trên màn hình
                val importance = NotificationManager.IMPORTANCE_DEFAULT
                val name = "call_notification_channel"

                NotificationChannel(channelId, name, importance).apply {
                    setSound(null, null)
                    notificationManager.createNotificationChannel(this)
                }
            }

            val openAppIntent = CallActivity.getStartIntent(context)
            val openAppPendingIntent = PendingIntent.getActivity(context, 0, openAppIntent, PendingIntent.FLAG_MUTABLE)

            val acceptCallIntent = Intent(context, CallActionReceiver::class.java)
            acceptCallIntent.action = ACCEPT_CALL
            val acceptPendingIntent =
                PendingIntent.getBroadcast(context, ACCEPT_CALL_CODE, acceptCallIntent, PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_MUTABLE)

            val declineCallIntent = Intent(context, CallActionReceiver::class.java)
            declineCallIntent.action = DECLINE_CALL
            val declinePendingIntent =
                PendingIntent.getBroadcast(context, DECLINE_CALL_CODE, declineCallIntent, PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_MUTABLE)

            var callerName = if (callContact.name.isNotEmpty()) callContact.name else "UK"
            if (callContact.numberLabel.isNotEmpty()) {
                callerName += " - ${callContact.numberLabel}"
            }

            val contentTextId = when (callState) {
                Call.STATE_RINGING -> "Is Calling..."
                Call.STATE_DIALING -> "Dialing..."
                Call.STATE_DISCONNECTED -> "Call Ended"
                Call.STATE_DISCONNECTING -> "Call Ending"
                else -> "Ongoing Call"
            }
//
            val collapsedView = RemoteViews(context.packageName, R.layout.window_call_info).apply {
                setText(R.id.notification_caller_name, callerName)
                setText(R.id.notification_call_status, contentTextId)
                setVisibleIf(R.id.notification_accept_call, callState == Call.STATE_RINGING)

                setOnClickPendingIntent(R.id.notification_decline_call, declinePendingIntent)
                setOnClickPendingIntent(R.id.notification_accept_call, acceptPendingIntent)

                if (callContactAvatar != null) {
//                    setImageViewBitmap(R.id.notification_thumbnail, callContactAvatarHelper.getCircularBitmap(callContactAvatar))
                }
            }

            val builder = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_reply)
                .setContentIntent(openAppPendingIntent)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setCategory(Notification.CATEGORY_CALL)
                .setCustomContentView(collapsedView)
                .setOngoing(true)
                .setSound(null)
                .setUsesChronometer(callState == Call.STATE_ACTIVE)
                .setChannelId(channelId)
                .setStyle(NotificationCompat.DecoratedCustomViewStyle())

            // Loại bỏ fullScreenIntent để không hiển thị trên màn hình

            val notification = builder.build()
            // it's rare but possible for the call state to change by now
            if (CallManager.getState() == callState) {
                notificationManager.notify(CALL_NOTIFICATION_ID, notification)
            }
            
            // Gọi callback khi hoàn thành setup notification
            onComplete?.invoke()
        }
    }

    fun cancelNotification() {
        notificationManager.cancel(CALL_NOTIFICATION_ID)
    }
}