package com.f19.view_profile.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.account.ui.view.AccountScreen
import com.f19.account.ui.viewmodel.AccountScreenViewModel
import com.f19.view_profile.ui.view.ViewProfileScreen
import com.f19.view_profile.ui.viewmodel.ViewProfileScreenViewModel

@Composable
fun ViewProfileRouter(
    navController: NavController,
    viewModel: ViewProfileScreenViewModel = hiltViewModel(),
) {
    ViewProfileScreen(
        viewModel = viewModel,
        navController = navController
    )
}