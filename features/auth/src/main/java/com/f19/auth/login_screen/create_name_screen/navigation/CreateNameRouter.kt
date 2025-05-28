package com.f19.auth.login_screen.create_name_screen.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.auth.login_screen.create_name_screen.ui.viewmodel.CreateNameViewModel
import com.f19.auth.login_screen.create_name_screen.ui.CreateNameScreen
import com.f19.common.constants.Destination

@Composable
fun CreateNameRouter(
    navController: NavController,
    viewModel: CreateNameViewModel = hiltViewModel()
) {
    // Lấy phoneNumber từ savedStateHandle
    val phoneNumber = navController.previousBackStackEntry?.savedStateHandle?.get<String>("phoneNumber") ?: ""

    CreateNameScreen(
        phoneNumber = phoneNumber,
        onNameUpdated = {
            // Điều hướng sang Home sau khi cập nhật tên thành công
            navController.navigate(Destination.Home.path) {
                popUpTo(Destination.CreateName.path) { inclusive = true }
            }
        },
        viewModel = viewModel,
        navController = navController
    )
}