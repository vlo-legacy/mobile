package com.f19.phone.ui.view

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
//import coil.ImageLoader
import com.f19.phone.ui.viewmodel.PhoneScreenViewModel
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import com.f19.call.extensions.formatDayCode
import com.f19.call.model.CallLogItem
import com.f19.call.model.RecentCall
import com.f19.common.constants.Destination
import com.f19.designsystem.extensions.square
import com.f19.phone.ui.state.Seg
import com.f19.phone.ui.view.component.blocked_contacts.BlockContactCard
import com.f19.phone.ui.view.component.call_log.CallLogItemCard
import com.f19.phone.ui.view.component.favorite_contacts.FavoriteContacts
import com.f19.resource.R
import fzPoppins


@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneScreen(
    navController: NavController,
    viewModel: PhoneScreenViewModel,
) {
    val state by viewModel.state.collectAsState()
    var filterMenu by remember { mutableStateOf(false) }
    var selectedItems by remember { mutableStateOf(setOf<String>()) }
    var selectionMode by remember { mutableStateOf(false) }

    fun toggleSelect(id: String) {
        selectedItems = if (id in selectedItems) {
            val newSet = selectedItems - id
            if (newSet.isEmpty()) selectionMode = false
            newSet
        } else {
            selectedItems + id
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* ... */ },
                shape = CircleShape,
                containerColor = Color(0xff24A85D),
                modifier = Modifier.size(51.dp),
                elevation = FloatingActionButtonDefaults.elevation()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_keyboard),
                    contentDescription = null,
                    modifier = Modifier
                        .size(width = 26.dp, height = 22.dp)
                )
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(5.dp))
            Box(modifier = Modifier.height(14.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Box {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_vlo_acc_fitller),
                            contentDescription = "Filter",
                            modifier = Modifier
                                .size(width = 20.dp, height = 14.dp)
                                .clip(CircleShape)
                                .clickable {},
                            tint = Color(0xFF333333)
                        )
                        DropdownMenu(
                            expanded = false,
                            onDismissRequest = { }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Cuộc gọi đi") },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_outgoing_call),
                                        contentDescription = "Filter",
                                        modifier = Modifier
                                            .size(width = 20.dp, height = 14.dp)
                                            .clip(CircleShape)
                                            .clickable {},
                                    )
                                },
                                onClick = { /*...*/ })
                            DropdownMenuItem(
                                text = { Text("Cuộc gọi đến") },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_incoming_call),
                                        contentDescription = "Filter",
                                        modifier = Modifier
                                            .size(width = 20.dp, height = 14.dp)
                                            .clip(CircleShape)
                                            .clickable {},
                                    )
                                },
                                onClick = { /*...*/ })
                            DropdownMenuItem(
                                text = { Text("Cuộc gọi nhỡ") },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_missed_call),
                                        contentDescription = "Filter",
                                        modifier = Modifier
                                            .size(width = 20.dp, height = 14.dp)
                                            .clip(CircleShape)
                                            .clickable {},
                                    )
                                },
                                onClick = { /*...*/ })
                            DropdownMenuItem(
                                text = { Text("Số đã chặn") },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_number_has_been_blocked),
                                        contentDescription = "Filter",
                                        modifier = Modifier
                                            .size(width = 20.dp, height = 14.dp)
                                            .clip(CircleShape)
                                            .clickable {},
                                    )
                                },
                                onClick = { /*...*/ })
                        }
                    }

                    Spacer(modifier = Modifier.width(18.dp))

                    Box {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_filler_phone),
                            contentDescription = "Phone",
                            modifier = Modifier
                                .size(14.dp)
                                .clickable { filterMenu = true },
                            tint = Color(0xFF333333)
                        )
                        DropdownMenu(
                            containerColor = Color.White,
                            expanded = filterMenu,
                            onDismissRequest = { filterMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "Cuộc gọi đi",
                                        style = TextStyle(
                                            fontSize = 12.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(400),
                                            color = Color(0xFF333333),

                                            )
                                    )
                                },
                                leadingIcon = {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_outgoing_call),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(width = 20.dp, height = 14.dp)
                                            .clip(CircleShape)
                                            .clickable {},
                                    )
                                },
                                onClick = { /*...*/ })
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "Cuộc gọi đến",
                                        style = TextStyle(
                                            fontSize = 12.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(400),
                                            color = Color(0xFF333333),

                                            )
                                    )
                                },
                                leadingIcon = {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_incoming_call),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(width = 20.dp, height = 14.dp)
                                            .clip(CircleShape)
                                            .clickable {},
                                    )
                                },
                                onClick = { /*...*/ })
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "Cuộc gọi nhỡ",
                                        style = TextStyle(
                                            fontSize = 12.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(400),
                                            color = Color(0xFF333333),

                                            )
                                    )
                                },
                                leadingIcon = {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_missed_call),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(width = 20.dp, height = 14.dp)
                                            .clip(CircleShape)
                                            .clickable {},
                                    )
                                },
                                onClick = { /*...*/ })
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "Số đã chặn",
                                        style = TextStyle(
                                            fontSize = 12.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(400),
                                            color = Color(0xFF333333),

                                            )
                                    )
                                },
                                leadingIcon = {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_number_has_been_blocked),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(width = 20.dp, height = 14.dp)
                                            .clip(CircleShape)
                                            .clickable {},
                                    )
                                },
                                onClick = { /*...*/ })
                        }
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                }
            }
            Spacer(modifier = Modifier.height(5.dp))
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .square(100.dp)
                    .padding(horizontal = 15.dp),
                placeholder = {
                    Text(
                        "Tìm kiếm số điện thoại", style = TextStyle(
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xFFA1A1A1),

                            )
                    )
                },
                leadingIcon = {
                    Image(
                        painter = painterResource(id = R.drawable.ic_search),
                        contentDescription = null,
                        modifier = Modifier
                            .size(17.dp)
                    )
                },
                shape = RoundedCornerShape(100.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF24A85D),
                    unfocusedBorderColor = Color(0x0A000000),
                )
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                listOf(
                    Seg.ALL to Pair(R.drawable.ic_all, "Tất cả"),
                    Seg.BLOCKED to Pair(R.drawable.ic_number_has_been_blocked, "Đã chặn"),
                    Seg.FAVORITE to Pair(R.drawable.ic_tym, "Yêu thích")
                ).forEach { (seg, pair) ->
                    val (resId, label) = pair
                    val isSelected = seg == state.selectedSegment
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.onSegmentChange(seg) },
                        leadingIcon = {
                            Image(
                                painter = painterResource(id = resId),
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                colorFilter = ColorFilter.tint(
                                    if (isSelected) Color(0xffffffff) else Color(
                                        0xff24A85D
                                    )
                                ),
                            )
                        },
                        label = {
                            Text(
                                label,
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400),
                                    color = if (isSelected) Color(0xffffffff) else Color(0xff24A85D),

                                    letterSpacing = 0.25.sp,
                                )
                            )
                        },
                        shape = RoundedCornerShape(100.dp),
//                        border = ,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) Color.Transparent else Color(0xFF24A85D)
                        ),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF24A85D),
                            disabledContainerColor = Color.Transparent,
                        )
                    )
                }
            }
            if (state.selectedSegment == Seg.ALL) {
                if (state.recentCalls.isEmpty()) {
                    Spacer(modifier = Modifier.height(60.dp))
                    Image(
                        painter = painterResource(id = R.drawable.empty_log_call_list),
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.height(40.dp))
                    Text(
                        text = "Bạn chưa thực hiện cuộc gọi nào",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        style = TextStyle(
                            fontSize = 18.75.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(600),
                            color = Color(0xFF4A4A4A),
                            textAlign = TextAlign.Center,
                        )
                    )
                    Text(
                        text = "Để gọi cho ai đó hãy nhấn vào danh bạ",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xFF9E9E9E),
                            textAlign = TextAlign.Center,
                        )
                    )
                } else {
                    LazyColumn(
                    ) {
                        items(state.allLogs) { item ->
                            when (item) {
                                is CallLogItem.Date -> {
                                    Text(
                                        text = formatDayCode(item.timestamp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp, horizontal = 16.dp),
                                        style = TextStyle(
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.DarkGray
                                        )
                                    )
                                }

                                is RecentCall -> {
                                    CallLogItemCard(
                                        item,
                                        actionLongClick = {
                                            if (!selectionMode) {
                                                selectionMode = true
//                                toggleSelect()
                                            }
                                        },
                                        onSelect = {
                                            if (selectionMode) toggleSelect(
                                                item.getItemId().toString()
                                            )
                                            else {
                                                navController.navigate(Destination.ViewProfile.path)
                                            }
                                        },
                                        isSelected = false,
                                        selectionMode = selectionMode
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (state.selectedSegment == Seg.BLOCKED) {
                if (state.blockContacts.isEmpty()) {
                    Spacer(modifier = Modifier.height(60.dp))
                    Image(
                        painter = painterResource(id = R.drawable.empty_bloc_call_list),
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.height(40.dp))
                    Text(
                        text = "Bạn chưa chặn số điện thoại nào",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        style = TextStyle(
                            fontSize = 18.75.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(600),
                            color = Color(0xFF4A4A4A),
                            textAlign = TextAlign.Center,
                        )
                    )
                    Text(
                        text = "Bắt đầu trải nghiệm chặn ai đó trên VLO",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xFF9E9E9E),
                            textAlign = TextAlign.Center,
                        )
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Image(
                        painter = painterResource(id = R.drawable.ic_add),
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Thêm vào mục chặn",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xFF374151),

                            textAlign = TextAlign.Center,
                        )
                    )
                    Spacer(modifier = Modifier.height(54.dp))
                } else {
                    LazyColumn(
                    ) {
                        items(state.blockContacts, key = { it.id }) { log ->
                            BlockContactCard(
                                blockedNumber = log
                            )
                        }
                    }
                }
            } else if (state.selectedSegment == Seg.FAVORITE) {
                if (state.favoriteCalls.isEmpty()) {
                    Spacer(modifier = Modifier.height(60.dp))
                    Image(
                        painter = painterResource(id = R.drawable.empty_call_list_favorite),
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.height(40.dp))
                    Text(
                        text = "Thêm vào các liên hệ yêu thích của bạn",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        style = TextStyle(
                            fontSize = 18.75.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(600),
                            color = Color(0xFF4A4A4A),
                            textAlign = TextAlign.Center,
                        )
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Image(
                        painter = painterResource(id = R.drawable.ic_add),
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Thêm vào yêu thích",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xFF374151),

                            textAlign = TextAlign.Center,
                        )
                    )
                    Spacer(modifier = Modifier.height(54.dp))
                } else {
                    FavoriteContacts(
                        vm = viewModel,
                    )
                }
            }
        }
    }
}