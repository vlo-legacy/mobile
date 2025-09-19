package com.f19.common.utils

import android.Manifest
import android.app.Activity
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.provider.Telephony
import android.telecom.TelecomManager
import android.util.Log
import androidx.activity.result.ActivityResultLauncher

fun requestReadSmsPermission(
    activity: Activity?,
    launcher: ActivityResultLauncher<String>,
    onShowRationale: () -> Unit
) {
    if (activity?.shouldShowRequestPermissionRationale(Manifest.permission.READ_SMS) == true) {
        onShowRationale()
        return
    }
    launcher.launch(Manifest.permission.READ_SMS)
}

fun Context.openPermissionSetting() {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        val uri = Uri.fromParts("package", packageName, null)
        data = uri
    }
    startActivity(intent)
}

fun requestDefaultSmsRole(
    context: Context,
    launcher: ActivityResultLauncher<Intent>,
    onResult: (Boolean) -> Unit
) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)!!
            if (roleManager.isRoleAvailable(RoleManager.ROLE_SMS) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_SMS)
            ) {
                val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_SMS)
                launcher.launch(intent)
            } else {
                onResult(roleManager.isRoleHeld(RoleManager.ROLE_SMS))
            }
        } else {
            val defaultSmsPackage = Telephony.Sms.getDefaultSmsPackage(context)
            if (defaultSmsPackage == context.packageName) {
                onResult(true)
            } else {
                val intent = Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT)
                intent.putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, context.packageName)
                launcher.launch(intent)
            }
        }
    } catch (e: Exception) {
        Log.e("RequestDefaultSms", "Lỗi khi yêu cầu quyền SMS mặc định: ${e.message}")
        onResult(false)
    }
}

fun requestDefaultDialer(
    context: Context,
    launcher: ActivityResultLauncher<Intent>,
    onResult: (Boolean) -> Unit
) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)!!
            if (roleManager.isRoleAvailable(RoleManager.ROLE_DIALER)) {
                if (roleManager.isRoleHeld(RoleManager.ROLE_DIALER)) {
                    // App đã có quyền Dialer mặc định
                    onResult(true)
                } else {
                    // Yêu cầu quyền Dialer mặc định
                    val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_DIALER)
                    launcher.launch(intent)
                }
            } else {
                // Role không khả dụng trên thiết bị này
                Log.w("RequestDefaultDialer", "ROLE_DIALER không khả dụng trên thiết bị này")
                onResult(false)
            }
        } else {
            // Android 9 và thấp hơn
            val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
            if (telecomManager != null) {
                val defaultDialer = telecomManager.defaultDialerPackage
                if (defaultDialer == context.packageName) {
                    // App đã là Dialer mặc định
                    onResult(true)
                } else {
                    // Mở màn hình đổi Dialer mặc định
                    val intent = Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).apply {
                        putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, context.packageName)
                    }
                    launcher.launch(intent)
                }
            } else {
                Log.e("RequestDefaultDialer", "Không thể lấy TelecomManager")
                onResult(false)
            }
        }
    } catch (e: Exception) {
        Log.e("RequestDefaultDialer", "Lỗi khi yêu cầu quyền Dialer mặc định: ${e.message}")
        onResult(false)
    }
}