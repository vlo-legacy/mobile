package com.f19.call_log_all.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.call_log_all.ui.view.CallLogAllScreen
import com.f19.call_log_all.ui.viewmodel.CallLogAllScreenViewModel

@Composable
fun CallLogAllRouter(
    navController: NavController,
    phoneNumber: String = "",
    viewModel: CallLogAllScreenViewModel = hiltViewModel(),
) {
    CallLogAllScreen(
        viewModel = viewModel,
        navController = navController,
        phoneNumber = phoneNumber,
    )
}