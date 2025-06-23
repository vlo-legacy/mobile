package com.f19.callscreening.activity.call.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp


@Composable
fun Dialpad(onKey: (Char) -> Unit, onClose: () -> Unit) {
    Column {
        Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.padding(8.dp)) {
            listOf('1','2','3').forEach { key ->
                Text(
                    text = key.toString(),
                    modifier = Modifier
                        .size(60.dp)
                        .background(Color.LightGray, CircleShape)
                        .clickable { onKey(key) }
                        .wrapContentSize(Alignment.Center),
                    textAlign = TextAlign.Center
                )
            }
        }
        // TODO: rows for 4-6,7-9,*,0,#
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Close", modifier = Modifier.clickable { onClose() }.align(Alignment.CenterHorizontally))
    }
}