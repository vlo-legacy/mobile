package com.f19.general_setting.setting.ui.view.widget

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.f19.general_setting.setting.ui.constants.AdMobConstants
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.AdListener

@Composable
fun AdMobBanner(
    modifier: Modifier = Modifier,
    bannerId: String = AdMobConstants.getBannerId(),
    onAdLoaded: (() -> Unit)? = null,
    onAdFailed: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var isAdLoaded by remember { mutableStateOf(false) }
    var adError by remember { mutableStateOf<String?>(null) }
    var retryCount by remember { mutableStateOf(0) }
    val maxRetries = 3

    // Use the banner ID from constants
    val finalBannerId = AdMobConstants.BANNER_ID
    
    // Log the banner ID being used
    LaunchedEffect(finalBannerId) {
        android.util.Log.d("AdMobBanner", "Using banner ID: $finalBannerId")
    }

    DisposableEffect(context) {
        // Initialize AdMob when the composable is first created
        if (context is Activity) {
            try {
                // AdMob will be initialized automatically via AndroidManifest.xml
                Log.d("AdMobBanner", "AdMob initialized")
            } catch (e: Exception) {
                Log.e("AdMobBanner", "Error initializing AdMob: ${e.message}")
                adError = e.message
            }
        }
        onDispose { }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { context ->
                    AdView(context).apply {
                        setAdSize(AdSize.BANNER)
                        adUnitId = finalBannerId
                        adListener = object : AdListener() {
                            override fun onAdLoaded() {
                                super.onAdLoaded()
                                isAdLoaded = true
                                Log.d("AdMobBanner", "Ad loaded successfully with ID: $finalBannerId")
                                onAdLoaded?.invoke()
                            }

                            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                                super.onAdFailedToLoad(loadAdError)
                                adError = loadAdError.message
                                Log.e("AdMobBanner", "Ad failed to load: ${loadAdError.message}")
                                Log.e("AdMobBanner", "Error code: ${loadAdError.code}")
                                Log.e("AdMobBanner", "Error domain: ${loadAdError.domain}")
                                
                                // Handle different error types
                                when (loadAdError.code) {
                                    0 -> {
                                        Log.d("AdMobBanner", "Internal error - will retry automatically")
                                        if (retryCount < maxRetries) {
                                            retryCount++
                                            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                                Log.d("AdMobBanner", "Retrying banner ad (attempt $retryCount)")
                                                this@apply.loadAd(AdRequest.Builder().build())
                                            }, 5000)
                                        } else {
                                            onAdFailed?.invoke()
                                        }
                                    }
                                    1 -> {
                                        Log.d("AdMobBanner", "Invalid request - check ad unit ID")
                                        onAdFailed?.invoke()
                                    }
                                    3 -> {
                                        Log.d("AdMobBanner", "No fill - no ads available, this is normal during testing")
                                        onAdFailed?.invoke()
                                    }
                                    else -> {
                                        Log.d("AdMobBanner", "Other error: ${loadAdError.code}")
                                        onAdFailed?.invoke()
                                    }
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxSize(),
                update = { adView ->
                    if (!isAdLoaded && adError == null) {
                        try {
                            val adRequest = AdRequest.Builder().build()
                            adView.loadAd(adRequest)
                            Log.d("AdMobBanner", "Loading ad with ID: $finalBannerId")
                        } catch (e: Exception) {
                            Log.e("AdMobBanner", "Error loading ad: ${e.message}")
                            adError = e.message
                        }
                    }
                }
            )
        }
    }
} 