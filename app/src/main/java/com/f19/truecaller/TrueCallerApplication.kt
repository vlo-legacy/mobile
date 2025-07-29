package com.f19.truecaller

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.request.crossfade
import com.f19.local.security.KeyStoreCrypto
import dagger.hilt.android.HiltAndroidApp
@HiltAndroidApp
class TrueCallerApplication : Application(), SingletonImageLoader.Factory {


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

}