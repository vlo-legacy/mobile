package com.f19.general_setting.block_manage.ui.event

sealed class BlockManageEvent {
    object  UpdateSpamList : BlockManageEvent()
    object BlockByGroupClicked : BlockManageEvent()
    object BlockByKeywordClicked : BlockManageEvent()
    object BlockByCountryClicked : BlockManageEvent()
    object BlockBySerialClicked : BlockManageEvent()
    object ManageBlockListClicked : BlockManageEvent()
    data class BlockNonContactsClicked(val enabled: Boolean) : BlockManageEvent()
    data class BlockForeignNumbersClicked(val enabled: Boolean) : BlockManageEvent()
    data class BlockUnknownNumbersClicked(val enabled: Boolean) : BlockManageEvent()
    data class ProtectionLevelChanged(val protectionLevel: String) : BlockManageEvent()
}