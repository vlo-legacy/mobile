package com.f19.common.constants

import androidx.annotation.DrawableRes
import kotlinx.serialization.Serializable

data class BottomNavItem(
    @DrawableRes val iconResId: Int,
    @DrawableRes val iconResIdSelected: Int,
    val screen: BottomNavScreen,
    val label: String
)

sealed class BottomNavScreen

@Serializable
data object AuthGraph: BottomNavScreen()
@Serializable
data object CallGraph: BottomNavScreen()
@Serializable
data object ChatGraph: BottomNavScreen()
@Serializable
data object ProfileGraph: BottomNavScreen()
