package com.f19.callscreening.activity.dialer

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.f19.designsystem.theme.TrueCallerAppTheme

class DialerActivity : ComponentActivity() {

    // Đăng ký request permission CALL_PHONE
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                // Khi user cấp quyền, thực hiện cuộc gọi
                performCall()
            } else {
                // Có thể show snackbar hay thông báo
            }
        }

    private var pendingNumber: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Lấy số nếu được truyền qua Intent (tel:0123456789)
        pendingNumber = intent.data?.schemeSpecificPart

        setContent {
            TrueCallerAppTheme {
                Box(modifier = Modifier.fillMaxSize()){
                    DialerScreen(
                        initialNumber = pendingNumber.orEmpty(),
                        onNumberChange = { pendingNumber = it },
                        onCallClick = { initiateCall() },
                        onBack = { finish() }
                    )
                }
//                Surface(modifier = Modifier.fillMaxSize()) {
//                    DialerScreen(
//                        initialNumber = pendingNumber.orEmpty(),
//                        onNumberChange = { pendingNumber = it },
//                        onCallClick = { initiateCall() },
//                        onBack = { finish() }
//                    )
//                }
            }
        }
    }

    private fun initiateCall() {
        // Kiểm tra quyền CALL_PHONE
        when {
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.CALL_PHONE
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED -> {
                performCall()
            }
            else -> {
                // Yêu cầu cấp permission
                requestPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
            }
        }
    }

    private fun performCall() {
        pendingNumber?.takeIf { it.isNotBlank() }?.let { number ->
            val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number"))
            startActivity(intent)
        }
    }
}