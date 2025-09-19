package com.f19.designsystem.components.connectivity

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay

enum class NetworkStatus { Online, Offline , Unknown}

private fun ConnectivityManager.isValidated(network: Network?): Boolean {
    val caps = getNetworkCapabilities(network) ?: return false
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    } else {
        // Fallback cũ: chỉ kiểm tra có INTERNET
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}

@Composable
fun rememberNetworkStatus(): State<NetworkStatus> {
    val context = LocalContext.current
    val cm = remember { context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager }
    
    return produceState(
        initialValue = NetworkStatus.Unknown // Bắt đầu với Offline để tránh hiển thị snackbar ngay
    ) {
        // Đợi một chút để app khởi động hoàn toàn
        delay(1000)
        
        // Sau đó mới kiểm tra trạng thái thực tế
        value = if (cm.isValidated(cm.activeNetwork)) NetworkStatus.Online else NetworkStatus.Offline
        
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                if (cm.isValidated(network)) value = NetworkStatus.Online
            }
            
            override fun onLost(network: Network) { 
                value = NetworkStatus.Offline 
            }
            
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                value = if (cm.isValidated(network)) NetworkStatus.Online else NetworkStatus.Offline
            }
        }
        
        cm.registerDefaultNetworkCallback(callback)
        awaitDispose { cm.unregisterNetworkCallback(callback) }
    }
}
