package com.f19.truecaller

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.util.Log
import com.f19.general_setting.setting.ui.view.widget.AppOpenAdManager
import java.util.concurrent.atomic.AtomicBoolean

class AppLifecycleManager : Application.ActivityLifecycleCallbacks {
    
    private val TAG = "AppLifecycleManager"
    private var isAppInBackground = AtomicBoolean(false)
    private var lastBackgroundTime = 0L
    private val MIN_BACKGROUND_TIME = 30000L // 30 seconds minimum background time
    
    companion object {
        private var instance: AppLifecycleManager? = null
        
        fun getInstance(): AppLifecycleManager {
            if (instance == null) {
                instance = AppLifecycleManager()
            }
            return instance!!
        }
    }
    
    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        Log.d(TAG, "Activity created: ${activity::class.simpleName}")
    }
    
    override fun onActivityStarted(activity: Activity) {
        Log.d(TAG, "Activity started: ${activity::class.simpleName}")
        
        // Check if app is coming back from background
        if (isAppInBackground.get()) {
            val backgroundDuration = System.currentTimeMillis() - lastBackgroundTime
            Log.d(TAG, "App returned from background after ${backgroundDuration}ms")
            
            // Show app open ad if app was in background for sufficient time (30+ seconds)
            if (backgroundDuration >= MIN_BACKGROUND_TIME) {
                // Reset error state to allow retrying
                val adManager = AppOpenAdManager.getInstance(activity)
                adManager.resetErrorState()
                
                // Delay showing ad to ensure app is fully in foreground
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    showAppOpenAd(activity)
                }, 500) // Wait 500ms for app to be fully in foreground
            } else {
                Log.d(TAG, "App was in background for ${backgroundDuration}ms, less than ${MIN_BACKGROUND_TIME}ms, skipping app open ad")
            }
            
            isAppInBackground.set(false)
        }
    }
    
    override fun onActivityResumed(activity: Activity) {
        Log.d(TAG, "Activity resumed: ${activity::class.simpleName}")
    }
    
    override fun onActivityPaused(activity: Activity) {
        Log.d(TAG, "Activity paused: ${activity::class.simpleName}")
    }
    
    override fun onActivityStopped(activity: Activity) {
        Log.d(TAG, "Activity stopped: ${activity::class.simpleName}")
        
        // Check if app is going to background
        if (!activity.isChangingConfigurations) {
            isAppInBackground.set(true)
            lastBackgroundTime = System.currentTimeMillis()
            Log.d(TAG, "App going to background at $lastBackgroundTime")
        }
    }
    
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {
        Log.d(TAG, "Activity save instance state: ${activity::class.simpleName}")
    }
    
    override fun onActivityDestroyed(activity: Activity) {
        Log.d(TAG, "Activity destroyed: ${activity::class.simpleName}")
    }
    
    /**
     * Show app open ad when app returns from background
     */
    private fun showAppOpenAd(activity: Activity) {
        try {
            // Check if activity is still valid and app is in foreground
            if (activity.isFinishing || activity.isDestroyed) {
                Log.d(TAG, "Activity is finishing or destroyed, skipping app open ad")
                return
            }
            
            val adManager = AppOpenAdManager.getInstance(activity)
            
            // Show ad if ready
            Log.d(TAG, "Showing app open ad for background return")
            adManager.showAdIfAvailable(activity)
            
        } catch (e: Exception) {
            Log.e(TAG, "Error showing app open ad", e)
        }
    }
    
    /**
     * Initialize app open ad loading
     */
    fun initializeAds(activity: Activity) {
        try {
            val adManager = AppOpenAdManager.getInstance(activity)
            adManager.loadAd()
            Log.d(TAG, "Initialized app open ad loading")
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing ads", e)
        }
    }
    
    /**
     * Get current app state info
     */
    fun getAppStateInfo(): String {
        return "InBackground: ${isAppInBackground.get()}, LastBackgroundTime: $lastBackgroundTime"
    }
} 