package com.f19.search_personal_tax_identification_detail.ui.view


import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.navigation.NavController
import com.f19.model.response.TaxInfo
import com.f19.search_personal_tax_identification_detail.ui.viewmodel.SearchPersonalTaxIdentificationDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchPersonalTaxIdentificationDetailScreen(
    navController: NavController,
    viewModel: SearchPersonalTaxIdentificationDetailViewModel,
    taxPersonalInfo: TaxInfo?
) {

}