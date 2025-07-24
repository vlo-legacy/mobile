package com.f19.truecaller

import android.app.Application
import androidx.work.Configuration
import androidx.work.WorkManager
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.request.crossfade
import com.f19.call.db_auto.worker.SpamImportWorkerFactory
import com.f19.local.security.KeyStoreCrypto
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class TrueCallerApplication : Application(), SingletonImageLoader.Factory, Configuration.Provider {

    @Inject
    lateinit var spamImportWorkerFactory: SpamImportWorkerFactory

    override fun onCreate() {
        super.onCreate()
        KeyStoreCrypto.generateRSAKeyIfNeeded()
        val prefs = getSharedPreferences("secure_prefs", MODE_PRIVATE)
        if (!prefs.contains("encrypted_aes_key")) {
            KeyStoreCrypto.generateAndStoreAesKey(this)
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