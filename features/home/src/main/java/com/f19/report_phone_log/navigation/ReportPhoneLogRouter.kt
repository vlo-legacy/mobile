package com.f19.report_phone_log.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.report_phone_log.ui.view.ReportPhoneLogScreen
import com.f19.report_phone_log.ui.viewmodel.ReportPhoneLogScreenViewModel

@Composable
fun ReportPhoneLogRouter(
    navController: NavController,
    viewModel: ReportPhoneLogScreenViewModel = hiltViewModel(),
    snackbarViewModel: AppSnackbarViewModel,
    phoneNumber: String
) {
    ReportPhoneLogScreen(
        navController = navController,
        viewModel = viewModel,
        phoneNumber=phoneNumber
    )
} 