package com.f19.quotes.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.common.constants.Destination
import com.f19.quotes.ui.view.QuotesScreen
import com.f19.quotes.ui.viewmodel.QuotesViewModel

@Composable
fun QuotesRoute(
    navController: NavController,
    viewModel: QuotesViewModel = hiltViewModel(),
) {
    QuotesScreen(
        viewModel = viewModel,
        onNavigateToDetail = {
            navController.navigate(Destination.QuoteDetail.withArgs(it.author, it.quote)) {
            }
        })

}