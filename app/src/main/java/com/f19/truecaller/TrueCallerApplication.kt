package com.f19.truecaller

import android.app.Application
import android.util.Log
import androidx.work.Configuration
import androidx.work.WorkManager
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.request.crossfade
import com.f19.call.db_auto.manager.SpamImportManager
import com.f19.call.db_auto.worker.SpamImportWorkerFactory
import com.f19.local.security.KeyStoreCrypto
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class TrueCallerApplication : Application(), SingletonImageLoader.Factory, Configuration.Provider {

    @Inject
    lateinit var spamImportWorkerFactory: SpamImportWorkerFactory
    
    @Inject
    lateinit var spamImportManager: SpamImportManager

    override fun onCreate() {
        super.onCreate()
        KeyStoreCrypto.generateRSAKeyIfNeeded()
        val prefs = getSharedPreferences("secure_prefs", MODE_PRIVATE)
        if (!prefs.contains("encrypted_aes_key")) {
            KeyStoreCrypto.generateAndStoreAesKey(this)
        }
        
        // Khởi động import spam ngầm khi app khởi động
//        startBackgroundSpamImport()
    }
    
    /**
     * Khởi động import spam trong background khi app khởi động
     */
//    private fun startBackgroundSpamImport() {
//        try {
//            Log.d("TrueCallerApplication", "Starting background spam import on app startup...")
//            spamImportManager.startImport()
//        } catch (e: Exception) {
//            Log.e("TrueCallerApplication", "Error starting spam import on app startup", e)
//        }
//    }
    
    /**
     * Khởi động import spam khi app đóng
     */
    override fun onTerminate() {
        super.onTerminate()
        try {
            Log.d("TrueCallerApplication", "App terminating, ensuring spam import continues...")
//            spamImportManager.startImmediateImport()
        } catch (e: Exception) {
            Log.e("TrueCallerApplication", "Error starting spam import on app terminate", e)
        }
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        return ImageLoader.Builder(context)
            .crossfade(true)
            .build()
    }

//    override fun getWorkManagerConfiguration(): Configuration {
//        return Configuration.Builder()
//            .setWorkerFactory(spamImportWorkerFactory)
//            .build()
//    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(spamImportWorkerFactory)
            .build()
}