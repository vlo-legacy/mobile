package com.f19.policy.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.policy.ui.view.PolicyScreen
import com.f19.policy.ui.viewmodel.PolicyScreenViewModel

@Composable
fun PolicyRouter(
    navController: NavController,
    viewModel: PolicyScreenViewModel = hiltViewModel(),
) {
    PolicyScreen(
        viewModel = viewModel,
        navController = navController
    )
}