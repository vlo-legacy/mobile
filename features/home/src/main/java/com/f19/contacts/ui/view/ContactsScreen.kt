package com.f19.contacts.ui.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.call.activity.call.state.CallUiState
import com.f19.common.constants.Destination
import com.f19.contacts.ui.state.ContactsScreenState
import com.f19.contacts.ui.state.Seg
import com.f19.contacts.ui.view.components.AlphabetSidebar
import com.f19.contacts.ui.view.components.ContactCard
import com.f19.contacts.ui.viewmodel.ContactsScreenViewModel
import com.f19.designsystem.components.badge.NumberBadge
import com.f19.designsystem.components.callcard.CallLogItem
//import coil.ImageLoader
import com.f19.phone.ui.viewmodel.PhoneScreenViewModel
import com.f19.resource.R
import fzPoppins
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@Composable
fun ContactsScreen(
    navController: NavController,
    viewModel: ContactsScreenViewModel
) {
    val selectedSeg by viewModel.segFilter.collectAsState(initial = Seg.MY_CONTACT)
    val state by viewModel.state.collectAsState()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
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
                    painter = painterResource(id = R.drawable.ic_add_contact),
                    contentDescription = null,
                    modifier = Modifier
                        .size(width = 26.dp, height = 22.dp)
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()){
            Column(Modifier.fillMaxSize().padding(padding)) {
                Spacer(modifier = Modifier.height(7.dp))
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Seg.MY_CONTACT to Pair(state.allContacts.size, "Liên hệ đã lưu"),
                        Seg.BLOCK_CONTACT to Pair(12, "Danh sách đen"),
                    ).forEach { (seg, pair) ->
                        val (number, label) = pair
                        val isSelected = seg == selectedSeg

                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.onSegmentChange(seg) },
                            label = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        label,
                                        style = TextStyle(
                                            fontSize = 12.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(400),
                                            color = if(isSelected)Color(0xFFFFFFFF)else Color.Black,

                                            )
                                    )
                                    NumberBadge(
                                        number = number,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight(500),
                                        contentColor = Color(0xFFFFFFFF),
                                        backgroundColor = if(isSelected)Color(0xFF6BC090)else Color(0xFFE23744),
                                    )
                                }
                            },
                            shape = RoundedCornerShape(100.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) Color(0xFF24A85D) else Color.Transparent
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF24A85D),
                                containerColor = Color(0xFFEFEFEF),
                                disabledContainerColor = Color.Transparent,
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                LazyColumn(
                    state = listState,
//                verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.allContacts, key = { it.id }) { log ->
                        ContactCard(
                            log,
                        )
                    }
                }
            }
            AlphabetSidebar(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp)
            ) { selectedLetter ->
                viewModel.sectionMap[selectedLetter]?.let { index ->
                    coroutineScope.launch {
                        listState.animateScrollToItem(index)
                    }
                }
            }
        }
    }
}
