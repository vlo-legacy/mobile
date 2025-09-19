package com.f19.home_container

import androidx.annotation.StringRes
import com.f19.common.constants.Destination
import com.f19.l10n.R
import com.f19.resource.R as AppImages

enum class HomeContainerDestinations(
    @StringRes val label: Int,
    val icon: Int,
    val route: Destination,
) {
    PHONE(R.string.phone, AppImages.drawable.call2, Destination.Phone),
    CONVERSATION(R.string.message, AppImages.drawable.chat, Destination.Conversation),
    CONTACTS(R.string.contacts, AppImages.drawable.contacts, Destination.Contacts),
    TOOLS(R.string.tools, AppImages.drawable.ic_bottom_nav_tools, Destination.ListBacklistBankAccountScreen),
    SETTING(R.string.setting, AppImages.drawable.setting2, Destination.GeneralSetting),
}