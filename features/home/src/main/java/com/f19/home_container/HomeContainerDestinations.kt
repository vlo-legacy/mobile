package com.f19.home_container

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import com.f19.common.constants.Destination
import com.f19.l10n.R
import kotlin.reflect.KClass
import com.f19.resource.R as AppImages

enum class HomeContainerDestinations(
    @StringRes val label: Int,
    val icon: Int,
    val route: String,
) {
    PHONE(R.string.phone, AppImages.drawable.call2, Destination.Phone.path),
    CONVERSATION(R.string.message, AppImages.drawable.chat, Destination.Conversation.path),
    CONTACTS(R.string.contacts, AppImages.drawable.contacts, Destination.Contacts.path),
    SETTING(R.string.setting, AppImages.drawable.setting2, Destination.GeneralSetting.path),
}