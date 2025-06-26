package com.f19.phone.ui.view.component.favorite_contacts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.f19.call.model.contacts.Contact

@Composable
fun ContactOptionsDialog(
    contact: ItemData,
    onDismiss: () -> Unit,
    onRemove: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(contact.title) },
        text = {
            Column {
                Text("Tin Nhắn")
                Spacer(Modifier.height(8.dp))
                Text("Xem Hồ Sơ")
                Spacer(Modifier.height(8.dp))
                Text("Sắp xếp lại")
                Spacer(Modifier.height(8.dp))
                Text(
                    "Loại bỏ",
                    color = Color.Red,
                    modifier = Modifier.clickable(onClick = onRemove)
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng")
            }
        }
    )
}