package com.f19.general_setting.advanced_blocking.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.general_setting.advanced_blocking.ui.view.AdvancedBlockingScreen

@Composable
fun AdvancedBlockingRouter(
    navController: NavController,
    page: String,
) {
    AdvancedBlockingScreen(
        navController = navController,
        page = page,
        viewModel = hiltViewModel(),
    )
}