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