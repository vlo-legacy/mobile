package com.f19.home.home_screen.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.f19.home.home_screen.ui.HomeScreen

@Composable
fun HomeRouter(
    navController: NavController,
//    viewModel: LoginOtpViewModel = hiltViewModel(),
) {
    HomeScreen(
//        viewModel = viewModel, // Truyền viewModel vào LoginOtpScreen
//        onLoginWithPassword = {
//            navController.navigate(Destination.LoginPassword.path) // Điều hướng đến màn hình LoginPassword
//        },
//        onLoginWithOTP = {
//            navController.navigate(Destination.OtpCheck.path) // Điều hướng đến màn hình OtpCheck
//        }
    )
}