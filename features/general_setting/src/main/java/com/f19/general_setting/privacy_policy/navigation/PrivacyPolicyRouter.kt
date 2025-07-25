package com.f19.general_setting.privacy_policy.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.general_setting.privacy_policy.ui.view.PrivacyPolicyScreen

@Composable
fun PrivacyPolicyRouter(
    navController: NavController,
) {
    PrivacyPolicyScreen(
        navController = navController,
        viewModel = hiltViewModel()
    )
} 