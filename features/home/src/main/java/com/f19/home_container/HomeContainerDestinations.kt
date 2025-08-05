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
//    ACCOUNT(R.string.account, AppImages.drawable.user, Destination.Account.path),
    SETTING(R.string.setting, AppImages.drawable.setting2, Destination.GeneralSetting.path),
}

//enum class HomeContainerDestinations(
//    val selectedIcon: Int,
//    val unselectedIcon: Int,
//    @StringRes val iconTextId: Int,
//    @StringRes val titleTextId: Int,
////    val route: KClass<*>,
////    val baseRoute: KClass<*> = route,
//) {
//    PHONE(
//        selectedIcon = AppImages.drawable.call,
//        unselectedIcon = AppImages.drawable.call,
//        iconTextId = forYouR.string.feature_foryou_title,
//        titleTextId = R.string.app_name,
////        route = ForYouRoute::class,
////        baseRoute = ForYouBaseRoute::class,
//    ),
//    CONVERSATION(
//        selectedIcon = NiaIcons.Bookmarks,
//        unselectedIcon = NiaIcons.BookmarksBorder,
//        iconTextId = bookmarksR.string.feature_bookmarks_title,
//        titleTextId = bookmarksR.string.feature_bookmarks_title,
//        route = BookmarksRoute::class,
//    ),
//    CONTACTS(
//        selectedIcon = NiaIcons.Grid3x3,
//        unselectedIcon = NiaIcons.Grid3x3,
//        iconTextId = searchR.string.feature_search_interests,
//        titleTextId = searchR.string.feature_search_interests,
//        route = InterestsRoute::class,
//    ),
//    SETTING(
//        selectedIcon = NiaIcons.Grid3x3,
//        unselectedIcon = NiaIcons.Grid3x3,
//        iconTextId = searchR.string.feature_search_interests,
//        titleTextId = searchR.string.feature_search_interests,
//        route = InterestsRoute::class,
//    ),
//}