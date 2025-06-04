package com.f19.phone.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.home.home_screen.ui.view.HomeScreen
import com.f19.home.home_screen.ui.viewmodel.HomeScreenViewModel
import com.f19.phone.ui.view.PhoneScreen
import com.f19.phone.ui.viewmodel.PhoneScreenViewModel

@Composable
fun PhoneRouter(
    navController: NavController,
    viewModel: PhoneScreenViewModel = hiltViewModel(),
) {
    PhoneScreen(
        viewModel = viewModel,
        navController = navController
    )
}