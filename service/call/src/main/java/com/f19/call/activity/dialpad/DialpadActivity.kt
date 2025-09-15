package com.f19.call.activity.dialpad

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.PersistableBundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.net.toUri
import kotlinx.coroutines.runBlocking
import com.f19.common.constants.Destination
import com.f19.designsystem.theme.TrueCallerAppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue

@AndroidEntryPoint
class DialpadActivity : ComponentActivity() {

    private val dialpadScreenViewModel: DialpadScreenViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Kiểm tra token trước khi render UI
        checkTokenAndNavigate()
    }

    private fun checkDialIntent(): Boolean {
        return if ((intent.action == Intent.ACTION_DIAL || intent.action == Intent.ACTION_VIEW) 
            && intent.data != null && intent.dataString?.contains("tel:") == true) {
            val number = Uri.decode(intent.dataString).substringAfter("tel:")
            dialpadScreenViewModel.setPhoneNumber(number)
            true
        } else {
            false
        }
    }

    private fun checkTokenAndNavigate() {
        runBlocking {
            // Kiểm tra token đồng bộ
            val hasToken = dialpadScreenViewModel.checkTokenSync()
            
            if (!hasToken) {
                // Nếu không có token, điều hướng đến CheckPhoneScreen
                navigateToCheckPhone()
            } else {
                // Nếu có token, hiển thị UI bình thường
                showDialpadUI()
            }
        }
    }

    private fun showDialpadUI() {
        setContent {
            TrueCallerAppTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    DialpadScreen(
                        viewModel = dialpadScreenViewModel,
                        onBackToHome = { navigateToHome() },
                        onViewProfile = { phoneNumber, contactId ->
                            navigateViewProfile(phoneNumber, contactId)
                        }
                    )
                }
            }
        }
        
        // Kiểm tra intent để lấy số điện thoại từ app khác
        checkDialIntent()
    }

    private fun navigateToCheckPhone() {
        val intent = Intent(this, Class.forName("com.f19.truecaller.MainActivity"))
        startActivity(intent)
        finish()
    }

    private fun navigateToHome() {
        val intent = Intent(this, Class.forName("com.f19.truecaller.MainActivity"))
        startActivity(intent)
        finish()
    }

    private fun navigateViewProfile(phoneNumber: String,contactId: String){
        val deepLinkUri = "vlo_app://${Destination.ViewProfile.path}/${phoneNumber}/${contactId}/${true}"
        val intent = Intent(Intent.ACTION_VIEW, deepLinkUri.toUri())
        intent.setPackage(packageName)
        startActivity(intent)
    }

}