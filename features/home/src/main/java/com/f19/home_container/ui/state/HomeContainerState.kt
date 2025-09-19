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

data class HomeContainerState(
    val isDefaultCallScreening: Boolean = false,
)