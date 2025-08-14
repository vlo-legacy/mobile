package com.f19.search_phone_detail.ui.view


import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.navigation.NavController
import com.f19.model.response.PhoneNumberInfo
import com.f19.search_bank_account_detail.ui.viewmodel.SearchBankAccountDetailScreenViewModel
import com.f19.search_phone_detail.ui.viewmodel.SearchPhoneDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchPhoneDetailScreen(
    navController: NavController,
    viewModel: SearchPhoneDetailViewModel,
    phoneInfo: PhoneNumberInfo? = null
) {

}