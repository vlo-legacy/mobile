package com.f19.designsystem.components.sheet

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.designsystem.constants.AppConstants.BackEndProfileAvaUrl
import com.f19.resource.R
import fzPoppins
import kotlin.collections.forEach

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> CountrySheetContent(
    selectedItem: T?,
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    searchResults: List<T>,
    suggestions: List<T>,
    allItems: List<T>,
    sheetHeight: Dp,
    modifier: Modifier = Modifier,
    @DrawableRes closeIcon: Int = R.drawable.ic_close,
    placeholder: String = "Search…",
    sections: List<SectionInfo<T>> = listOf(
        SectionInfo(title = null) { searchResults },
        SectionInfo(title = null) { suggestions },
        SectionInfo(title = null) { allItems },
    ),
    itemContent: @Composable (item: T, isSelected: Boolean, onClick: (T)->Unit) -> Unit,
    onItemSelected: (T) -> Unit,
    onClose: () -> Unit,
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(sheetHeight)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        // Close button
        Icon(
            painter = painterResource(closeIcon),
            contentDescription = null,
            modifier = Modifier
                .size(24.dp)
                .align(Alignment.End)
                .clickable { onClose() }
        )
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { onSearchQueryChanged(it) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            placeholder = { Text("Tìm kiếm mã quốc gia", color = Color(0xFF8E8E93)) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChanged("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Xóa")
                    }
                }
            },

            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF595959))
            },
            singleLine = true,
            shape = RoundedCornerShape(100.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                cursorColor = Color.Black,
                focusedTextColor = Color.Black,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent
            )
        )
        Spacer(Modifier.height(24.dp))

        // Sections
        sections.forEach { section ->
            val items = section.items() // gọi lambda để lấy list: searchResults(), ...
            if (items.isEmpty()) return@forEach

            section.title?.let { title ->
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column {
                    items.forEach { item ->
                        val isSelected = item == selectedItem
                        itemContent(item, isSelected) {
                            onItemSelected(it)
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

data class SectionInfo<T>(
    val title: String?,
    val items: () -> List<T>
)
