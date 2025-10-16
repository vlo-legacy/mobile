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

fun requestContactPermission(
    activity: Activity?,
    launcher: ActivityResultLauncher<Array<String>>,
    onShowRationale: () -> Unit
) {
    val shouldShowReadRationale = activity?.shouldShowRequestPermissionRationale(
        Manifest.permission.READ_CONTACTS
    ) == true

    val shouldShowWriteRationale = activity?.shouldShowRequestPermissionRationale(
        Manifest.permission.WRITE_CONTACTS
    ) == true

    if (shouldShowReadRationale || shouldShowWriteRationale) {
        onShowRationale()
        return
    }

    launcher.launch(arrayOf(
        Manifest.permission.READ_CONTACTS,
        Manifest.permission.WRITE_CONTACTS
    ))
}

fun Context.openPermissionSetting() {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        val uri = Uri.fromParts("package", packageName, null)
        data = uri
    }
    startActivity(intent)
}

fun checkCallScreeningRole(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val roleManager = context.getSystemService(RoleManager::class.java)
        roleManager?.isRoleHeld(RoleManager.ROLE_CALL_SCREENING) ?: false
    } else {
        true
    }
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
                val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_DIALER)
                launcher.launch(intent)
            } else {
                onResult(false)
            }
        } else {
            val intent = Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).apply {
                putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, context.packageName)
            }
            launcher.launch(intent)
        }
    } catch (e: Exception) {
        Log.e("RequestDefaultDialer", "Lỗi khi yêu cầu quyền Dialer mặc định: ${e.message}")
        onResult(false)
    }
}

// Biến global để lưu callback
private var callScreeningCallback: ((Boolean) -> Unit)? = null

fun requestDefaultCallScreening(
    context: Context,
    launcher: ActivityResultLauncher<Intent>,
    onResult: (Boolean) -> Unit
) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)!!
            if (roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
                // Kiểm tra xem đã có quyền chưa
                if (roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
                    // Đã có quyền
                    onResult(true)
                } else {
                    // Lưu callback để gọi sau khi có kết quả từ launcher
                    callScreeningCallback = onResult
                    // Chưa có quyền, hiển thị màn hình xin quyền
                    val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
                    launcher.launch(intent)
                }
            } else {
                // Role không khả dụng trên thiết bị này
                Log.w("RequestDefaultCallScreening", "ROLE_CALL_SCREENING không khả dụng trên thiết bị này")
                onResult(false)
            }
        } else {
            // Android 9 và thấp hơn - Call Screening chỉ có từ Android Q+
            Log.w("RequestDefaultCallScreening", "Call Screening chỉ hỗ trợ từ Android Q trở lên")
            onResult(false)
        }
    } catch (e: Exception) {
        Log.e("RequestDefaultCallScreening", "Lỗi khi yêu cầu quyền Call Screening mặc định: ${e.message}")
        onResult(false)
    }
}

fun handleCallScreeningResult(context: Context, resultCode: Int) {
    try {
        val isGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)!!
            roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) && 
            roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
        } else {
            false
        }
        
        Log.d("CallScreeningResult", "Result code: $resultCode, Actually granted: $isGranted")
        
        // Gọi callback với kết quả thực tế
        callScreeningCallback?.invoke(isGranted)
        callScreeningCallback = null // Clear callback sau khi sử dụng
        
    } catch (e: Exception) {
        Log.e("CallScreeningResult", "Lỗi khi xử lý kết quả Call Screening: ${e.message}")
        callScreeningCallback?.invoke(false)
        callScreeningCallback = null
    }
}
