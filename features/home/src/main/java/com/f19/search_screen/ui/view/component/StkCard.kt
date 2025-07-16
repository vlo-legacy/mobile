package com.f19.search_screen.ui.view.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Divider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.f19.call.model.contacts.Contact

@Composable
fun StkCard(onDetail: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp).clickable{onDetail()},
    ){
        Column {
            Row(){

            }
            Spacer(modifier = Modifier.weight(1f))
            Divider(
                color = Color(0xFFF6F5F5),
                thickness = 1.dp,
            )
        }
    }
}