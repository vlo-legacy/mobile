//package com.f19.chat.conversation.view.widget
//
//import android.Manifest
//import android.app.Activity
//import android.app.role.RoleManager
//import android.content.Context
//import android.content.Intent
//import android.net.Uri
//import android.os.Build
//import android.provider.Settings
//import android.provider.Telephony
//import androidx.activity.compose.rememberLauncherForActivityResult
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.compose.animation.animateContentSize
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.background
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.horizontalScroll
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.foundation.rememberScrollState
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.text.TextStyle
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.text.style.TextOverflow
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.hilt.navigation.compose.hiltViewModel
//import androidx.navigation.NavController
//import com.f19.chat.conversation.data_class.ConversationData
//import com.f19.chat.conversation.data_class.Seg
//import com.f19.chat.conversation.event.ConversationEvent
//import com.f19.chat.conversation.state.ConversationState
//import com.f19.chat.conversation.view.widget.ConversationItem
//import com.f19.chat.conversation.view.widget.MultiSelectTopBar
//import com.f19.chat.conversation.view.widget.isDefaultSmsApp
//import com.f19.chat.conversation.viewmodel.ConversationSession
//import com.f19.chat.conversation.viewmodel.ConversationViewModel
//import com.f19.common.constants.Destination
//import com.f19.common.utils.requestDefaultSmsRole
//import com.f19.designsystem.components.dilog.LDialog
//import com.f19.resource.R
//import fzPoppins
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//private fun ConversationTopBar(
//    state: ConversationState,
//    viewModel: ConversationViewModel,
//    filterMenu: Boolean,
//    onFilterMenuChange: (Boolean) -> Unit
//) {
//    Box(modifier = Modifier.fillMaxWidth()) {
//        TopAppBar(
//            modifier = Modifier.fillMaxWidth(),
//            title = {
//                Row(
//                    horizontalArrangement = Arrangement.spacedBy(3.dp),
//                    modifier = Modifier
//                        .horizontalScroll(rememberScrollState())
//                        .background(Color(0xFFFFFFFF), RoundedCornerShape(8.dp))
//                ) {
//                    listOf(
//                        Seg.INBOX to "Hộp thư đến",
//                        Seg.UNREAD to "Chưa đọc",
//                        Seg.OTP to "OTP",
//                        Seg.BLOCKED to "Chặn"
//                    ).forEach { (seg, label) ->
//                        val isSelected = seg == state.selectedSeg
//                        val conversationCount = when (seg) {
//                            Seg.INBOX -> state.allConversations.count { !it.isBlocked }
//                            Seg.UNREAD -> state.allConversations.count { it.unreadCount > 0 && !it.isBlocked }
//                            Seg.OTP -> state.allConversations.count {
//                                it.lastMessage.contains("OTP", ignoreCase = true) && !it.isBlocked
//                            }
//                            Seg.BLOCKED -> state.allConversations.count { it.isBlocked }
//                            else -> 0
//                        }
//
//                        FilterChip(
//                            border = null,
//                            selected = isSelected,
//                            onClick = { viewModel.onEvent(ConversationEvent.SegmentChanged(seg)) },
//                            label = {
//                                Row(verticalAlignment = Alignment.CenterVertically) {
//                                    Text(
//                                        text = label,
//                                        style = TextStyle(
//                                            fontFamily = fzPoppins,
//                                            fontSize = 14.sp,
//                                            fontWeight = FontWeight(400),
//                                            color = if (isSelected) Color.White else Color.Black
//                                        )
//                                    )
//                                    Spacer(modifier = Modifier.width(6.dp))
//                                    Box(
//                                        modifier = Modifier
//                                            .background(
//                                                color = if (isSelected) Color(0xFF6BC090) else Color(0xFFBEBEBE),
//                                                shape = CircleShape
//                                            )
//                                            .padding(horizontal = 8.dp, vertical = 2.dp)
//                                    ) {
//                                        Text(
//                                            text = conversationCount.toString(),
//                                            color = Color.White,
//                                            fontSize = 12.sp,
//                                            fontFamily = fzPoppins,
//                                            fontWeight = FontWeight.SemiBold
//                                        )
//                                    }
//                                }
//                            },
//                            shape = RoundedCornerShape(50.dp),
//                            colors = FilterChipDefaults.filterChipColors(
//                                selectedContainerColor = Color(0xFF24A85D),
//                                containerColor = Color(0xFFEFEFEF)
//                            ),
//                            modifier = Modifier
//                                .padding(vertical = 4.dp)
//                                .then(if (isSelected) Modifier.animateContentSize() else Modifier)
//                        )
//                    }
//                }
//            },
//            colors = TopAppBarDefaults.topAppBarColors(
//                containerColor = Color.Transparent,
//                titleContentColor = Color.Black
//            )
//        )
//        Row(
//            modifier = Modifier
//                .align(Alignment.TopEnd)
//                .padding(top = 12.dp, end = 16.dp),
//            horizontalArrangement = Arrangement.spacedBy(4.dp)
//        ) {
//            IconButton(
//                onClick = { /* TODO: Xử lý tìm kiếm */ },
//                modifier = Modifier.size(20.dp)
//            ) {
//                Icon(
//                    painter = painterResource(id = R.drawable.ic_search),
//                    contentDescription = "Tìm kiếm",
//                    modifier = Modifier.size(14.dp),
//                    tint = Color(0xFF333333)
//                )
//            }
//            Spacer(modifier = Modifier.width(10.dp))
//            Box {
//                IconButton(
//                    onClick = { onFilterMenuChange(true) },
//                    modifier = Modifier.size(20.dp)
//                ) {
//                    Icon(
//                        painter = painterResource(id = R.drawable.ic_setting),
//                        contentDescription = "Cài đặt",
//                        modifier = Modifier.size(14.dp),
//                        tint = Color(0xFF333333)
//                    )
//                }
//                DropdownMenu(
//                    containerColor = Color.White,
//                    expanded = filterMenu,
//                    onDismissRequest = { onFilterMenuChange(false) }
//                ) {
//                    DropdownMenuItem(
//                        text = { Text("Danh sách chặn (sđt)", style = menuTextStyle()) },
//                        leadingIcon = {
//                            Image(
//                                painter = painterResource(id = R.drawable.ic_spam),
//                                contentDescription = "Danh sách chặn",
//                                modifier = Modifier.size(width = 20.dp, height = 14.dp).clip(CircleShape)
//                            )
//                        },
//                        onClick = { onFilterMenuChange(false) /* TODO: Xử lý danh sách chặn */ }
//                    )
//                    DropdownMenuItem(
//                        text = { Text("Xóa inbox", style = menuTextStyle()) },
//                        leadingIcon = {
//                            Image(
//                                painter = painterResource(id = R.drawable.ic_mesage_inbox),
//                                contentDescription = "Xóa Inbox",
//                                modifier = Modifier.size(width = 20.dp, height = 14.dp).clip(CircleShape)
//                            )
//                        },
//                        onClick = {
//                            onFilterMenuChange(false)
//                            viewModel.onEvent(ConversationEvent.MessageDelete(navController))
//                        }
//                    )
//                    DropdownMenuItem(
//                        text = { Text("Tin nhắn đánh dấu sao", style = menuTextStyle()) },
//                        leadingIcon = {
//                            Image(
//                                painter = painterResource(id = R.drawable.ic_mesage_star),
//                                contentDescription = "Tin nhắn đánh dấu sao",
//                                modifier = Modifier.size(width = 20.dp, height = 14.dp).clip(CircleShape)
//                            )
//                        },
//                        onClick = {
//                            onFilterMenuChange(false)
//                            viewModel.onEvent(ConversationEvent.MessageStar(navController))
//                        }
//                    )
//                    DropdownMenuItem(
//                        text = { Text("Đổi app nhắn tin mặc định", style = menuTextStyle()) },
//                        leadingIcon = {
//                            Image(
//                                painter = painterResource(id = R.drawable.ic_refresh_circle),
//                                contentDescription = "Đổi ứng dụng SMS mặc định",
//                                modifier = Modifier.size(width = 20.dp, height = 14.dp).clip(CircleShape)
//                            )
//                        },
//                        onClick = {
//                            onFilterMenuChange(false)
//                            requestDefaultSmsRole(context, smsRoleLauncher) { granted ->
//                                viewModel.log("ConversationScreen", "Kết quả yêu cầu SMS mặc định: $granted")
//                            }
//                        }
//                    )
//                    DropdownMenuItem(
//                        text = { Text("Cuộc trò chuyện lưu trữ", style = menuTextStyle()) },
//                        leadingIcon = {
//                            Image(
//                                painter = painterResource(id = R.drawable.ic_mesage_archive),
//                                contentDescription = "Cuộc trò chuyện lưu trữ",
//                                modifier = Modifier.size(width = 20.dp, height = 14.dp).clip(CircleShape)
//                            )
//                        },
//                        onClick = {
//                            onFilterMenuChange(false)
//                            viewModel.onEvent(ConversationEvent.MessageArchive(navController))
//                        }
//                    )
//                    DropdownMenuItem(
//                        text = { Text("Cài đặt khóa trang nhắn tin", style = menuTextStyle()) },
//                        leadingIcon = {
//                            Image(
//                                painter = painterResource(id = R.drawable.ic_lock_2),
//                                contentDescription = "Cài đặt khóa",
//                                modifier = Modifier.size(width = 20.dp, height = 14.dp).clip(CircleShape)
//                            )
//                        },
//                        onClick = {
//                            onFilterMenuChange(false)
//                            viewModel.onEvent(ConversationEvent.CreatePasswordMessage(navController))
//                        }
//                    )
//                    DropdownMenuItem(
//                        text = { Text("Cài đặt thêm", style = menuTextStyle()) },
//                        leadingIcon = {
//                            Image(
//                                painter = painterResource(id = R.drawable.ic_setting_2),
//                                contentDescription = "Cài đặt thêm",
//                                modifier = Modifier.size(width = 20.dp, height = 14.dp).clip(CircleShape)
//                            )
//                        },
//                        onClick = {
//                            onFilterMenuChange(false)
//                            viewModel.onEvent(ConversationEvent.SettingMore)
//                        }
//                    )
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun IconButton(onClick: () -> Unit, modifier: size, content: @Composable () -> Icon) {
//    TODO("Not yet implemented")
//}