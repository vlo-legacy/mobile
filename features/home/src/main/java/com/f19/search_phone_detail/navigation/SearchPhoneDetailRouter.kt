package com.f19.search_phone_detail.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.model.response.PhoneNumberInfo
import com.f19.model.response.SearchPhoneNumberDomainEntity
import com.f19.model.response.VerifyOtpData
import com.f19.search_phone_detail.ui.view.SearchPhoneDetailScreen
import com.f19.search_phone_detail.ui.viewmodel.SearchPhoneDetailViewModel

@Composable
fun SearchPhoneDetailRouter(
    navController: NavController,
    viewModel: SearchPhoneDetailViewModel = hiltViewModel(),
    snackbarViewModel: AppSnackbarViewModel
) {
    val phoneInfo = navController.previousBackStackEntry?.savedStateHandle?.get<SearchPhoneNumberDomainEntity.PhoneNumberInfoDomainEntity>("phoneInfo")

    
    SearchPhoneDetailScreen(
        navController = navController,
        viewModel = viewModel,
        phoneInfo = phoneInfo
    )
} 