package com.f19.call.handler

import android.app.KeyguardManager
import android.content.Intent
import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import android.util.Log
import androidx.annotation.RequiresApi
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.extensions.isNumberBlocked
import com.f19.call.extensions.normalizePhoneNumber
import com.f19.call.extensions.phoneNumberStandardization
import com.f19.call.helpers.SimpleContactsHelper
import com.f19.call.helpers.SpamHelper
import com.google.i18n.phonenumbers.PhoneNumberUtil

@RequiresApi(Build.VERSION_CODES.N)
class SimpleCallScreeningService : CallScreeningService() {

    private val incomingCallAlert = IncomingCallAlert()

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        incomingCallAlert.closeWindow()
        return super.onStartCommand(intent, flags, startId)
    }

    override fun onScreenCall(callDetails: Call.Details) {
        val number = callDetails.handle?.schemeSpecificPart

        val phoneUtil = PhoneNumberUtil.getInstance()

        val parsedNumber = try {
            if (number?.startsWith("+") == true) {
                phoneUtil.parse(number, null)
            } else {
                phoneUtil.parse(number, "VN")
            }
        } catch (e: Exception) {
            null
        }

        val regionCode = parsedNumber?.let { phoneUtil.getRegionCodeForNumber(it) }

        val isScreenLocked = (getSystemService(KEYGUARD_SERVICE) as KeyguardManager).isDeviceLocked
        var isSpamCall = false
        SpamHelper(this).checkSpam(
            number.toString().phoneNumberStandardization(number.toString(), regionCode.toString())
                .toString()
        ) { isSpam ->
            if (isSpam) {
                isSpamCall = true
            } else {
                isSpamCall = false
            }
        }

        when {
            number != null && isNumberBlocked(number.normalizePhoneNumber()) -> {
                respondToCall(callDetails, isBlocked = true)
            }

            number != null && baseConfig.blockUnknownNumbers -> {
                val simpleContactsHelper = SimpleContactsHelper(this)
                val privateCursor =
                    getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = true)
                simpleContactsHelper.exists(number, privateCursor) { exists ->
                    respondToCall(callDetails, isBlocked = !exists)
                }
            }

            number == null && baseConfig.blockHiddenNumbers -> {
                showDialog(callDetails, isScreenLocked, isSpamCall)
                respondToCall(callDetails, isBlocked = true)
            }

            else -> {
                showDialog(callDetails, isScreenLocked, isSpamCall)
                respondToCall(callDetails, isBlocked = false)
            }
        }
    }


    private fun showDialog(callDetails: Call.Details, isLockScreen: Boolean, isSpamCall: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (callDetails.callDirection == Call.Details.DIRECTION_INCOMING && !isLockScreen) {
                val phoneNumber = callDetails.handle.schemeSpecificPart
                phoneNumber?.let {
                    incomingCallAlert.showWindow(this, it, isSpamCall)
                }
            }
        }
    }

    private fun respondToCall(callDetails: Call.Details, isBlocked: Boolean) {
        val response = CallResponse.Builder()
            .setDisallowCall(isBlocked)
            .setRejectCall(isBlocked)
            .setSkipCallLog(isBlocked)
            .setSkipNotification(isBlocked)
            .build()

        respondToCall(callDetails, response)
    }
}
