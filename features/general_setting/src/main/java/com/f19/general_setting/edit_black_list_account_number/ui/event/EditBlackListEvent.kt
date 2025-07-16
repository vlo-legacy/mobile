package com.f19.general_setting.edit_black_list_account_number.ui.event

sealed class EditBlackListEvent {
    data class UpdateAccountName(val name: String) : EditBlackListEvent()
    data class UpdateAccountNumber(val number: String) : EditBlackListEvent()
    data class SelectBank(val bankCode: String) : EditBlackListEvent()
    data class UpdateDate(val date: String) : EditBlackListEvent()
    data class UpdateTime(val time: String) : EditBlackListEvent()
    data class Submit(val id: String) : EditBlackListEvent()
}