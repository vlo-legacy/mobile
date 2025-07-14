package com.f19.general_setting.add_black_list_account_number.ui.event

sealed class AddBlackListEvent {
    data class UpdateAccountName(val name: String) : AddBlackListEvent()
    data class UpdateAccountNumber(val number: String) : AddBlackListEvent()
    data class UpdateBankCode(val code: String) : AddBlackListEvent()
    data class UpdateDate(val date: String) : AddBlackListEvent()
    data class UpdateTime(val time: String) : AddBlackListEvent()
    data class SelectBank(val bankCode: String) : AddBlackListEvent() // Sự kiện chọn ngân hàng
    object Submit : AddBlackListEvent()
}