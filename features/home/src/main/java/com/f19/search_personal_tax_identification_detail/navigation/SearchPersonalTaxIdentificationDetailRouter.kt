package com.f19.search_personal_tax_identification_detail.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.model.response.BankAccountInfo
import com.f19.model.response.TaxInfo
import com.f19.search_bank_account_detail.ui.view.SearchBankAccountDetailScreen
import com.f19.search_bank_account_detail.ui.viewmodel.SearchBankAccountDetailScreenViewModel
import com.f19.search_personal_tax_identification_detail.ui.view.SearchPersonalTaxIdentificationDetailScreen
import com.f19.search_personal_tax_identification_detail.ui.viewmodel.SearchPersonalTaxIdentificationDetailViewModel

@Composable
fun SearchPersonalTaxIdentificationDetailRouter(
    navController: NavController,
    viewModel: SearchPersonalTaxIdentificationDetailViewModel = hiltViewModel(),
    snackbarViewModel: AppSnackbarViewModel,
) {
    val taxPersonalInfo = navController.previousBackStackEntry?.savedStateHandle?.get<TaxInfo>("taxPersonalInfo")
    SearchPersonalTaxIdentificationDetailScreen(
        navController = navController,
        viewModel = viewModel,
        taxPersonalInfo = taxPersonalInfo,
        snackbarViewModel = snackbarViewModel
    )
} 