package com.f19.auth.sign_up_screen.complete_profile.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.auth.sign_up_screen.complete_profile.ui.CompleteProfileScreen
import com.f19.auth.sign_up_screen.complete_profile.ui.viewmodel.CompleteProfileViewModel

@Composable
fun CompleteProfileRoute(
    navController: NavController,
    viewModel: CompleteProfileViewModel = hiltViewModel(),
) {
    CompleteProfileScreen(
        viewModel = viewModel,
        navController= navController
    )

}