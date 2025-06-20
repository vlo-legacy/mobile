package com.f19.general_setting.block_manage.ui.event

sealed class BlockManageEvent {
    object BlockByGroupClicked : BlockManageEvent()
    object BlockByKeywordClicked : BlockManageEvent()
    object BlockByCountryClicked : BlockManageEvent()
    object BlockBySerialClicked : BlockManageEvent()
    object ManageBlockListClicked : BlockManageEvent()
}