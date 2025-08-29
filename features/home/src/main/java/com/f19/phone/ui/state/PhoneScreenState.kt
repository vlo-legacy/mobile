package com.f19.phone.ui.state

import com.f19.call.model.BlockedNumber
import com.f19.call.model.CallLogItem
import com.f19.call.model.RecentCall
import com.f19.call.model.contacts.Contact
import com.f19.model.ContactLocal
import com.f19.model.SIMInfo
import com.f19.model.response.BlockedContactToDB

enum class Seg { ALL, BLOCKED, FAVORITE }

data class PhoneScreenState(
    val blockSuccess: Boolean = false,
    val unblockSuccess: Boolean = false,
    val isLoading: Boolean = false,
    var allLogs: List<CallLogItem> =  arrayListOf(),
    var searchQuery: String = "",
    var selectedSegment: Seg = Seg.ALL,
    var recentCalls : List<RecentCall> =  arrayListOf(),
    var recentCallsToBlock : List<RecentCall> =  arrayListOf(),
    var favoriteCalls : List<ContactLocal> =  arrayListOf(),
    var selectBlockedNumber : BlockedContactToDB?=null,
//    var blockContacts : List<BlockedNumber> =  arrayListOf(),
    var blockContactsVlo : List<BlockedContactToDB> =  arrayListOf(),
    val simAccounts: List<SIMInfo> = emptyList(),
//    val showSelectSim: Boolean? = false,
    val phoneNumber: String = "",
    // Profile loading states
    val profileLoadingStates: Map<String, ProfileLoadingState> = emptyMap(),
    val showCallUiHandle: Boolean = false,
    val showSetDefaultSim: Boolean = false,
    val simCount: Int = 0,
)

/**
 * Enum để định nghĩa trạng thái loading của profile
 */
enum class ProfileLoadingState {
    IDLE,       // Chưa load
    LOADING,    // Đang load
    SUCCESS,    // Load thành công
    ERROR,      // Có lỗi
    TIMEOUT     // Timeout
}