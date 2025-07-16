package com.f19.home_container.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.util.Log
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import kotlinx.coroutines.tasks.await
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UpdateManager @Inject constructor(
    private val context: Context
) {
    private val remoteConfig = FirebaseRemoteConfig.getInstance()

    data class UpdateInfo(
        val androidVersion: String,
        val iosVersion: String,
        val updateRequired: Boolean,
        val updateMessage: String,
        val updateUrlAndroid: String,
        val updateUrlIos: String
    )

    init {
        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = 0 // Cho development, có thể tăng lên 3600 cho production
        }
        remoteConfig.setConfigSettingsAsync(configSettings)
    }

    suspend fun checkForUpdate(): UpdateInfo? {
        return try {
            // Fetch và activate remote config
            remoteConfig.fetchAndActivate().await()
            
            val updateInfoJson = remoteConfig.getString("app_update_info")
            Log.d("UpdateManager", "Remote config JSON: $updateInfoJson")
            
            if (updateInfoJson.isEmpty()) {
                Log.d("UpdateManager", "No update info found in remote config")
                return null
            }

            val jsonObject = JSONObject(updateInfoJson)
            
            val updateInfo = UpdateInfo(
                androidVersion = jsonObject.optString("android_version", "1.0.0"),
                iosVersion = jsonObject.optString("ios_version", "1.0.0"),
                updateRequired = jsonObject.optBoolean("update_required", false),
                updateMessage = jsonObject.optString("update_message", ""),
                updateUrlAndroid = jsonObject.optString("update_url_android", ""),
                updateUrlIos = jsonObject.optString("update_url_ios", "")
            )
            
            Log.d("UpdateManager", "Parsed update info: $updateInfo")
            updateInfo
        } catch (e: Exception) {
            Log.e("UpdateManager", "Error checking for update: ${e.message}", e)
            null
        }
    }

    fun getCurrentAppVersion(): String {
        return try {
            val packageManager = context.packageManager
            val packageName = context.packageName
            val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(packageName, 0)
            }
            packageInfo.versionName ?: "1.0.0"
        } catch (e: Exception) {
            Log.e("UpdateManager", "Error getting app version: ${e.message}")
            "1.0.0"
        }
    }

    fun isVersionNewer(latest: String, current: String): Boolean {
        return try {
            if (latest.isEmpty() || current.isEmpty()) return false

            val latestParts = latest.split('.').map { part -> part.split('-')[0] }.toMutableList()
            val currentParts = current.split('.').map { part -> part.split('-')[0] }.toMutableList()

            // Chuẩn hóa về 3 phần (major.minor.patch)
            while (latestParts.size < 3) latestParts.add("0")
            while (currentParts.size < 3) currentParts.add("0")
            while (latestParts.size > currentParts.size) currentParts.add("0")
            while (currentParts.size > latestParts.size) latestParts.add("0")

            // So sánh từng phần
            val latestNumbers = latestParts.map { it.toIntOrNull() ?: 0 }
            val currentNumbers = currentParts.map { it.toIntOrNull() ?: 0 }

            for (i in latestNumbers.indices) {
                when {
                    latestNumbers[i] > currentNumbers[i] -> {
                        Log.d("UpdateManager", "Version $latest is newer than $current")
                        return true
                    }
                    latestNumbers[i] < currentNumbers[i] -> {
                        Log.d("UpdateManager", "Version $latest is older than $current")
                        return false
                    }
                }
            }
            Log.d("UpdateManager", "Version $latest is same as $current")
            false
        } catch (e: Exception) {
            Log.e("UpdateManager", "Error comparing versions: ${e.message}")
            false
        }
    }

    fun launchUpdateUrl(url: String) {
        try {
            if (url.isEmpty()) {
                Log.w("UpdateManager", "Update URL is empty")
                return
            }
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            Log.d("UpdateManager", "Launched update URL: $url")
        } catch (e: Exception) {
            Log.e("UpdateManager", "Error launching update URL: ${e.message}")
        }
    }
} 