package com.f19.home.home_screen.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.home.home_screen.ui.view.HomeScreen
import com.f19.home.home_screen.ui.viewmodel.HomeScreenViewModel

@Composable
fun HomeRouter(
    navController: NavController,
    viewModel: HomeScreenViewModel = hiltViewModel(),
) {
    HomeScreen(
        viewModel = viewModel,
        navController = navController
    )
}