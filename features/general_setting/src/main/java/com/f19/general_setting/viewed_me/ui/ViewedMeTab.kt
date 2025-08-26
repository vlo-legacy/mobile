package com.f19.general_setting.viewed_me.ui

import androidx.annotation.StringRes
import com.f19.l10n.R as L10nR

enum class ViewedMeTab(@StringRes val tabNameStringRes: Int) {
    VIEWED(L10nR.string.vm_watched_me),
    SEARCHED(L10nR.string.vm_searched_for_me)
}