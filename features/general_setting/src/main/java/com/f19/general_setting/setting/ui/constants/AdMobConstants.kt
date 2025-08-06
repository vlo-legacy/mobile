package com.f19.general_setting.setting.ui.constants

object AdMobConstants {
    // Single AdMob IDs for both debug and production
    const val APP_ID = "ca-app-pub-3332165456551481~5802184458"
    const val BANNER_ID = "ca-app-pub-3332165456551481/8268565698"
    const val INTERSTITIAL_ID = "ca-app-pub-3332165456551481/4778764867"
    
    // Test Ad IDs (for development)
    const val TEST_APP_ID = "ca-app-pub-3332165456551481~5802184458"
    const val TEST_BANNER_ID = "ca-app-pub-3332165456551481/8268565698"
    const val TEST_INTERSTITIAL_ID = "ca-app-pub-3332165456551481/4778764867"
    
    // Get banner ID (use test ID for debug builds)
    fun getBannerId(): String {
        return TEST_BANNER_ID // Use test ID for now
    }
    
    // Get app ID (use test ID for debug builds)
    fun getAppId(): String {
        return TEST_APP_ID // Use test ID for now
    }
    
    // Get interstitial ID (use test ID for debug builds)
    fun getInterstitialId(): String {
        return "ca-app-pub-3332165456551481/4778764867" // Use your specific interstitial ID
    }
} 