package com.f19.general_setting.setting.ui.constants

object AdMobConstants {
    // Single AdMob IDs for both debug and production
    const val APP_ID = "ca-app-pub-3332165456551481~6280609916"
    const val BANNER_ID = "ca-app-pub-3332165456551481/3217422753"
    
    // Get banner ID (same for debug and production)
    fun getBannerId(): String {
        return BANNER_ID
    }
    
    // Get app ID (same for debug and production)
    fun getAppId(): String {
        return APP_ID
    }
} 