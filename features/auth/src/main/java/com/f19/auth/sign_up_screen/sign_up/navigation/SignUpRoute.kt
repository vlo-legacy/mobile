package com.f19.auth.sign_up_screen.sign_up.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.auth.sign_up_screen.sign_up.ui.SignUpScreen
import com.f19.auth.sign_up_screen.sign_up.ui.viewmodel.SignUpViewModel

@Composable
fun SignUpRoute(
    navController: NavController,
    viewModel: SignUpViewModel = hiltViewModel(),
) {
    SignUpScreen(
        viewModel = viewModel,
        navController= navController
    )

}