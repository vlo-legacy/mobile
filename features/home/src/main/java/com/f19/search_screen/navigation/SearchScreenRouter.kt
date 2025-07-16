package com.f19.search_screen.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.search_screen.ui.view.SearchScreen
import com.f19.search_screen.ui.viewmodel.SearchScreenViewModel

@Composable
fun SearchScreenRouter(
    navController: NavController,
    viewModel: SearchScreenViewModel = hiltViewModel(),
) {
    SearchScreen(
        viewModel = viewModel,
        navController = navController
    )
}