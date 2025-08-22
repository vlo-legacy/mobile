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
//    onValueChange: (String) -> Unit,
    rightIconResId: Int,
    getDropdownData: suspend () -> List<String>, // API lấy data
    onDropdownSelect: (String) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    // Dropdown states
    var expanded by remember { mutableStateOf(false) }
    var dropdownData by remember { mutableStateOf<List<String>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var anchorWidth by remember { mutableStateOf(0) }
    var anchorPosition by remember { mutableStateOf(0) }

    // Lấy data khi mở dropdown
    LaunchedEffect(expanded) {
        if (expanded) {
            loading = true
            error = null
            try {
                dropdownData = getDropdownData()
            } catch (e: Exception) {
                error = "Lỗi tải dữ liệu"
            }
            loading = false
        }
    }

    // Layout input với DropdownMenu thông thường để tránh xung đột focus
    Box {
        // Input field container với anchor cho dropdown
        Box(
            modifier = Modifier
                .padding(start = 20.dp, end = 20.dp)
                .fillMaxWidth()
                .background(Color(0x40ADA4A4), RoundedCornerShape(100.dp))
                .border(
                    width = 1.dp,
                    color = if (isFocused) Color(0xFF24A85D) else Color.Transparent,
                    shape = RoundedCornerShape(100.dp)
                )
                .onGloballyPositioned { coordinates ->
                    anchorWidth = coordinates.size.width
                }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .weight(1f)
                        .background(Color.Transparent)
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .focusRequester(focusRequester)
                        .onFocusChanged { focusState ->
                            isFocused = focusState.isFocused
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { expanded = !expanded },
                    textStyle = TextStyle(
                        fontFamily = fzPoppins, fontSize = 16.sp, color = Color.Black
                    ),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (value.isEmpty()) {
                                Text(
                                    text = hint,
                                    style = TextStyle(
                                        fontSize = 16.sp,
                                        lineHeight = 24.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(400),
                                        color = Color(0xFF333333)
                                    )
                                )
                            }
                            innerTextField()
                        }
                    }
                )
                // ICON bên phải
                Icon(
                    painter = painterResource(id = rightIconResId),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(start = 8.dp, end = 12.dp)
                        .width(11.dp).height(5.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { expanded = !expanded },
                    tint = Color(0xFF333333)
                )
            }
        }

        // Anchor point cho dropdown menu
        Box(
            modifier = Modifier
                .padding(start = 20.dp, end = 20.dp)
                .fillMaxWidth()
        ) {
            // DropdownMenu với positioning chính xác
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .width(with(LocalDensity.current) { anchorWidth.toDp() })
            ) {
                when {
                    loading -> {
                        DropdownMenuItem(text = { Text("Đang tải...") }, onClick = {})
                    }
                    error != null -> {
                        DropdownMenuItem(text = { Text(error ?: "Lỗi") }, onClick = {})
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