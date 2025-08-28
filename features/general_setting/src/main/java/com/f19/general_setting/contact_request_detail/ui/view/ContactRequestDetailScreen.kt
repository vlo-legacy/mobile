package com.f19.general_setting.contact_request_detail.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.designsystem.components.loadingcard.LoadingCard
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.general_setting.contact_request_detail.ui.event.ContactRequestDetailEvent
import com.f19.general_setting.contact_request_detail.ui.view.widget.InfoHintCard
import com.f19.general_setting.contact_request_detail.ui.view.widget.RequestItem
import com.f19.general_setting.contact_request_detail.ui.viewmodel.ContactRequestDetailViewModel
import fzPoppins
import com.f19.resource.R

enum class ContactRequestTab(val tabName: String) {
    PENDING("Đang chờ"),
    HISTORY("Lịch sử")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactRequestDetailScreen(
    navController: NavController,
    viewModel: ContactRequestDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    
    // State để quản lý tab được chọn
    var selectedTab by remember { mutableStateOf(ContactRequestTab.PENDING) }
    val selectedTabIndex = remember { selectedTab.ordinal }

    LoadingOverlay(isLoading = state.isLoading, title = "Loading ...") {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Yêu cầu liên lạc",
                            style = TextStyle(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF333333),
                                letterSpacing = 0.25.sp,
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )
            },
            containerColor = Color.White
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.size(8.dp))
                
                // Tab Row
                TabRow(
                    modifier = Modifier.fillMaxWidth(),
                    selectedTabIndex = selectedTabIndex,
                    containerColor = Color.Transparent,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier
                                .tabIndicatorOffset(tabPositions[selectedTabIndex]),
                            color = Color(0xFF24A85D),
                            height = 1.dp
                        )
                    },
                    divider = {
                        HorizontalDivider(
                            color = Color(0x0A000000),
                            thickness = 1.dp
                        )
                    }
                ) {
                    ContactRequestTab.entries.forEachIndexed { index, tab ->
                        Tab(
                            selected = index == selectedTabIndex,
                            onClick = {
                                selectedTab = tab
                            },
                            selectedContentColor = Color(0xFF24A85D),
                            unselectedContentColor = Color(0xFF595959)
                        ) {
                            Text(
                                text = tab.tabName,
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = FontWeight.Medium,
                                ),
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp)
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // InfoHintCard di chuyển xuống dưới tab
                InfoHintCard(
                    iconRes = R.drawable.ic_help_circle,
                    text = "Danh sách những người yêu cầu trao đổi thông tin liên hệ với bạn."
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Tab Content
                when (selectedTab) {
                    ContactRequestTab.PENDING -> {
                        // Tab "Đang chờ" - hiển thị yêu cầu đang chờ xử lý
                        if(state.contactRequestResponse != null && state.contactRequestResponse!!.content.isNotEmpty()) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                items(state.contactRequestResponse!!.content.filter { 
                                    // Lọc chỉ những yêu cầu đang chờ (có thể thêm logic lọc theo status)
                                    true // Tạm thời hiển thị tất cả, có thể cập nhật sau
                                }) { contactRequest ->
                                    RequestItem(
                                        contactRequest = contactRequest,
                                        onAccept = {
                                            viewModel.onEvent(ContactRequestDetailEvent.AcceptContactRequest(contactRequest.id))
                                        },
                                        onDecline = {
                                            viewModel.onEvent(ContactRequestDetailEvent.RejectContactRequest(contactRequest.id))
                                        }
                                    )
                                }
                            }
                        } else {
                            // Hiển thị khi không có yêu cầu nào
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 32.dp),
                                contentAlignment = androidx.compose.ui.Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Không có yêu cầu nào đang chờ",
                                        style = TextStyle(
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight(500),
                                            color = Color(0xFF9E9E9E),
                                            textAlign = TextAlign.Center,
                                        )
                                    )
                                }
                            }
                        }
                    }
                    
                    ContactRequestTab.HISTORY -> {
                        // Tab "Lịch sử" - hiển thị lịch sử yêu cầu đã xử lý
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 32.dp),
                            contentAlignment = androidx.compose.ui.Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Lịch sử yêu cầu liên lạc",
                                    style = TextStyle(
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight(600),
                                        color = Color(0xFF4A4A4A),
                                        textAlign = TextAlign.Center,
                                    )
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Chức năng đang được phát triển",
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight(400),
                                        color = Color(0xFF9E9E9E),
                                        textAlign = TextAlign.Center,
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
