package com.f19.general_setting.terms_of_service.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.general_setting.terms_of_service.ui.view.TermsOfServiceScreen

@Composable
fun TermsOfServiceRouter(
    navController: NavController,
) {
    TermsOfServiceScreen(
        navController = navController,
        viewModel = hiltViewModel()
    )
} 