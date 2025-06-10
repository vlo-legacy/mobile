package com.f19.home_container.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.home_container.ui.view.HomeContainerScreen
import com.f19.home_container.ui.viewmodel.HomeContainerViewModel

@Composable
fun HomeContainerRouter(
    navController: NavController,
    viewModel: HomeContainerViewModel = hiltViewModel(),
) {
    HomeContainerScreen(
        viewModel = viewModel,
        navController = navController
    )
}