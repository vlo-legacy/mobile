package com.f19.general_setting.setting.ui.view.widget

import android.app.Activity
import android.content.Context
import android.util.Log
import com.f19.general_setting.setting.ui.constants.AdMobConstants
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AppOpenAdManager(private val context: Context) {
    
    private var appOpenAd: AppOpenAd? = null
    private val _isAdLoaded = MutableStateFlow(false)
    val isAdLoaded: StateFlow<Boolean> = _isAdLoaded
    
    private val _isAdLoading = MutableStateFlow(false)
    val isAdLoading: StateFlow<Boolean> = _isAdLoading
    
    private val _adError = MutableStateFlow<String?>(null)
    val adError: StateFlow<String?> = _adError
    
    companion object {
        private const val TAG = "AppOpenAdManager"
        private var instance: AppOpenAdManager? = null
        
        fun getInstance(context: Context): AppOpenAdManager {
            if (instance == null) {
                instance = AppOpenAdManager(context.applicationContext)
            }
            return instance!!
        }
    }
    
    /**
     * Load app open ad
     */
    fun loadAd() {
        if (_isAdLoading.value) {
            Log.d(TAG, "App open ad is already loading")
            return
        }
        
        _isAdLoading.value = true
        _adError.value = null
        
        val adUnitId = AdMobConstants.getInterstitialId() // Using the same ID for now
        Log.d(TAG, "Loading app open ad with ID: $adUnitId")
        
        val adRequest = AdRequest.Builder().build()
        
        AppOpenAd.load(
            context,
            adUnitId,
            adRequest,
            AppOpenAd.APP_OPEN_AD_ORIENTATION_PORTRAIT,
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    Log.d(TAG, "App open ad loaded successfully")
                    appOpenAd = ad
                    _isAdLoaded.value = true
                    _isAdLoading.value = false
                    
                    // Set up full screen content callback
                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            Log.d(TAG, "App open ad was dismissed")
                            appOpenAd = null
                            _isAdLoaded.value = false
                            // Load next ad
                            loadAd()
                        }
                        
                        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                            Log.e(TAG, "App open ad failed to show: ${adError.message}")
                            _adError.value = adError.message
                            appOpenAd = null
                            _isAdLoaded.value = false
                        }
                        
                        override fun onAdShowedFullScreenContent() {
                            Log.d(TAG, "App open ad showed full screen content")
                        }
                        
                        override fun onAdImpression() {
                            Log.d(TAG, "App open ad impression recorded")
                        }
                    }
                }
                
                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    Log.e(TAG, "App open ad failed to load: ${loadAdError.message}")
                    Log.e(TAG, "Error code: ${loadAdError.code}")
                    Log.e(TAG, "Error domain: ${loadAdError.domain}")
                    _adError.value = "Error ${loadAdError.code}: ${loadAdError.message}"
                    appOpenAd = null
                    _isAdLoaded.value = false
                    _isAdLoading.value = false
                    
                    // Handle different error codes
                    when (loadAdError.code) {
                        0 -> { // INTERNAL_ERROR
                            Log.d(TAG, "Internal error, retrying in 5 seconds...")
                            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                loadAd()
                            }, 5000)
                        }
                        1 -> { // INVALID_REQUEST
                            Log.d(TAG, "Invalid request, retrying in 10 seconds...")
                            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                loadAd()
                            }, 10000)
                        }
                        3 -> { // NO_FILL
                            Log.d(TAG, "No fill - no ads available, retrying in 30 seconds...")
                            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                loadAd()
                            }, 30000) // Wait longer for NO_FILL
                        }
                        else -> {
                            Log.d(TAG, "Other error, retrying in 15 seconds...")
                            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                loadAd()
                            }, 15000)
                        }
                    }
                }
            }
        )
    }
    
    /**
     * Show app open ad if loaded
     */
    fun showAdIfAvailable(activity: Activity): Boolean {
        // Check if activity is valid
        if (activity.isFinishing || activity.isDestroyed) {
            Log.d(TAG, "Activity is finishing or destroyed, cannot show app open ad")
            return false
        }
        
        if (appOpenAd != null && _isAdLoaded.value) {
            Log.d(TAG, "Showing app open ad")
            try {
                appOpenAd?.show(activity)
                return true
            } catch (e: Exception) {
                Log.e(TAG, "Error showing app open ad", e)
                return false
            }
        } else {
            // Only load ad if not already loading and no recent error
            if (!_isAdLoading.value && _adError.value?.contains("NO_FILL") != true) {
                Log.d(TAG, "App open ad not ready, loading new ad")
                loadAd()
            } else {
                Log.d(TAG, "App open ad not ready, but already loading or recently failed")
            }
            return false
        }
    }
    
    /**
     * Check if ad is ready to show
     */
    fun isAdReady(): Boolean {
        return appOpenAd != null && _isAdLoaded.value
    }
    
    /**
     * Clear current ad
     */
    fun clearAd() {
        appOpenAd = null
        _isAdLoaded.value = false
        _isAdLoading.value = false
        _adError.value = null
    }
    
    /**
     * Reset error state to allow retrying
     */
    fun resetErrorState() {
        _adError.value = null
        Log.d(TAG, "Error state reset, can retry loading ads")
    }
    
    /**
     * Get current ad state info
     */
    fun getAdStateInfo(): String {
        return "Loaded: ${_isAdLoaded.value}, Loading: ${_isAdLoading.value}, Error: ${_adError.value}"
    }
} 