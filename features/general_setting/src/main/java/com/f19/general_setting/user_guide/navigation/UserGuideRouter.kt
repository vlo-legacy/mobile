package com.f19.general_setting.user_guide.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.general_setting.user_guide.ui.view.UserGuideScreen

@Composable
fun UserGuideRouter(
    navController: NavController,
) {
    UserGuideScreen(
        navController = navController,
        viewModel = hiltViewModel()
    )
} 