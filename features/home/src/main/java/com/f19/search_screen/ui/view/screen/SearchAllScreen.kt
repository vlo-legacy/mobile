package com.f19.search_screen.ui.view.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.f19.search_screen.ui.view.component.ContactCard

data class ContactItem(
    val name: String,
    val phoneNumber: String,
    val avatarText: String
)

@Composable
fun SearchAllScreen(

) {
    val contacts = listOf(
        ContactItem("Bạn thân 1", "0911234567", "B"),
        ContactItem("Bạn thân 2", "0911234567", "B"),
        ContactItem("Bạn thân 3", "0911234567", "B"),
        ContactItem("Bạn thân 4", "0911234567", "B"),
        ContactItem("Bạn thân 5", "0911234567", "B"),
        ContactItem("Bạn thân 6", "0911234567", "B"),
        ContactItem("Bạn thân 7", "0911234567", "B"),
        ContactItem("Bạn thân 8", "0911234567", "B"),
    )

//    Box {
//        LazyColumn(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(vertical = 8.dp),
//            verticalArrangement = Arrangement.spacedBy(8.dp)
//        ) {
//            items(contacts) { contact ->
//                ContactCard(contact = contact)
//            }
//        }
//    }
}