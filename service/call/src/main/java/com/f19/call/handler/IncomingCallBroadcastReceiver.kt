package com.f19.call.handler

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.telephony.TelephonyManager
import com.f19.call.extensions.isDefaultDialer
import com.f19.call.extensions.phoneNumberStandardization
import com.f19.call.helpers.SpamHelper
import com.f19.call.helpers.SpamHelperProvider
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

            val standardizedNumber = phoneNumber?.phoneNumberStandardization(phoneNumber, regionCode ?: "VN")
            if(!context.isDefaultDialer()){
                when {
                    intent.needToCloseWindowForApiN -> {
                        // Không start CallScreeningService từ background receiver
                        // CallScreeningService sẽ được hệ thống tự động gọi khi có cuộc gọi
                        incomingCallAlert.closeWindow()
                    }
                    phoneNumber == null -> Unit
                    intent.needToShowWindow -> {
                        // Check spam với logic mới
                        standardizedNumber?.let { number ->
                            SpamHelperProvider.createWithApi(context).checkSpam(number,phoneNumber) { spamResult ->
                                val isSpamCall = spamResult.isSpam
                                val blockContact = spamResult.blockContact

                                // Hiển thị window với thông tin blockContact nếu có
                                incomingCallAlert.showWindow(context, phoneNumber, isSpamCall, blockContact,null)
                            }
                        } ?: run {
                            // Fallback nếu không standardize được số
                            incomingCallAlert.showWindow(context, phoneNumber, false, null,null)
                        }
                    }
                    intent.needToCloseWindow -> incomingCallAlert.closeWindow()
                }
            }
        }
    }
}
