package com.f19.report_phone.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.report_phone.ui.view.ReportPhoneScreen
import com.f19.report_phone.ui.viewmodel.ReportPhoneViewModel

@Composable
fun ReportPhoneRouter(
    navController: NavController,
    phoneNumber: String,
    viewModel: ReportPhoneViewModel = hiltViewModel(),
) {
    ReportPhoneScreen(
        navController = navController,
        phoneNumber = phoneNumber,
        viewModel = viewModel
    )
} 