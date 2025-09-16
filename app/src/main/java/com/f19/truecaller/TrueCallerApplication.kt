package com.f19.truecaller

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.database.sqlite.SQLiteDatabase
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.request.crossfade
import com.f19.common.BuildConfig
import com.f19.l10n.R
import com.f19.local.security.KeyStoreCrypto
import com.f19.message.notification.SmsNotificationService.Companion.CHANNEL_ID
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.instana.android.Instana
import com.instana.android.core.InstanaConfig
import com.tencent.mmkv.MMKV
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class TrueCallerApplication : Application(), SingletonImageLoader.Factory, Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override fun onCreate() {
        super.onCreate()

        // Initialize SQLCipher native libraries
        System.loadLibrary("sqlcipher")

        KeyStoreCrypto.generateRSAKeyIfNeeded()
        val prefs = getSharedPreferences("secure_prefs", MODE_PRIVATE)
        if (!prefs.contains("encrypted_aes_key")) {
            KeyStoreCrypto.generateAndStoreAesKey(this)
        }

        createNotificationChannel()

        // Initialize WorkManager
//        WorkManager.initialize(this, workManagerConfiguration)
//
        // Initialize Google AdMob
//        MobileAds.initialize(this) { initializationStatus ->
//            android.util.Log.d("AdMob", "AdMob initialization completed")
//        }


        // Initialize Firebase Crashlytics
        FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled = BuildConfig.BUILD_TYPE != "debug"

        // Register app lifecycle callbacks for interstitial ads
        registerActivityLifecycleCallbacks(AppLifecycleManager.getInstance())

        if (BuildConfig.BUILD_TYPE != "debug") initInstana()

        MMKV.initialize(this)
    }

    private fun createNotificationChannel() {
        val audioAttributes = AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .build()
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = getString(R.string.notification_channel_description)
            setSound(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI, audioAttributes)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 200, 100, 200)
        }
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        notificationManager.createNotificationChannel(channel)
    }

    private fun initInstana() {
        Instana.setup(
            this,
            InstanaConfig(
                reportingURL = getString(mobi.vlo.callerid.R.string.instana_reporting_url),
                key = getString(mobi.vlo.callerid.R.string.instana_api_key),
            )
        )
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(android.util.Log.INFO)
            .build()

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        return ImageLoader.Builder(context)
            .crossfade(true)
            .build()
    }

}