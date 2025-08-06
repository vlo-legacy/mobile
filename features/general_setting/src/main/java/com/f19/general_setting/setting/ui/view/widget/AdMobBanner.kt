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
    bannerId: String = AdMobConstants.getBannerId()
) {
    val context = LocalContext.current
    var isAdLoaded by remember { mutableStateOf(false) }
    var adError by remember { mutableStateOf<String?>(null) }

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
                            }

                            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                                super.onAdFailedToLoad(loadAdError)
                                adError = loadAdError.message
                                Log.e("AdMobBanner", "Ad failed to load: ${loadAdError.message}")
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