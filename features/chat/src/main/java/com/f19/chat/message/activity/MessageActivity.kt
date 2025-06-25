package com.f19.chat.message.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.f19.chat.message.view.MessageScreen
import com.f19.chat.message.viewmodel.MessageViewModel
import com.f19.designsystem.theme.TrueCallerAppTheme
import androidx.hilt.navigation.compose.hiltViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MessageActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TrueCallerAppTheme {
                val navController = rememberNavController()
                val viewModel: MessageViewModel = hiltViewModel() // Sử dụng hiltViewModel trong Compose
                MessageNavHost(navController = navController, viewModel = viewModel, threadId = intent.getStringExtra("threadId") ?: "")
            }
        }
    }
}

@Composable
fun MessageNavHost(navController: NavHostController, viewModel: MessageViewModel, threadId: String) {
    NavHost(navController, startDestination = "message/{threadId}") {
        composable(
            route = "message/{threadId}",
            arguments = listOf(navArgument("threadId") { type = NavType.StringType })
        ) { backStackEntry ->
            val threadIdArg = backStackEntry.arguments?.getString("threadId") ?: threadId
            MessageScreen(navController, threadIdArg, viewModel)
        }
    }
}