package com.f19.contacts.ui.view.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AlphabetSidebar(
    modifier: Modifier = Modifier,
    onLetterSelected: (Char) -> Unit
) {
    val alphabet = listOf('A', 'B', 'C', 'D', 'G', 'H', 'K', 'L', 'M', 'N', 'O', 'P', 'S', 'T', 'V', 'W', 'Đ')

    LazyColumn(
        modifier = modifier
            .width(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items(alphabet.size) { index ->
            val letter = alphabet[index]
            Text(
                text = letter.toString(),
                color = Color.Black,
                fontSize = 12.sp,
                modifier = Modifier
                    .clickable { onLetterSelected(letter) }
            )
        }
    }
}
