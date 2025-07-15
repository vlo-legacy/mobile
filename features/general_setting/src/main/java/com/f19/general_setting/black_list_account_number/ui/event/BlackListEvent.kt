package com.f19.general_setting.black_list_account_number.ui.event

import androidx.navigation.NavController
import com.f19.general_setting.add_black_list_account_number.ui.event.AddBlackListEvent

sealed class BlackListEvent {
    data class OnEditClick(val id: String,val bankCode: String,val accountName: String,val accountNumber: String, val navController: NavController) : BlackListEvent()
    object Refresh : BlackListEvent()
    object LoadMore : BlackListEvent()
    data class AddBlackList(val navController: NavController): BlackListEvent()
    data class DeleteAccount(val id: String ) : BlackListEvent()
    data class DetailAccount(val navController: NavController) : BlackListEvent()
}