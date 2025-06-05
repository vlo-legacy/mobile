package com.f19.contacts.ui.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.f19.contacts.ui.viewmodel.ContactsScreenViewModel
//import coil.ImageLoader
import com.f19.phone.ui.viewmodel.PhoneScreenViewModel

@Composable
fun ContactsScreen(
    navController: NavController,
    viewModel: ContactsScreenViewModel
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "Phone Screen")
    }
}
