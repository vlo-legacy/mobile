package com.f19.profile.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.profile.ui.ProfileScreen
import com.f19.profile.ui.viewmodel.ProfileViewModel

@Composable
fun ProfileRoute(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    ProfileScreen(
        viewModel = viewModel,
    )

}