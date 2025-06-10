package com.f19.home_container

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController

@Composable
fun HomeContainerRouter(
    navController: NavController,
) {
    HomeContainerScreen(
        navController = navController
    )
}