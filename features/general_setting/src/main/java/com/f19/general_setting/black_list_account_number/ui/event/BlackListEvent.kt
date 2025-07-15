package com.f19.general_setting.black_list_account_number.ui.event

import androidx.navigation.NavController

sealed class BlackListEvent {
    object Refresh : BlackListEvent()
    object LoadMore : BlackListEvent()
    data class AddBlackList(val navController: NavController): BlackListEvent()
    data class DeleteAccount(val id: String ) : BlackListEvent()
    data class DetailAccount(val navController: NavController) : BlackListEvent()
}