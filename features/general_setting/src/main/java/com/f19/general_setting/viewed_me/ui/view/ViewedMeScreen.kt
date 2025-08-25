package com.f19.general_setting.viewed_me.ui.view

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.f19.common.constants.Destination
import com.f19.common.utils.formatDateTime
import com.f19.designsystem.constants.DeviceUtils
import com.f19.general_setting.viewed_me.ui.event.ViewedMeEvent
import com.f19.general_setting.viewed_me.ui.state.ViewedMeTab
import com.f19.general_setting.viewed_me.ui.viewmodel.ViewedMeViewModel
import com.f19.model.response.Viewer
import com.f19.resource.R
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState

@Composable
fun ViewedMeScreen(
    navController: NavController,
    viewModel: ViewedMeViewModel = hiltViewModel()
) {
    val state = viewModel.state.collectAsState()
    val swipeRefreshState = rememberSwipeRefreshState(isRefreshing = state.value.isLoading)
    val lazyListState = rememberLazyListState()

    // Detect when user scrolls to the bottom to load more
    val shouldLoadMore by remember {
        derivedStateOf {
            val layoutInfo = lazyListState.layoutInfo
            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()
            lastVisibleItem != null &&
                    lastVisibleItem.index >= layoutInfo.totalItemsCount - 2 &&
                    !state.value.isLoading && !state.value.isLoadingMore
        }
    }

    // Trigger load more when reaching the bottom
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            viewModel.onEvent(ViewedMeEvent.LoadMore(state.value.selectedTab))
        }
    }

    SwipeRefresh(
        state = swipeRefreshState,
        onRefresh = { viewModel.onEvent(ViewedMeEvent.Refresh) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            Spacer(modifier = Modifier.height(DeviceUtils.statusBarHeight() + 11.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFFFFF))
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFFFFF))
                        .padding(horizontal = 8.dp)
                        .height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clickable { navController.navigateUp() },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.arrow_back),
                            contentDescription = "Back",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = stringResource(id = com.f19.l10n.R.string.vm_who_is_following_me),
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight(500),
                            color = Color(0xFF333333),
                            letterSpacing = 0.25.sp
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(11.dp))
            // Tab Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 16.dp)
            ) {
                // Tab "Đã xem tôi"
                Column(
                    modifier = Modifier
                        .width(120.dp)
                        .height(36.dp)
                        .padding(bottom = 4.dp)
                ) {
                    Text(
                        text = stringResource(id = com.f19.l10n.R.string.vm_watched_me),
                        style = TextStyle(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight(500),
                            color = if (state.value.selectedTab == ViewedMeTab.VIEWED) Color(0xFF24A85D) else Color(0xFF595959)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp, top = 8.dp, end = 12.dp, bottom = 8.dp)
                            .background(
                                color = if (state.value.selectedTab == ViewedMeTab.VIEWED) Color(0xFFF5F5F5) else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable {
                                viewModel.onEvent(ViewedMeEvent.ChangeTab(ViewedMeTab.VIEWED))
                            },
                        textAlign = TextAlign.Center
                    )
                    if (state.value.selectedTab == ViewedMeTab.VIEWED) {
                        Divider(
                            modifier = Modifier.width(99.dp),
                            color = Color(0xFF24A85D),
                            thickness = 2.dp
                        )
                    }
                }
                // Tab "Đã tìm kiếm tôi"
                Column(
                    modifier = Modifier
                        .width(131.dp)
                        .height(36.dp)
                        .padding(bottom = 4.dp)
                ) {
                    Text(
                        text = stringResource(id = com.f19.l10n.R.string.vm_searched_for_me),
                        style = TextStyle(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight(500),
                            color = if (state.value.selectedTab == ViewedMeTab.SEARCHED) Color(0xFF24A85D) else Color(0xFF595959)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp, top = 8.dp, end = 12.dp, bottom = 8.dp)
                            .clickable {
                                viewModel.onEvent(ViewedMeEvent.ChangeTab(ViewedMeTab.SEARCHED))
                            },
                        textAlign = TextAlign.Center
                    )
                    if (state.value.selectedTab == ViewedMeTab.SEARCHED) {
                        Divider(
                            modifier = Modifier.width(131.dp),
                            color = Color(0xFF24A85D),
                            thickness = 2.dp
                        )
                    }
                }
            }
            Divider(color = Color(0xFFF5F4F4), thickness = 0.4.dp)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = lazyListState,
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                val contentToDisplay = when (state.value.selectedTab) {
                    ViewedMeTab.VIEWED -> state.value.viewer?.data?.content ?: emptyList()
                    ViewedMeTab.SEARCHED -> state.value.search?.data?.content ?: emptyList()
                }

                if (contentToDisplay.isEmpty()) {
                    item { // Use item block for empty state
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillParentMaxHeight() // Fill parent height for centering
                                .padding(top = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.emty_list_viewed),
                                contentDescription = null,
                                modifier = Modifier.size(width = 193.dp, height = 83.dp)
                            )
                            Spacer(modifier = Modifier.height(50.dp))
                            Text(
                                text =stringResource(id = com.f19.l10n.R.string.vm_title_no_action),
                                style = TextStyle(
                                    fontSize = 18.75.sp,
                                    fontWeight = FontWeight(600),
                                    color = Color(0xFF4A4A4A),
                                    textAlign = TextAlign.Center,
                                )
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = stringResource(id = com.f19.l10n.R.string.vm_subtitle_no_action),
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight(400),
                                    color = Color(0xFF9E9E9E),
                                    textAlign = TextAlign.Center,
                                )
                            )
                        }
                    }
                } else {
                    items(contentToDisplay) { user ->
                        ViewedUserItem(
                            user = user,
                            onClick = {
                                navController.navigate(
                                    Destination.ViewProfile.withArgs(
                                        user.phone,
                                        "false"
                                    )
                                )
                            }
                        )
                    }
                    if (state.value.isLoadingMore) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Color(0xFF24A85D))
                            }
                        }
                    }
                }
            }

            // Hiển thị error nếu có
            state.value.error?.let { error ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.4f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = error, color = Color.Red)
                }
            }

            // Debug logs
            LaunchedEffect(state.value.viewer, state.value.search, state.value.selectedTab) {
                Log.d("ViewedMeScreen", "Viewer state: ${state.value.viewer}")
                Log.d("ViewedMeScreen", "Search state: ${state.value.search}")
                Log.d("ViewedMeScreen", "Selected tab: ${state.value.selectedTab}")
                Log.d("ViewedMeScreen", "Viewer data content: ${state.value.viewer?.data?.content}")
                Log.d("ViewedMeScreen", "Search data content: ${state.value.search?.data?.content}")
            }
        }
    }
}

@Composable
fun ViewedUserItem(
    user: Viewer,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .border(1.dp, Color(0xFF24A85D), CircleShape)
                    .background(Color(0xFFFFFFFF))
            ) {
                Text(
                    text = user.name?.split(" ")?.lastOrNull()?.take(2)?.uppercase() ?: "UK",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF131313),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF24A85D))
                    .align(Alignment.TopEnd),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "V",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    lineHeight = 10.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = user.name ?: user.phone,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight(500),
                color = Color(0xFF131313)
            )
            Text(
                text = formatDateTime(context,user.viewedAt),
                style = TextStyle(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF595959)
                )
            )
        }
    }
}