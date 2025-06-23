package com.f19.callscreening.handler

import android.Manifest
import android.R
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.telecom.Call
//import android.telecom.CallResponse
import android.telecom.CallScreeningService
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
import androidx.annotation.RequiresApi
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

@RequiresApi(Build.VERSION_CODES.N)
class IncomingCallService : CallScreeningService() {

    private val incomingCallAlert = IncomingCallAlert()

    // Thêm TelephonyManager và listener
    private lateinit var telephonyManager: TelephonyManager
    private var lastCallState: Int = TelephonyManager.CALL_STATE_IDLE

    private val phoneStateListener = object : PhoneStateListener() {
        @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
        @RequiresApi(Build.VERSION_CODES.R)
        override fun onCallStateChanged(state: Int, phoneNumber: String?) {
            // Khi chuyển từ OFFHOOK hoặc RINGING về IDLE => cuộc gọi kết thúc hoặc bị từ chối
            if (state == TelephonyManager.CALL_STATE_IDLE &&
                (lastCallState == TelephonyManager.CALL_STATE_OFFHOOK ||
                        lastCallState == TelephonyManager.CALL_STATE_RINGING)
            ) {
                showEndCallNotification(phoneNumber)
            }
            lastCallState = state
        }
    }

    override fun onCreate() {
        super.onCreate()
        if (checkSelfPermission(Manifest.permission.READ_PHONE_STATE)
            == PackageManager.PERMISSION_GRANTED
        ) {
            telephonyManager = getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            telephonyManager.listen(
                phoneStateListener,
                PhoneStateListener.LISTEN_CALL_STATE
            )
        }
        createNotificationChannel()
    }

    override fun onDestroy() {
        // Hủy đăng ký listener
        telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_NONE)
        super.onDestroy()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        incomingCallAlert.closeWindow()
        return super.onStartCommand(intent, flags, startId)
    }

    @SuppressLint("NewApi")
    override fun onScreenCall(callDetails: Call.Details) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (callDetails.callDirection == Call.Details.DIRECTION_INCOMING) {
                val phoneNumber = callDetails.handle.schemeSpecificPart
                phoneNumber?.let {
                    incomingCallAlert.showWindow(this, it)
                }
            }
            respondToCall(callDetails, CallResponse.Builder().build())
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Call Status",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Thông báo trạng thái cuộc gọi kết thúc"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    @RequiresApi(Build.VERSION_CODES.R)
    private fun showEndCallNotification(number: String?) {
        val contentText = if (number != null)
            "Cuộc gọi với $number đã kết thúc"
        else
            "Cuộc gọi đã kết thúc"

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.sym_call_missed)
            .setContentTitle("Call Ended")
            .setContentText(contentText)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(this)
            .notify(NOTIF_ID_END_CALL, notification)
    }

    companion object {
        private const val CHANNEL_ID = "call_end_channel"
        private const val NOTIF_ID_END_CALL = 1001
    }
}
