package com.f19.home_container.ui.state

import androidx.compose.runtime.Stable
import androidx.navigation.NavHostController
import com.f19.home_container.HomeContainerDestinations
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

//class HomeContainerState {
//    val topLevelDestinations: List<TopLevelDestination> = TopLevelDestination.entries
//}

@Stable
class HomeContainerState(
    val navController: NavHostController,
    coroutineScope: CoroutineScope,
//    networkMonitor: NetworkMonitor,
//    userNewsResourceRepository: UserNewsResourceRepository,
//    timeZoneMonitor: TimeZoneMonitor,
){
    val topLevelDestinations: List<HomeContainerDestinations> = HomeContainerDestinations.entries

//    val topLevelDestinationsWithUnreadResources: StateFlow<Set<HomeContainerDestinations>> =
//        userNewsResourceRepository.observeAllForFollowedTopics()
//            .combine(userNewsResourceRepository.observeAllBookmarked()) { forYouNewsResources, bookmarkedNewsResources ->
//                setOfNotNull(
//                    FOR_YOU.takeIf { forYouNewsResources.any { !it.hasBeenViewed } },
//                    BOOKMARKS.takeIf { bookmarkedNewsResources.any { !it.hasBeenViewed } },
//                )
//            }
//            .stateIn(
//                coroutineScope,
//                SharingStarted.WhileSubscribed(5_000),
//                initialValue = emptySet(),
//            )
}