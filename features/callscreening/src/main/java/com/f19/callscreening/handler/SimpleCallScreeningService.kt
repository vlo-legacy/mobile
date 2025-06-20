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
class SimpleCallScreeningService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        val number = callDetails.handle?.schemeSpecificPart
        when {
//            number != null && isNumberBlocked(number.normalizePhoneNumber()) -> {
//                respondToCall(callDetails, isBlocked = true)
//            }
//
//            number != null && baseConfig.blockUnknownNumbers -> {
//                val simpleContactsHelper = SimpleContactsHelper(this)
//                val privateCursor = getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = true)
//                simpleContactsHelper.exists(number, privateCursor) { exists ->
//                    respondToCall(callDetails, isBlocked = !exists)
//                }
//            }
//
//            number == null && baseConfig.blockHiddenNumbers -> {
//                respondToCall(callDetails, isBlocked = true)
//            }

            else -> {
                respondToCall(callDetails, isBlocked = false)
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
