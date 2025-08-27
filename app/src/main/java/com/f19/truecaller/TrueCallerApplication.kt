package com.f19.truecaller

import android.app.Application
import android.util.Log
import androidx.work.Configuration
import androidx.work.WorkManager
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import okhttp3.OkHttpClient
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager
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
        WorkManager.initialize(this, workManagerConfiguration)

        // Initialize Google AdMob
        MobileAds.initialize(this) { initializationStatus ->
            android.util.Log.d("AdMob", "AdMob initialization completed")
        }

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
        Log.d("TrueCallerApp", "Creating ImageLoader with SSL trust all")

        try {
            // Tạo TrustManager chấp nhận tất cả certificates
            val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {
                    Log.d("TrueCallerApp", "Client certificate check bypassed")
                }
                override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {
                    Log.d("TrueCallerApp", "Server certificate check bypassed")
                }
                override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
            })

            // Tạo SSLContext với TrustManager
            val sslContext = SSLContext.getInstance("TLS")
            sslContext.init(null, trustAllCerts, java.security.SecureRandom())

            // Tạo OkHttpClient với SSL trust all và retry logic
            val okHttpClient = OkHttpClient.Builder()
                .sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
                .hostnameVerifier { hostname, _ ->
                    // Log hostname để debug
                    Log.d("ImageLoader", "Hostname verification for: $hostname")
                    // Trust tất cả hostnames cho development
                    true
                }
                .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                // Connection pooling cho nhiều requests cùng lúc
                .connectionPool(okhttp3.ConnectionPool(5, 5, java.util.concurrent.TimeUnit.MINUTES))
                // Dispatcher với max requests cao hơn
                .dispatcher(okhttp3.Dispatcher().apply {
                    maxRequests = 64
                    maxRequestsPerHost = 32
                })
                .build()

            Log.d("TrueCallerApp", "SSL trust all OkHttpClient created successfully")
            Log.d("TrueCallerApp", "OkHttpClient hash: ${okHttpClient.hashCode()}")

            val imageLoader = ImageLoader.Builder(context)
                .crossfade(true)
                // Tắt cache để test SSL mỗi lần
                .memoryCache(null)
                .diskCache(null)
                .components {
                    add(
                        OkHttpNetworkFetcherFactory(
                            callFactory = { okHttpClient }
                        )
                    )
                    Log.d("TrueCallerApp", "Added OkHttpNetworkFetcherFactory with custom OkHttpClient")
                }
                .build()

            Log.d("TrueCallerApp", "ImageLoader created successfully with custom network fetcher")
            return imageLoader

        } catch (e: Exception) {
            Log.e("TrueCallerApp", "Error creating SSL ImageLoader, using default", e)
            // Fallback nếu có lỗi SSL configuration
            return ImageLoader.Builder(context)
                .crossfade(true)
                .build()
        }
    }

}