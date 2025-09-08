package com.f19.search_hotline_detail.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.model.response.HotlineInfo
import com.f19.model.response.PhoneNumberInfo
import com.f19.model.response.SearchHotlineDomainEntity
import com.f19.search_bank_account_detail.ui.view.SearchBankAccountDetailScreen
import com.f19.search_bank_account_detail.ui.viewmodel.SearchBankAccountDetailScreenViewModel
import com.f19.search_hotline_detail.ui.view.SearchHotlineDetailScreen
import com.f19.search_hotline_detail.ui.viewmodel.SearchHotlineDetailViewModel

@Composable
fun SearchHotlineDetailRouter(
    navController: NavController,
    viewModel: SearchHotlineDetailViewModel = hiltViewModel(),
    snackbarViewModel: AppSnackbarViewModel,
) {
    val hotlineInfo = navController.previousBackStackEntry?.savedStateHandle?.get<SearchHotlineDomainEntity.HotlineInfoDomainEntity>("hotlineInfo")

    
    SearchHotlineDetailScreen(
        navController = navController,
        viewModel = viewModel,
        hotlineInfo=hotlineInfo
    )
} 