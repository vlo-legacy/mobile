package com.f19.truecaller.constants

import androidx.annotation.StringRes
import com.f19.common.constants.Destination
import com.f19.l10n.R

enum class AppDestinations(
    @StringRes val label: Int,
    val icon: Int,
    val route: String,
) {
    PHONE(R.string.phone, com.f19.resource.R.drawable.call, Destination.Phone.path),
    MESSAGE(R.string.message, com.f19.resource.R.drawable.chat, Destination.Message.path),
    CONTACTS(R.string.contacts, com.f19.resource.R.drawable.contacts, Destination.Contacts.path),
    ACCOUNT(R.string.account, com.f19.resource.R.drawable.user, Destination.Account.path),
    SETTING(R.string.setting, com.f19.resource.R.drawable.setting, Destination.Setting.path),
}