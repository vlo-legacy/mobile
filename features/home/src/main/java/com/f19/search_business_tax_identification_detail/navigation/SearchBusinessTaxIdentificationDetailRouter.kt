package com.f19.search_business_tax_identification_detail.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.model.response.BusinessTaxInfo
import com.f19.model.response.TaxInfo
import com.f19.search_business_tax_identification_detail.ui.view.SearchBusinessTaxIdentificationDetailScreen
import com.f19.search_business_tax_identification_detail.ui.viewmodel.SearchBusinessTaxIdentificationDetailViewModel

@Composable
fun SearchBusinessTaxIdentificationDetailRouter(
    navController: NavController,
    viewModel: SearchBusinessTaxIdentificationDetailViewModel = hiltViewModel(),
    snackbarViewModel: AppSnackbarViewModel,
) {
    val taxBusinessInfo = navController.previousBackStackEntry?.savedStateHandle?.get<BusinessTaxInfo>("taxBusinessInfo")
    SearchBusinessTaxIdentificationDetailScreen(
        navController = navController,
        viewModel = viewModel,
        taxBusinessInfo = taxBusinessInfo,
        snackbarViewModel = snackbarViewModel
    )
} 