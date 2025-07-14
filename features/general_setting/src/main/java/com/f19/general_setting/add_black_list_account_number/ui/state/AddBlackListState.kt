package com.f19.general_setting.add_black_list_account_number.ui.state

import com.f19.model.response.AccountBlocked
import com.f19.model.response.BankInfo

data class AddBlackListState(
    val accountName: String = "",
    val accountNumber: String = "",
    val bankCode: String = "",
    val date: String = "",
    val time: String = "",
    val isLoading: Boolean = false,
    val isSubmitted: Boolean = false,
    val error: String? = null,
    val banks: List<BankInfo> = emptyList(), // Danh sách ngân hàng
    val selectedBankCode: String? = null,
    val navAction: String? = null,
    val successMessage: String? = null // Thêm để hỗ trợ thông báo thành công,

)