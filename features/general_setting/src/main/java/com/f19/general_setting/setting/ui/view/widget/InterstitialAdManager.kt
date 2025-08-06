package com.f19.general_setting.setting.ui.view.widget

import android.app.Activity
import android.content.Context
import android.util.Log
import com.f19.general_setting.setting.ui.constants.AdMobConstants
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class InterstitialAdManager(private val context: Context) {
    
    private var interstitialAd: InterstitialAd? = null
    private val _isAdLoaded = MutableStateFlow(false)
    val isAdLoaded: StateFlow<Boolean> = _isAdLoaded
    
    private val _isAdLoading = MutableStateFlow(false)
    val isAdLoading: StateFlow<Boolean> = _isAdLoading
    
    private val _adError = MutableStateFlow<String?>(null)
    val adError: StateFlow<String?> = _adError
    
    companion object {
        private const val TAG = "InterstitialAdManager"
        private var instance: InterstitialAdManager? = null
        
        fun getInstance(context: Context): InterstitialAdManager {
            if (instance == null) {
                instance = InterstitialAdManager(context.applicationContext)
            }
            return instance!!
        }
    }
    
    /**
     * Load interstitial ad
     */
    fun loadAd() {
        if (_isAdLoading.value) {
            Log.d(TAG, "Ad is already loading")
            return
        }
        
        _isAdLoading.value = true
        _adError.value = null
        
        val interstitialId = AdMobConstants.getInterstitialId()
        Log.d(TAG, "Loading interstitial ad with ID: $interstitialId")
        
        val adRequest = AdRequest.Builder().build()
        
        InterstitialAd.load(
            context,
            AdMobConstants.getInterstitialId(),
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    Log.d(TAG, "Interstitial ad loaded successfully")
                    interstitialAd = ad
                    _isAdLoaded.value = true
                    _isAdLoading.value = false
                    
                    // Set up full screen content callback
                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            Log.d(TAG, "Interstitial ad was dismissed")
                            interstitialAd = null
                            _isAdLoaded.value = false
                            // Load next ad
                            loadAd()
                        }
                        
                        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                            Log.e(TAG, "Interstitial ad failed to show: ${adError.message}")
                            _adError.value = adError.message
                            interstitialAd = null
                            _isAdLoaded.value = false
                        }
                        
                        override fun onAdShowedFullScreenContent() {
                            Log.d(TAG, "Interstitial ad showed full screen content")
                        }
                        
                        override fun onAdImpression() {
                            Log.d(TAG, "Interstitial ad impression recorded")
                        }
                    }
                }
                
                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    Log.e(TAG, "Interstitial ad failed to load: ${loadAdError.message}")
                    Log.e(TAG, "Error code: ${loadAdError.code}")
                    Log.e(TAG, "Error domain: ${loadAdError.domain}")
                    _adError.value = "Error ${loadAdError.code}: ${loadAdError.message}"
                    interstitialAd = null
                    _isAdLoaded.value = false
                    _isAdLoading.value = false
                    
                    // Retry after delay for certain errors
                    if (loadAdError.code == 0 || loadAdError.code == 1) {
                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                            Log.d(TAG, "Retrying to load interstitial ad...")
                            loadAd()
                        }, 5000) // Retry after 5 seconds
                    }
                }
            }
        )
    }
    
    /**
     * Show interstitial ad if loaded
     */
    fun showAd(activity: Activity): Boolean {
        if (interstitialAd != null && _isAdLoaded.value) {
            Log.d(TAG, "Showing interstitial ad")
            interstitialAd?.show(activity)
            return true
        } else {
            Log.d(TAG, "Interstitial ad not ready, loading new ad")
            loadAd()
            return false
        }
    }
    
    /**
     * Check if ad is ready to show
     */
    fun isAdReady(): Boolean {
        return interstitialAd != null && _isAdLoaded.value
    }
    
    /**
     * Clear current ad
     */
    fun clearAd() {
        interstitialAd = null
        _isAdLoaded.value = false
        _isAdLoading.value = false
        _adError.value = null
    }
    
    /**
     * Get current ad state info
     */
    fun getAdStateInfo(): String {
        return "Loaded: ${_isAdLoaded.value}, Loading: ${_isAdLoading.value}, Error: ${_adError.value}"
    }
} 