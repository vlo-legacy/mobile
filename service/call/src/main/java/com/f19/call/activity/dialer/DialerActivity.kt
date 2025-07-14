package com.f19.call.activity.dialer

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.telecom.PhoneAccount
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.f19.call.extensions.config
import com.f19.call.extensions.getBlockedNumbers
import com.f19.call.extensions.isDefaultDialer
import com.f19.call.extensions.isNumberBlocked
import com.f19.call.extensions.showErrorToast
import com.f19.call.extensions.telecomManager
import com.f19.call.extensions.toast
import com.f19.call.helpers.REQUEST_CODE_SET_DEFAULT_DIALER
import com.f19.designsystem.theme.TrueCallerAppTheme

//class DialerActivity : ComponentActivity() {
//
//    // Đăng ký request permission CALL_PHONE
//    private val requestPermissionLauncher =
//        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
//            if (granted) {
//                // Khi user cấp quyền, thực hiện cuộc gọi
//                performCall()
//            } else {
//                // Có thể show snackbar hay thông báo
//            }
//        }
//
//    private var pendingNumber: String? = null
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        // Lấy số nếu được truyền qua Intent (tel:0123456789)
//        pendingNumber = intent.data?.schemeSpecificPart
//
//        setContent {
//            TrueCallerAppTheme {
//                Box(modifier = Modifier.fillMaxSize()){
//                    DialerScreen(
//                        initialNumber = pendingNumber.orEmpty(),
//                        onNumberChange = { pendingNumber = it },
//                        onCallClick = { initiateCall() },
//                        onBack = { finish() }
//                    )
//                }
////                Surface(modifier = Modifier.fillMaxSize()) {
////                    DialerScreen(
////                        initialNumber = pendingNumber.orEmpty(),
////                        onNumberChange = { pendingNumber = it },
////                        onCallClick = { initiateCall() },
////                        onBack = { finish() }
////                    )
////                }
//            }
//        }
//    }
//
//    private fun initiateCall() {
//        // Kiểm tra quyền CALL_PHONE
//        when {
//            ContextCompat.checkSelfPermission(
//                this, Manifest.permission.CALL_PHONE
//            ) == android.content.pm.PackageManager.PERMISSION_GRANTED -> {
//                performCall()
//            }
//            else -> {
//                // Yêu cầu cấp permission
//                requestPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
//            }
//        }
//    }
//
//    private fun performCall() {
//        pendingNumber?.takeIf { it.isNotBlank() }?.let { number ->
//            val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number"))
//            startActivity(intent)
//        }
//    }
//}

class DialerActivity : ComponentActivity() {
    private var callNumber: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (intent.action == Intent.ACTION_CALL && intent.data != null) {
            callNumber = intent.data

            // make sure Simple Dialer is the default Phone app before initiating an outgoing call
            if (!isDefaultDialer()) {
//                launchSetDefaultDialerIntent()
            } else {
                initOutgoingCall()
            }
        } else {
            toast("An unknown error occurred")
            finish()
        }
    }

    @SuppressLint("MissingPermission")
    private fun initOutgoingCall() {
        try {
            if (isNumberBlocked(callNumber.toString().replace("tel:", ""), getBlockedNumbers())) {
                toast("The number you are calling is blocked")
                finish()
                return
            }

            getHandleToUse(intent, callNumber.toString()) { handle ->
                if (handle != null) {
                    Bundle().apply {
                        putParcelable(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, handle)
                        putBoolean(TelecomManager.EXTRA_START_CALL_WITH_VIDEO_STATE, false)
                        putBoolean(TelecomManager.EXTRA_START_CALL_WITH_SPEAKERPHONE, false)
                        telecomManager.placeCall(callNumber, this)
                    }
                }
                finish()
            }
        } catch (e: Exception) {
            showErrorToast(e)
            finish()
        }
    }

    @SuppressLint("MissingPermission")
    fun getHandleToUse(intent: Intent?, phoneNumber: String, callback: (handle: PhoneAccountHandle?) -> Unit) {
        val defaultHandle = telecomManager.getDefaultOutgoingPhoneAccount(PhoneAccount.SCHEME_TEL)
        when {
            intent?.hasExtra(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE) == true -> callback(intent.getParcelableExtra(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE)!!)
            config.getCustomSIM(phoneNumber) != null -> {
                callback(config.getCustomSIM(phoneNumber))
            }

            defaultHandle != null -> callback(defaultHandle)
//                else -> {
//                    SelectSIMDialog(this, phoneNumber, onDismiss = {
//                        if (this is DialerActivity) {
//                            finish()
//                        }
//                    }) { handle ->
//                        callback(handle)
//                    }
//                }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, resultData: Intent?) {
        super.onActivityResult(requestCode, resultCode, resultData)
        if (requestCode == REQUEST_CODE_SET_DEFAULT_DIALER) {
            if (!isDefaultDialer()) {
                try {
//                    hideKeyboard()
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.parse("package:$packageName")
                        startActivity(this)
                    }
                    toast("Please make this app the default Phone app", Toast.LENGTH_LONG)
                } catch (ignored: Exception) {
                }
                finish()
            } else {
                initOutgoingCall()
            }
        }
    }

}