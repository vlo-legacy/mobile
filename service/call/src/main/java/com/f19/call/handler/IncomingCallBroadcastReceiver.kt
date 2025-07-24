package com.f19.call.handler

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.telephony.TelephonyManager
import com.f19.call.extensions.phoneNumberStandardization
import com.f19.call.helpers.SpamHelper
import com.google.i18n.phonenumbers.PhoneNumberUtil

class IncomingCallBroadcastReceiver : BroadcastReceiver() {

    private val incomingCallAlert = IncomingCallAlert()

    private val Intent.needToShowWindow: Boolean
        get() = getStringExtra(TelephonyManager.EXTRA_STATE) == TelephonyManager.EXTRA_STATE_RINGING

    private val Intent.needToCloseWindow: Boolean
        get() = getStringExtra(TelephonyManager.EXTRA_STATE) == TelephonyManager.EXTRA_STATE_IDLE ||
                getStringExtra(TelephonyManager.EXTRA_STATE) == TelephonyManager.EXTRA_STATE_OFFHOOK

    private val Intent.needToCloseWindowForApiN: Boolean
        get() = Build.VERSION.SDK_INT > Build.VERSION_CODES.M && needToCloseWindow

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == TelephonyManager.ACTION_PHONE_STATE_CHANGED) {
            val phoneNumber = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER)
            } else {
                null
            }

            val phoneUtil = PhoneNumberUtil.getInstance()

            val parsedNumber = try {
                if (phoneNumber?.startsWith("+") == true) {
                    phoneUtil.parse(phoneNumber, null)
                } else {
                    phoneUtil.parse(phoneNumber, "VN")
                }
            } catch (e: Exception) {
                null
            }

            val regionCode = parsedNumber?.let { phoneUtil.getRegionCodeForNumber(it) }

            var isSpamCall = false
            SpamHelper(context).checkSpam(
                phoneNumber.toString().phoneNumberStandardization(phoneNumber.toString(), regionCode.toString())
                    .toString()
            ) { isSpam ->
                if (isSpam) {
                    isSpamCall = true
                } else {
                    isSpamCall = false
                }
            }
            when {
                intent.needToCloseWindowForApiN -> {
                    // Không start CallScreeningService từ background receiver
                    // CallScreeningService sẽ được hệ thống tự động gọi khi có cuộc gọi
                    incomingCallAlert.closeWindow()
                }
                phoneNumber == null -> Unit
                intent.needToShowWindow -> incomingCallAlert.showWindow(context, phoneNumber, isSpamCall)
                intent.needToCloseWindow -> incomingCallAlert.closeWindow()
            }
        }
    }
}
