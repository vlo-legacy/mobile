package com.f19.policy.ui.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.f19.policy.ui.viewmodel.PolicyScreenViewModel

@Composable
fun PolicyScreen(
    navController: NavController,
    viewModel: PolicyScreenViewModel
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "Phone Screen")
    }
}
