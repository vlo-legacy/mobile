package com.f19.search_bank_account_detail.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.model.response.BankAccountInfo
import com.f19.model.response.SearchBankAccountDomainEntity
import com.f19.search_bank_account_detail.ui.view.SearchBankAccountDetailScreen
import com.f19.search_bank_account_detail.ui.viewmodel.SearchBankAccountDetailScreenViewModel

@Composable
fun SearchBankAccountDetailRouter(
    navController: NavController,
    viewModel: SearchBankAccountDetailScreenViewModel = hiltViewModel(),
    snackbarViewModel: AppSnackbarViewModel,
) {
    val bankAccountInfo = navController.previousBackStackEntry?.savedStateHandle?.get<SearchBankAccountDomainEntity.BankAccountInfoDomainEntity>("bankInfo")

    
    SearchBankAccountDetailScreen(
        navController = navController,
        viewModel = viewModel,
        bankAccountInfo=bankAccountInfo,
    )
} 