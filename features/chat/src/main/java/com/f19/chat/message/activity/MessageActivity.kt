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
        val threadId = intent.getStringExtra("THREAD_ID") ?: ""
        Log.d("MessageActivity", "onCreate: threadId=$threadId")
        setContent {
            TrueCallerAppTheme {
                navController = rememberNavController()
                val viewModel: MessageViewModel = hiltViewModel()
                MessageNavHost(navController = navController, viewModel = viewModel, threadId = threadId)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val threadId = intent.getStringExtra("THREAD_ID") ?: ""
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
fun MessageNavHost(navController: NavHostController, viewModel: MessageViewModel, threadId: String) {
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
                MessageRouter(navController = navController, threadId = threadIdArg, viewModel = viewModel)
            } else {
                Log.e("MessageNavHost", "threadId không hợp lệ, quay lại")
                navController.popBackStack()
            }
        }
    }
}