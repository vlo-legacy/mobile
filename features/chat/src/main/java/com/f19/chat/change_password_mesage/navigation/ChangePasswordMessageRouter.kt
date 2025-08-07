package com.f19.chat.change_password_mesage.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.change_password_mesage.view.ChangePasswordMessageScreen
import com.f19.chat.change_password_mesage.viewmodel.ChangePasswordMessageViewModel

@Composable
fun ChangePasswordMessageRouter(
    navController: NavController,
    viewModel: ChangePasswordMessageViewModel = hiltViewModel(),
) {
    ChangePasswordMessageScreen(
        navController = navController,
        viewModel = viewModel
    )
} 