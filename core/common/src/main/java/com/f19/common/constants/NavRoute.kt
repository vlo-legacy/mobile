package com.f19.common.constants

sealed class NavRoute(val route: String) {
    data object AuthRoute : NavRoute("auth_route")
    data object HomeRoute : NavRoute("home_route")
//    data object SettingRoute : NavRoute("setting")
    data object GeneralSetting : NavRoute("general_setting_route")
    data object Message : NavRoute("message")
    data object Message2 : NavRoute("message2")
}