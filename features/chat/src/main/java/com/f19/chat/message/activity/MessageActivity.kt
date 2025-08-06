package com.f19.chat.message.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.compose.rememberNavController
import com.f19.chat.message.navigation.MessageRouter
import com.f19.chat.message.viewmodel.MessageViewModel
import com.f19.common.constants.Destination
import com.f19.designsystem.theme.TrueCallerAppTheme
import androidx.hilt.navigation.compose.hiltViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MessageActivity : ComponentActivity() {

    private lateinit var navController: NavHostController // Lưu NavController để tái sử dụng

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val threadId = getThreadIdFromIntent(intent)
        val phoneNumber = getPhoneNumberFromIntent(intent)
        val isFromDeepLink = isFromDeepLink(intent)
        val isFromNotification = isFromNotification(intent)
        Log.d("MessageActivity", "onCreate: threadId=$threadId, phoneNumber=$phoneNumber, isFromDeepLink=$isFromDeepLink, isFromNotification=$isFromNotification")
        setContent {
            TrueCallerAppTheme {
                navController = rememberNavController()
                val viewModel: MessageViewModel = hiltViewModel()
                
                // Nếu có phoneNumber từ intent, set ngay lập tức
                if (!phoneNumber.isNullOrEmpty()) {
                    viewModel.setPhoneNumberForThread(threadId.toLongOrNull() ?: 0L, phoneNumber)
                }
                
                MessageNavHost(navController = navController, viewModel = viewModel, threadId = threadId, isFromDeepLink = isFromDeepLink, isFromNotification = isFromNotification)
            }
        }
    }
    
    private fun isFromDeepLink(intent: Intent): Boolean {
        val data = intent.data
        return data != null && (data.scheme == "sms" || data.scheme == "smsto" || data.scheme == "tel")
    }
    
    private fun isFromNotification(intent: Intent): Boolean {
        // Kiểm tra xem có phải mở từ notification không
        // Khi mở từ notification, intent sẽ có THREAD_ID extra và có thể có FLAG_ACTIVITY_CLEAR_TOP
        return intent.hasExtra("THREAD_ID") && 
               (intent.flags and Intent.FLAG_ACTIVITY_CLEAR_TOP != 0 || 
                intent.flags and Intent.FLAG_ACTIVITY_SINGLE_TOP != 0)
    }
    
    private fun getPhoneNumberFromIntent(intent: Intent): String? {
        val data = intent.data
        if (data != null) {
            val scheme = data.scheme
            if (scheme == "sms" || scheme == "smsto") {
                return data.schemeSpecificPart
            }
            if (scheme == "tel") {
                return data.schemeSpecificPart
            }
        }
        return null
    }
    
    private fun getThreadIdFromIntent(intent: Intent): String {
        // Thử lấy từ extras trước (cho internal navigation)
        val threadIdFromExtra = intent.getStringExtra("THREAD_ID")
        if (!threadIdFromExtra.isNullOrEmpty()) {
            return threadIdFromExtra
        }
        
        // Thử lấy từ URI data (cho SMS intent từ app khác)
        val data = intent.data
        if (data != null) {
            Log.d("MessageActivity", "Intent data: $data")
            val scheme = data.scheme
            val host = data.host
            val path = data.path
            
            // Xử lý SMS URI: sms:+84123456789 hoặc smsto:+84123456789
            if (scheme == "sms" || scheme == "smsto") {
                val phoneNumber = data.schemeSpecificPart
                if (!phoneNumber.isNullOrEmpty()) {
                    Log.d("MessageActivity", "Phone number from SMS intent: $phoneNumber")
                    // Tạo threadId từ số điện thoại (hoặc tìm threadId hiện có)
                    return createOrGetThreadId(phoneNumber)
                }
            }
            
            // Xử lý tel URI: tel:+84123456789
            if (scheme == "tel") {
                val phoneNumber = data.schemeSpecificPart
                if (!phoneNumber.isNullOrEmpty()) {
                    Log.d("MessageActivity", "Phone number from TEL intent: $phoneNumber")
                    return createOrGetThreadId(phoneNumber)
                }
            }
        }
        
        return ""
    }
    
    private fun createOrGetThreadId(phoneNumber: String): String {
        Log.d("MessageActivity", "Creating/getting threadId for: $phoneNumber")
        
        try {
            // Sử dụng Android's Threads API để lấy hoặc tạo threadId
            val threadId = android.provider.Telephony.Threads.getOrCreateThreadId(this, setOf(phoneNumber))
            Log.d("MessageActivity", "Got threadId: $threadId for phone: $phoneNumber")
            return threadId.toString()
        } catch (e: Exception) {
            Log.e("MessageActivity", "Error getting threadId for $phoneNumber", e)
            // Fallback: tạo threadId từ phoneNumber
            return phoneNumber
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val threadId = getThreadIdFromIntent(intent)
        Log.d("MessageActivity", "onNewIntent: threadId=$threadId")
        if (threadId.isNotEmpty()) {
            // Điều hướng đến MessageScreen với threadId mới
            navController.navigate("message/$threadId") {
                popUpTo(navController.graph.startDestinationId) { inclusive = true }
                launchSingleTop = true
            }
        } else {
            Log.e("MessageActivity", "threadId rỗng, đóng Activity")
            finish()
        }
    }
}

@Composable
fun MessageNavHost(navController: NavHostController, viewModel: MessageViewModel, threadId: String, isFromDeepLink: Boolean, isFromNotification: Boolean) {
    NavHost(navController, startDestination = "entry") {
        composable("entry") {
            if (threadId.isNotEmpty()) {
                navController.navigate("message/$threadId") {
                    popUpTo("entry") { inclusive = true }
                    launchSingleTop = true
                }
            } else {
                Log.e("MessageNavHost", "threadId rỗng, đóng Activity")
                navController.popBackStack()
            }
        }
        composable(
            route = Destination.Message.path,
            arguments = listOf(
                navArgument(Destination.Message.threadId) {
                    type = NavType.StringType
                    nullable = false
                }
            )
        ) { backStackEntry ->
            val threadIdArg = backStackEntry.arguments?.getString(Destination.Message.threadId) ?: ""
            if (threadIdArg.isNotEmpty()) {
                MessageRouter(navController = navController, threadId = threadIdArg, viewModel = viewModel, isFromDeepLink = isFromDeepLink, isFromNotification = isFromNotification)
            } else {
                Log.e("MessageNavHost", "threadId không hợp lệ, quay lại")
                navController.popBackStack()
            }
        }
    }
}