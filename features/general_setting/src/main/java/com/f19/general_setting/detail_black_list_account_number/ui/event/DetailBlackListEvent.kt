package com.f19.general_setting.detail_black_list_account_number.ui.event

import androidx.navigation.NavController

sealed class DetailBlackListEvent {
    data class OnEditClick(val id: String,val bankCode: String,val accountName: String,val accountNumber: String, val navController: NavController) : DetailBlackListEvent()
    object OnReportClick : DetailBlackListEvent()
    object OnWebSearchClick : DetailBlackListEvent()
    object OnShareClick : DetailBlackListEvent()
    object OnBackClick : DetailBlackListEvent()
    data class OnDeleteClick(val id: String, val navController: NavController) : DetailBlackListEvent()
}