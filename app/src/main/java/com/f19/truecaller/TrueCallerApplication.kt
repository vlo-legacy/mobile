package com.f19.truecaller

import android.app.Application
import androidx.work.Configuration
import androidx.work.WorkManager
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.request.crossfade
import com.f19.local.security.KeyStoreCrypto
import com.google.android.gms.ads.MobileAds
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.HiltAndroidApp
@HiltAndroidApp
class TrueCallerApplication : Application(), SingletonImageLoader.Factory, Configuration.Provider {


    override fun onCreate() {
        super.onCreate()
        KeyStoreCrypto.generateRSAKeyIfNeeded()
        val prefs = getSharedPreferences("secure_prefs", MODE_PRIVATE)
        if (!prefs.contains("encrypted_aes_key")) {
            KeyStoreCrypto.generateAndStoreAesKey(this)
        }
        
        // Initialize WorkManager
//        WorkManager.initialize(this, workManagerConfiguration)
//
        // Initialize Google AdMob
//        MobileAds.initialize(this) { initializationStatus ->
//            android.util.Log.d("AdMob", "AdMob initialization completed")
//        }
        
        // Initialize Firebase Crashlytics
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(true)
        android.util.Log.d("Crashlytics", "Firebase Crashlytics initialized")
        
        // Register app lifecycle callbacks for interstitial ads
        registerActivityLifecycleCallbacks(AppLifecycleManager.getInstance())
        android.util.Log.d("AppLifecycle", "App lifecycle manager registered")
    }
    
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setMinimumLoggingLevel(android.util.Log.INFO)
            .build()

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        return ImageLoader.Builder(context)
            .crossfade(true)
            .build()
    }

}