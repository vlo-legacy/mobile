package com.f19.chat.conversation.view.widget

import android.content.Context
import android.content.Intent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.chat.conversation.data_class.Seg
import com.f19.chat.conversation.event.ConversationEvent
import com.f19.chat.conversation.state.ConversationState
import com.f19.chat.conversation.viewmodel.ConversationViewModel
import com.f19.common.utils.UIConstants
import com.f19.common.utils.requestDefaultSmsRole
import com.f19.resource.R
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
 fun TopBar(
    state: ConversationState,
    viewModel: ConversationViewModel,
    showFilterMenu: Boolean,
    onShowFilterMenu: (Boolean) -> Unit,
    navController: NavController,
    context: Context,
    smsRoleLauncher: androidx.activity.result.ActivityResultLauncher<Intent>
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        TopAppBar(
            modifier = Modifier.fillMaxWidth(),
            title = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(UIConstants.ChipSpacing),
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .horizontalScroll(rememberScrollState())
                        .background(Color.White, RoundedCornerShape(8.dp))
                ) {
                    val segments = listOf(
                        Seg.INBOX to "Hộp thư đến",
                        Seg.UNREAD to "Chưa đọc",
                        Seg.OTP to "OTP",
                        Seg.BLOCKED to "Chặn"
                    )
                    segments.forEach { (seg, label) ->
                        val isSelected = seg == state.selectedSeg
                        val conversationCount by remember(state.allConversations, state.selectedSeg) {
                            derivedStateOf {
                                when (seg) {
                                    Seg.INBOX -> state.allConversations.count { !it.isBlocked }
                                    Seg.UNREAD -> state.allConversations.count { it.unreadCount > 0 && !it.isBlocked }
                                    Seg.OTP -> state.allConversations.count {
                                        it.lastMessage.contains("OTP", ignoreCase = true) && !it.isBlocked
                                    }
                                    Seg.BLOCKED -> state.allConversations.count { it.isBlocked }
                                    else -> 0
                                }
                            }
                        }

                        FilterChip(
                            border = null,
                            selected = isSelected,
                            onClick = { viewModel.onEvent(ConversationEvent.SegmentChanged(seg)) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = label,
                                        style = TextStyle(
                                            fontFamily = fzPoppins,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight(400),
                                            color = if (isSelected) Color.White else Color.Black
                                        )
                                    )
                                    if (conversationCount > 0) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = if (isSelected) UIConstants.SelectedChipColor else UIConstants.UnselectedChipColor,
                                                    shape = CircleShape
                                                )
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = conversationCount.toString(),
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontFamily = fzPoppins,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            },
                            shape = RoundedCornerShape(50.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = UIConstants.PrimaryColor,
                                containerColor = Color(0xFFEFEFEF)
                            ),
                            modifier = Modifier
                                .padding(vertical = UIConstants.ChipPadding)
                                .then(if (isSelected) Modifier.animateContentSize() else Modifier)
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                titleContentColor = Color.Black
            )
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 12.dp, end = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(25.dp)
                    .clickable {
                        viewModel.onEvent(ConversationEvent.MessageSearch(navController))
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_search),
                    contentDescription = "Search",
                    modifier = Modifier.size(UIConstants.SmallIconSize),
                    tint = UIConstants.IconTint
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box {
                Box(
                    modifier = Modifier
                        .size(25.dp)
                        .clickable { onShowFilterMenu(true) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_setting),
                        contentDescription = "Settings",
                        modifier = Modifier.size(UIConstants.SmallIconSize),
                        tint = UIConstants.IconTint
                    )
                }
                DropdownMenu(
                    expanded = showFilterMenu,
                    onDismissRequest = { onShowFilterMenu(false) },
                    containerColor = Color.White
                ) {
                    FilterMenuItems(
                        onItemClick = { event ->
                            onShowFilterMenu(false)
                            if (event != null) viewModel.onEvent(event)
                            else requestDefaultSmsRole(context, smsRoleLauncher) { granted ->
                                android.util.Log.d("ConversationScreen", "SMS default request result: $granted")
                            }
                        },
                        navController = navController,
                        smsRoleLauncher = smsRoleLauncher,
                        context= LocalContext.current
                    )
                }
            }
        }
    }
}