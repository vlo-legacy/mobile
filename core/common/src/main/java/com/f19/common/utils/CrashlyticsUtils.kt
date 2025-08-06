package com.f19.common.utils

import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics

object CrashlyticsUtils {
    
    private const val TAG = "CrashlyticsUtils"
    
    /**
     * Log a non-fatal error to Crashlytics
     */
    fun logError(throwable: Throwable, message: String? = null) {
        try {
            if (message != null) {
                FirebaseCrashlytics.getInstance().log(message)
            }
            FirebaseCrashlytics.getInstance().recordException(throwable)
            Log.e(TAG, "Error logged to Crashlytics: ${throwable.message}")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to log error to Crashlytics", e)
        }
    }
    
    /**
     * Log a custom message to Crashlytics
     */
    fun logMessage(message: String) {
        try {
            FirebaseCrashlytics.getInstance().log(message)
            Log.d(TAG, "Message logged to Crashlytics: $message")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to log message to Crashlytics", e)
        }
    }
    
    /**
     * Set a custom key-value pair for crash reports
     */
    fun setCustomKey(key: String, value: String) {
        try {
            FirebaseCrashlytics.getInstance().setCustomKey(key, value)
            Log.d(TAG, "Custom key set: $key = $value")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set custom key to Crashlytics", e)
        }
    }
    
    /**
     * Set user identifier for crash reports
     */
    fun setUserId(userId: String) {
        try {
            FirebaseCrashlytics.getInstance().setUserId(userId)
            Log.d(TAG, "User ID set: $userId")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set user ID to Crashlytics", e)
        }
    }
    
    /**
     * Enable or disable Crashlytics collection
     */
    fun setCrashlyticsCollectionEnabled(enabled: Boolean) {
        try {
            FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(enabled)
            Log.d(TAG, "Crashlytics collection ${if (enabled) "enabled" else "disabled"}")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set Crashlytics collection enabled", e)
        }
    }
    

} 