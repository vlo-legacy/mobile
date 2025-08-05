package com.f19.common.utils

import android.app.role.RoleManager
import android.content.Context
import android.os.Build
import android.provider.Telephony
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale




fun isDefaultSmsApp(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val roleManager = context.getSystemService(RoleManager::class.java)!!
        roleManager.isRoleHeld(RoleManager.ROLE_SMS)
    } else {
        val defaultSmsPackage = Telephony.Sms.getDefaultSmsPackage(context)
        defaultSmsPackage == context.packageName
    }
}
