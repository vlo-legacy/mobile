package com.f19.general_setting.contact_request_detail.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.compose.animation.core.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.f19.designsystem.components.loadingcard.LoadingCard
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.general_setting.contact_request_detail.ui.event.ContactRequestDetailEvent
import com.f19.general_setting.contact_request_detail.ui.view.widget.InfoHintCard
import com.f19.general_setting.contact_request_detail.ui.view.widget.RequestHistoryItem
import com.f19.general_setting.contact_request_detail.ui.view.widget.RequestItem
import com.f19.general_setting.contact_request_detail.ui.viewmodel.ContactRequestDetailViewModel
import com.f19.resource.R
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import fzPoppins
import kotlinx.coroutines.delay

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
    var selectedTabIndex by remember { mutableStateOf(0) } // Sử dụng mutableStateOf để có thể cập nhật

    // Cập nhật selectedTabIndex khi selectedTab thay đổi
    LaunchedEffect(selectedTab) {
        selectedTabIndex = selectedTab.ordinal
    }
    
    // State cho SwipeRefresh và LazyList - TÁCH BIỆT với state.isLoading
    val swipeRefreshState = rememberSwipeRefreshState(isRefreshing = false) // Không phụ thuộc vào state.isLoading
    val lazyListState = rememberLazyListState()

    // Trigger refresh when swiping down
    LaunchedEffect(swipeRefreshState.isRefreshing) {
        if (swipeRefreshState.isRefreshing) {
            viewModel.onEvent(ContactRequestDetailEvent.Refresh)
            swipeRefreshState.isRefreshing = false
        }
    }

    // Detect when user scrolls to the bottom to load more
    LaunchedEffect(lazyListState) {
        snapshotFlow { lazyListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastVisibleItemIndex ->
                val totalItems = lazyListState.layoutInfo.totalItemsCount
                if (lastVisibleItemIndex == totalItems - 1) {
                    when (selectedTab) {
                        ContactRequestTab.PENDING -> {
                            if (state.hasMore && !state.isLoadingMore) {
                                viewModel.onEvent(ContactRequestDetailEvent.LoadMore)
                            }
                        }
                        ContactRequestTab.HISTORY -> {
                            if (state.hasMoreHistory && !state.isLoadingMoreHistory) {
                                viewModel.onEvent(ContactRequestDetailEvent.LoadMoreHistory)
                            }
                        }
                    }
                }
            }
    }

    // Load history data when switching to HISTORY tab
    LaunchedEffect(selectedTab) {
        if (selectedTab == ContactRequestTab.HISTORY && state.contactHistoryResponse == null) {
            viewModel.onEvent(ContactRequestDetailEvent.LoadHistory)
        }
    }

    SwipeRefresh(
        state = swipeRefreshState,
        onRefresh = { swipeRefreshState.isRefreshing = true },
        modifier = Modifier.fillMaxSize()
    ) {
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
                    
                    // Tab Content
                    when (selectedTab) {
                        ContactRequestTab.PENDING -> {
                            // Tab "Đang chờ" - hiển thị yêu cầu đang chờ xử lý
                            if(state.contactRequestResponse?.content?.isNotEmpty() == true) {
                                LazyColumn(
                                    state = lazyListState,
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    // InfoHintCard ở đầu list, scroll cùng với list
                                    item {
                                        InfoHintCard(
                                            iconRes = R.drawable.ic_help_circle,
                                            text = "Danh sách những người yêu cầu trao đổi thông tin liên hệ với bạn."
                                        )
                                    }
                                    
                                    items(
                                        items = state.contactRequestResponse?.content?.filter { 
                                            // Lọc chỉ những yêu cầu đang chờ (có thể thêm logic lọc theo status)
                                            true // Tạm thời hiển thị tất cả, có thể cập nhật sau
                                        } ?: emptyList(),
                                        key = { it.id } // Thêm key để LazyColumn hoạt động tốt hơn
                                    ) { contactRequest ->
                                        // State để track item có đang bị xóa không
                                        var isDeleting by remember(contactRequest.id) { mutableStateOf(false) }
                                        var pendingAction by remember(contactRequest.id) { mutableStateOf<String?>(null) }
                                        LaunchedEffect(isDeleting, pendingAction) {
                                            if (isDeleting && pendingAction != null) {
                                                delay(400) // Đợi animation hoàn thành
                                                when (pendingAction) {
                                                    "accept" -> viewModel.onEvent(ContactRequestDetailEvent.AcceptContactRequest(contactRequest.id))
                                                    "decline" -> viewModel.onEvent(ContactRequestDetailEvent.RejectContactRequest(contactRequest.id))
                                                }
                                                pendingAction = null
                                            }
                                        }
                                        
                                        AnimatedVisibility(
                                            visible = !isDeleting,
                                            enter = expandVertically(
                                                animationSpec = tween(300, easing = EaseOutCubic)
                                            ) + fadeIn(
                                                animationSpec = tween(300, easing = EaseOutCubic)
                                            ),
                                            exit = shrinkVertically(
                                                animationSpec = tween(400, easing = EaseInCubic)
                                            ) + fadeOut(
                                                animationSpec = tween(400, easing = EaseInCubic)
                                            ) + slideOutVertically(
                                                animationSpec = tween(400, easing = EaseInCubic),
                                                targetOffsetY = { -it }
                                            )
                                        ) {
                                            RequestItem(
                                                contactRequest = contactRequest,
                                                onAccept = {
                                                    // Trigger delete animation first
                                                    isDeleting = true
                                                    pendingAction = "accept"
                                                },
                                                onDecline = {
                                                    // Trigger delete animation first
                                                    isDeleting = true
                                                    pendingAction = "decline"
                                                }
                                            )
                                        }
                                    }
                                    
                                    // Load more indicator
                                    if (state.isLoadingMore) {
                                        item {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(16.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                CircularProgressIndicator(
                                                    color = Color(0xFF24A85D),
                                                    strokeWidth = 2.dp,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                // Hiển thị khi không có yêu cầu nào hoặc đang loading
                                Column {
                                    InfoHintCard(
                                        iconRes = R.drawable.ic_help_circle,
                                        text = "Danh sách những người yêu cầu trao đổi thông tin liên hệ với bạn."
                                    )
                                    
                                    Spacer(modifier = Modifier.height(16.dp))
                                    
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            if (state.isLoading) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    CircularProgressIndicator(
                                                        color = Color(0xFF24A85D),
                                                        strokeWidth = 3.dp,
                                                        modifier = Modifier.size(48.dp)
                                                    )
                                                    Spacer(modifier = Modifier.height(16.dp))
                                                    Text(
                                                        text = "Đang tải dữ liệu...",
                                                        style = TextStyle(
                                                            fontSize = 14.sp,
                                                            fontFamily = fzPoppins,
                                                            fontWeight = FontWeight(400),
                                                            color = Color(0xFF9E9E9E),
                                                            textAlign = TextAlign.Center,
                                                        )
                                                    )
                                                }
                                            } else {
                                                Column(
                                                    modifier = Modifier.fillMaxSize(), // or adjust to the parent container's size
                                                    verticalArrangement = Arrangement.Center,
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Image(
                                                        painter = painterResource(id = R.drawable.empty_contact_request),
                                                        contentDescription = "Biểu tượng ",
                                                        modifier = Modifier.size(width = 216.dp, height = 131.dp)
                                                    )
                                                    Spacer(modifier = Modifier.height(41.dp))
                                                    Text(
                                                        text = "Chưa có yêu cầu liên lạc nào",
                                                        style = TextStyle(
                                                            fontFamily = fzPoppins,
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
                        
                        ContactRequestTab.HISTORY -> {
                            // Tab "Lịch sử" - hiển thị lịch sử yêu cầu đã xử lý
                            if(state.contactHistoryResponse?.content?.isNotEmpty() == true) {
                                LazyColumn(
                                    state = lazyListState,
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    // InfoHintCard ở đầu list, scroll cùng với list
                                    item {
                                        InfoHintCard(
                                            iconRes = R.drawable.ic_help_circle,
                                            text = "Lịch sử những yêu cầu liên lạc đã được xử lý."
                                        )
                                    }
                                    
                                    items(
                                        items = state.contactHistoryResponse?.content ?: emptyList(),
                                        key = { it.id }
                                    ) { contactHistoryItem ->
                                        // Hiển thị item lịch sử với RequestHistoryItem widget
                                        RequestHistoryItem(
                                            contactRequest = contactHistoryItem,
                                            onAccept = { /* Không cần action cho lịch sử */ },
                                            onDecline = { /* Không cần action cho lịch sử */ }
                                        )
                                    }
                                    
                                    // Load more indicator cho history
                                    if (state.isLoadingMoreHistory) {
                                        item {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(16.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                CircularProgressIndicator(
                                                    color = Color(0xFF24A85D),
                                                    strokeWidth = 2.dp,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                // Hiển thị khi không có lịch sử nào
                                Column {
                                    InfoHintCard(
                                        iconRes = R.drawable.ic_help_circle,
                                        text = "Lịch sử những yêu cầu liên lạc của bạn."
                                    )
                                    
                                    Spacer(modifier = Modifier.height(16.dp))
                                    
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            if (state.isLoadingHistory) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    CircularProgressIndicator(
                                                        color = Color(0xFF24A85D),
                                                        strokeWidth = 3.dp,
                                                        modifier = Modifier.size(48.dp)
                                                    )
                                                }
                                            } else {
                                                Column(
                                                    modifier = Modifier.fillMaxSize(), // or adjust to the parent container's size
                                                    verticalArrangement = Arrangement.Center,
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Image(
                                                        painter = painterResource(id = R.drawable.empty_contact_request),
                                                        contentDescription = "Biểu tượng ",
                                                        modifier = Modifier.size(width = 216.dp, height = 131.dp)
                                                    )
                                                    Spacer(modifier = Modifier.height(41.dp))
                                                    Text(
                                                        text = "Không có lịch sử yêu cầu nào",
                                                        style = TextStyle(
                                                            fontFamily = fzPoppins,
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
                }
            }
        }
    }
}
