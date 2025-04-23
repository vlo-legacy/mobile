package com.f19.auth.welcome_screen.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.auth.welcome_screen.ui.WelcomeScreen
import com.f19.auth.welcome_screen.ui.viewmodel.WelcomeViewModel

@Composable
fun WelcomeRoute(
    navController: NavController,
    viewModel: WelcomeViewModel = hiltViewModel(),
) {
    WelcomeScreen(
        viewModel = viewModel,
        navController= navController
    )

}