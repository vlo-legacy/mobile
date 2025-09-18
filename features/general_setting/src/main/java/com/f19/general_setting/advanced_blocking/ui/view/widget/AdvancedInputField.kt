package com.f19.general_setting.advanced_blocking.ui.view.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvanceInputField(
    hint: String,
    value: String,
    rightIconResId: Int,
    getDropdownData: () -> List<String>,
    onDropdownSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var dropdownData by remember { mutableStateOf<List<String>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }

    LaunchedEffect(expanded) {
        if (expanded) {
            loading = true
            try {
                dropdownData = getDropdownData()
            } catch (e: Exception) {
                // handle error
            }
            loading = false
        }
    }

    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x40ADA4A4), RoundedCornerShape(100.dp))
                    .border(
                        width = 1.dp,
                        color = if (expanded) Color(0xFF24A85D) else Color.Transparent,
                        shape = RoundedCornerShape(100.dp)
                    )
                    .menuAnchor()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = if (value.isEmpty()) hint else value,
                            style = TextStyle(
                                fontSize = 16.sp,
                                fontFamily = fzPoppins,
                                color = if (value.isEmpty()) Color(0xFF333333) else Color.Black
                            )
                        )
                    }

                    Icon(
                        painter = painterResource(id = rightIconResId),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(start = 8.dp, end = 12.dp)
                            .size(11.dp, 5.dp),
                        tint = Color(0xFF333333)
                    )
                }
            }

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                when {
                    loading -> {
                        DropdownMenuItem(text = { Text("Đang tải...") }, onClick = {})
                    }
                    dropdownData.isEmpty() -> {
                        DropdownMenuItem(text = { Text("Không có dữ liệu") }, onClick = {})
                    }
                    else -> {
                        dropdownData.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item) },
                                onClick = {
                                    onDropdownSelect(item)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}