package com.f19.view_profile.ui.view

import android.content.Context
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.LaunchedEffect
import com.f19.designsystem.theme.TrueCallerAppTheme
import com.f19.view_profile.ui.viewmodel.ViewProfileScreenViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue


@AndroidEntryPoint
class ViewProfileActivity : ComponentActivity() {

    companion object {
        private const val EXTRA_PHONE_NUMBER = "EXTRA_PHONE_NUMBER"

        fun start(context: Context, phoneNumber: String) {
            val intent = Intent(context, ViewProfileActivity::class.java).apply {
                putExtra(EXTRA_PHONE_NUMBER, phoneNumber)
            }
            context.startActivity(intent)
        }
    }

    private val viewProfileScreenViewModel: ViewProfileScreenViewModel by viewModels()
    private lateinit var navController: NavHostController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("TaskCheck", "${this::class.java.simpleName} taskId=$taskId")
        val phoneNumber = intent.getStringExtra(EXTRA_PHONE_NUMBER)

        setContent {
            navController = rememberNavController()
            TrueCallerAppTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    ViewProfileScreen(
                        navController = navController,
                        viewModel = viewProfileScreenViewModel,
                        phoneNumber = phoneNumber ?: "",
                        fromDialog = true, // ViewProfileActivity luôn được coi là từ dialog
                        isInActivity = true // Đang chạy trong ViewProfileActivity
                    )
                }
            }
        }
    }
}