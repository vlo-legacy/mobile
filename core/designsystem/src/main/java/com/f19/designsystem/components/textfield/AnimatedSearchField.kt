package com.f19.designsystem.components.textfield

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.with
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fzPoppins
import kotlinx.coroutines.delay
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.res.stringResource
import com.f19.resource.R

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AnimatedSearchField(
    searchQuery: String,
    placeholders: List<String> = emptyList(),
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onMenuAction: (SearchMenuAction) -> Unit = {},
    isSearchAll: Boolean,
    simCount: Int = 0,
    hasFilter: Boolean = true
) {
    // Tạo danh sách placeholders từ string resources
    val defaultPlaceholders = listOf(
        stringResource(com.f19.l10n.R.string.animatedSearchField_placeholder_searchPhone),
        stringResource(com.f19.l10n.R.string.animatedSearchField_placeholder_searchTaxId),
        stringResource(com.f19.l10n.R.string.animatedSearchField_placeholder_searchBusinessTaxId),
        stringResource(com.f19.l10n.R.string.animatedSearchField_placeholder_searchMessage),
        stringResource(com.f19.l10n.R.string.animatedSearchField_placeholder_searchBankAccount),
        stringResource(com.f19.l10n.R.string.animatedSearchField_placeholder_searchHotline),
    )
    val finalPlaceholders = if (placeholders.isEmpty()) defaultPlaceholders else placeholders
    
    // state để chọn placeholder
    var currentIdx by remember { mutableStateOf(0) }
    var menuExpanded by remember { mutableStateOf(false) }

    // vòng lặp thay đổi placeholder mỗi 3s
    LaunchedEffect(Unit) {
        while (true) {
            delay(2000)
            currentIdx = (currentIdx + 1).rem(finalPlaceholders.size)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 15.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {},
            readOnly = true,
            singleLine = true,

            modifier = Modifier
                .matchParentSize()
                .clip(shape = RoundedCornerShape(100.dp))
                .background(Color.White),

            placeholder = {
                // AnimatedContent tự động animate khi targetState thay đổi
                AnimatedContent(
                    targetState = finalPlaceholders[currentIdx],
                    transitionSpec = {
                        // trượt vào từ trên, trượt ra xuống
                        slideInVertically { fullHeight -> -fullHeight } + fadeIn() with
                                slideOutVertically { fullHeight -> fullHeight } + fadeOut()
                    }
                ) { text ->
                    Text(
                        text = text,
                        style = TextStyle(
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xFFA1A1A1)
                        )
                    )
                }
            },

            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_search),
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
            },
            trailingIcon = {
                if (hasFilter) {
                    if (isSearchAll)
                        Box {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_filter_icon),
                                contentDescription = stringResource(com.f19.l10n.R.string.animatedSearchField_contentDescription_filter),
                                modifier = Modifier
                                    .size(17.dp)
                                    .clickable { menuExpanded = true }
                            )

                            // Dropdown giống ảnh
                            DropdownMenu(
                                containerColor = Color.White,
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                                // đẩy nhẹ xuống cho đúng vị trí
                                offset = DpOffset(x = 0.dp, y = 8.dp)
                            ) {
                                SearchMenuItem(
                                    icon = R.drawable.ic_outgoing_call, // mũi tên lên xanh
                                    text = stringResource(com.f19.l10n.R.string.animatedSearchField_menu_outgoingCalls),
                                ) { onMenuAction(SearchMenuAction.Outgoing); menuExpanded = false }

                                SearchMenuItem(
                                    icon = R.drawable.ic_incoming_call, // mũi tên xuống xanh
                                    text = stringResource(com.f19.l10n.R.string.animatedSearchField_menu_incomingCalls)
                                ) { onMenuAction(SearchMenuAction.Incoming); menuExpanded = false }

                                SearchMenuItem(
                                    icon = R.drawable.ic_missed_call, // tick đỏ
                                    text = stringResource(com.f19.l10n.R.string.animatedSearchField_menu_missedCalls)
                                ) { onMenuAction(SearchMenuAction.Missed); menuExpanded = false }

                                SearchMenuItem(
                                    icon = R.drawable.ic_number_has_been_blocked, // biển cấm
                                    text = stringResource(com.f19.l10n.R.string.animatedSearchField_menu_blockedCalls)
                                ) { onMenuAction(SearchMenuAction.Blocked); menuExpanded = false }

                                SearchMenuItem(
                                    icon = R.drawable.ic_delete,  // thùng rác
                                    text = stringResource(com.f19.l10n.R.string.animatedSearchField_menu_deleteAllCalls)
                                ) { onMenuAction(SearchMenuAction.DeleteAll); menuExpanded = false }

                                // Chỉ hiển thị menu "Đặt SIM mặc định" khi có từ 2 SIM trở lên
                                if (simCount >= 2) {
                                    SearchMenuItem(
                                        icon = com.f19.designsystem.R.drawable.ic_sim, // SIM
                                        text = stringResource(com.f19.l10n.R.string.animatedSearchField_menu_setDefaultSim)
                                    ) {
                                        onMenuAction(SearchMenuAction.DefaultSim); menuExpanded =
                                        false
                                    }
                                }
                            }
                        }
                }else null
            },

            shape = RoundedCornerShape(100.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF24A85D),
                unfocusedBorderColor = Color(0x0A000000)
            )
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(end = if(isSearchAll)48.dp else 0.dp) // Padding để tránh leadingIcon và trailingIcon
                .clickable(
                    // disable ripple highlight nếu muốn: indication = null
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {
                    onClick()
                }
        )
    }
}

@Composable
fun SearchMenuItem(
    icon: Int,
    text: String,
    iconColor: Color = Color.Unspecified,
    onClick: () -> Unit,
) {
    androidx.compose.material3.DropdownMenuItem(
        leadingIcon = {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = iconColor
            )
        },
        text = {
            Text(
                text = text,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF333333),

                    )
            )
        },
        onClick = onClick
    )
}

/** Các action để bạn handle bên ngoài */
enum class SearchMenuAction {
    Outgoing, Incoming, Missed, Blocked, DeleteAll, DefaultSim
}

