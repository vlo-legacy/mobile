package com.f19.common.constants

sealed class NavRoute(val route: String) {
    data object AuthRoute : NavRoute("auth_route")
    data object HomeRoute : NavRoute("home")
//    data object SettingRoute : NavRoute("setting")
//    data object DetailRoute : NavRoute("detail")
}