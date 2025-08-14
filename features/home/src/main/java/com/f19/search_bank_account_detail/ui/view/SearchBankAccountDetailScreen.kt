package com.f19.search_bank_account_detail.ui.view


import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.navigation.NavController
import com.f19.model.response.BankAccountInfo
import com.f19.search_bank_account_detail.ui.viewmodel.SearchBankAccountDetailScreenViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBankAccountDetailScreen(
    navController: NavController,
    viewModel: SearchBankAccountDetailScreenViewModel,
    bankAccountInfo:BankAccountInfo?
) {

}