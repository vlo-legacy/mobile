package com.f19.search_profile_detail.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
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