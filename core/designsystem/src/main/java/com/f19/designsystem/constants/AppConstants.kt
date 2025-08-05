package com.f19.designsystem.constants

import com.f19.model.EnvironmentConfig

object AppConstants {
    const val DISTANT_TO_SWIPE_COMPLETE = 20f
    const val ROTATION_ANGLE = 20f
    const val COERCE_FROM_ANGLE = -15f
    const val COERCE_TO_ANGLE = 15f
    const val DIS_SWIPE_LEFT_THRESHOLD = -700f
    const val DIS_SWIPE_RIGHT_THRESHOLD = 700f
    const val SWC_ICON_ROTATE = 180f
    const val CARD_RATIO = 0.7f
    var FIREBASE_TOKEN = ""
    
    // Environment-based configuration using EnvironmentConfig
    val BackEndUrl: String = EnvironmentConfig.backendUrl
    
    // Additional environment-based constants
    val ApiTimeout: Long = EnvironmentConfig.apiTimeout
    val ApiRetryCount: Int = EnvironmentConfig.apiRetryCount
    val EnableDebugLogging: Boolean = EnvironmentConfig.enableDebugLogging
    val EnableNetworkLogging: Boolean = EnvironmentConfig.enableNetworkLogging
}