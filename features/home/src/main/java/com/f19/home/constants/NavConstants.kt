package com.f19.home.constants

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import com.f19.common.constants.Destination
import com.f19.l10n.R
import com.f19.resource.R as AppImages

enum class AppDestinations(
    @StringRes val label: Int,
    val icon: Int,
    val route: String,
) {
    PHONE(R.string.phone, AppImages.drawable.call, Destination.Phone.path),
    MESSAGE(R.string.message, AppImages.drawable.chat, Destination.Message.path),
    CONTACTS(R.string.contacts, AppImages.drawable.contacts, Destination.Contacts.path),
    ACCOUNT(R.string.account, AppImages.drawable.user, Destination.Account.path),
    SETTING(R.string.setting, AppImages.drawable.setting, Destination.Setting.path),
}