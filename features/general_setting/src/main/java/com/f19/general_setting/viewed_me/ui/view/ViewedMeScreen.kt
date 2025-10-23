package com.f19.general_setting.viewed_me.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import coil.compose.AsyncImage
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.common.utils.AvatarColorUtils
import com.f19.common.utils.formatDateTime
import com.f19.designsystem.components.pull_refresh.CustomPullToRefreshBox
import com.f19.designsystem.components.rememberDerivedState
import com.f19.general_setting.viewed_me.ui.ViewedMeTab
import com.f19.general_setting.viewed_me.ui.viewmodel.ViewedMeViewModel
import com.f19.model.ViewProfileArgs
import com.f19.model.response.ViewerItemDomainEntity
import com.f19.resource.R
import fzPoppins
import com.f19.l10n.R as L10nR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewedMeScreen(
    onBackPress: () -> Unit,
    navigateToViewProfile: (ViewProfileArgs) -> Unit,
    isSearchMe: Boolean,
) {
    LocalBottomNavigationVisibility.current.value = false

    val viewModel: ViewedMeViewModel = hiltViewModel()
    val viewedMePaginated = viewModel.paginatedViewedMe.collectAsLazyPagingItems()
    val searchedMePaginated = viewModel.paginatedSearchedMe.collectAsLazyPagingItems()
    val selectedTab = viewModel.selectedTab.collectAsStateWithLifecycle()

    val viewedMeLazyListState = rememberLazyListState()
    val searchedMeLazyListState = rememberLazyListState()

    val isRefreshing = rememberDerivedState {
        when (selectedTab.value) {
            ViewedMeTab.VIEWED -> viewedMePaginated.loadState.refresh is LoadState.Loading
            ViewedMeTab.SEARCHED -> searchedMePaginated.loadState.refresh is LoadState.Loading
        }
    }

    val selectedTabIndex = rememberDerivedState { selectedTab.value.ordinal }
    val onSelectTab: (Int) -> Unit = remember {
        { index ->
            val tab = ViewedMeTab.entries.getOrNull(index) ?: ViewedMeTab.VIEWED
            viewModel.onSelectTab(tab)
        }
    }

    LaunchedEffect(Unit){
        viewModel.setupTab(isSearchMe)
    }

    CustomPullToRefreshBox(
        isRefreshing = isRefreshing.value,
        onRefresh = {
            when (selectedTab.value) {
                ViewedMeTab.VIEWED -> viewedMePaginated.refresh()
                ViewedMeTab.SEARCHED -> searchedMePaginated.refresh()
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .safeDrawingPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackPress) {
                    Icon(
                        painter = painterResource(id = R.drawable.arrow_back),
                        contentDescription = "Back",
                        modifier = Modifier.size(16.dp)
                    )
                }

                Text(
                    text = stringResource(id = L10nR.string.vm_who_is_following_me),
                    style = TextStyle(
                        fontSize = 18.sp,
                        lineHeight = 18.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500),
                        color = Color(0xFF333333),

                        letterSpacing = 0.25.sp,
                    )
                )
            }
            HorizontalDivider(
                color = Color(0x0D000000)
            )
            TabRow(
                modifier = Modifier.fillMaxWidth(),
                selectedTabIndex = selectedTabIndex.value,
                containerColor = Color.Transparent,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier
                            .tabIndicatorOffset(tabPositions[selectedTabIndex.value]),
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
                ViewedMeTab.entries.forEachIndexed { index, tab ->
                    Tab(
                        selected = index == selectedTabIndex.value,
                        onClick = {
                            onSelectTab(index)
                        },
                        selectedContentColor = Color(0xFF24A85D),
                        unselectedContentColor = Color(0xFF595959)
                    ) {
                        Text(
                            text = stringResource(id = tab.tabNameStringRes),
                            style = TextStyle(
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(500),
                                color = Color(0xFF24A85D),
                            ),
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp)
                        )
                    }
                }
            }

            when (selectedTab.value) {
                ViewedMeTab.VIEWED -> {
                    LazyColumn(
                        state = viewedMeLazyListState,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(
                            count = viewedMePaginated.itemCount,
                            key = viewedMePaginated.itemKey { it.userId + (it.timestamp) }
                        ) {
                            viewedMePaginated[it]?.let { user ->
                                ViewedUserItem(
                                    user = user,
                                    onClick = {
                                        user.phone.let { phone ->
                                            navigateToViewProfile(
                                                ViewProfileArgs(
                                                    phone,
                                                    "",
                                                    false
                                                )
                                            )
                                        }
                                    }
                                )
                            }
                        }

                        if (viewedMePaginated.loadState.append == LoadState.Loading) {
                            item(
                                key = "load_more",
                            ) {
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

                        if (viewedMePaginated.loadState.isIdle && viewedMePaginated.itemCount == 0) {
                            item {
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
                                        text = stringResource(id = L10nR.string.vm_title_no_action),
                                        style = TextStyle(
                                            fontSize = 18.75.sp,
                                            fontWeight = FontWeight(600),
                                            color = Color(0xFF4A4A4A),
                                            textAlign = TextAlign.Center,
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = stringResource(id = L10nR.string.vm_subtitle_no_action),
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

                ViewedMeTab.SEARCHED -> {
                    LazyColumn(
                        state = searchedMeLazyListState,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(
                            count = searchedMePaginated.itemCount,
                            key = searchedMePaginated.itemKey { it.userId + it.timestamp }
                        ) {
                            searchedMePaginated[it]?.let { user ->
                                ViewedUserItem(
                                    user = user,
                                    onClick = {
                                        user.phone?.let { phone ->
                                            navigateToViewProfile(
                                                ViewProfileArgs(
                                                    phone,
                                                    "",
                                                    false
                                                )
                                            )
                                        }
                                    }
                                )
                            }
                        }

                        if (searchedMePaginated.loadState.append == LoadState.Loading) {
                            item(
                                key = "load_more",
                            ) {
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

                        if (searchedMePaginated.loadState.isIdle && searchedMePaginated.itemCount == 0) {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillParentMaxHeight()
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
                                        text = stringResource(id = L10nR.string.vm_title_no_action),
                                        style = TextStyle(
                                            fontSize = 18.75.sp,
                                            fontWeight = FontWeight(600),
                                            color = Color(0xFF4A4A4A),
                                            textAlign = TextAlign.Center,
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = stringResource(id = L10nR.string.vm_subtitle_no_action),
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
}

@Composable
fun ViewedUserItem(
    user: ViewerItemDomainEntity,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        if (user.avatarUrl.isNotEmpty()) {
            AsyncImage(
                model = user.avatarUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape),
                placeholder = painterResource(R.drawable.avatar_placeholder),
                error = painterResource(R.drawable.avatar_placeholder),
            )
        } else {
            val firstLetter = user.name?.firstOrNull() ?: 'A'
            val avatarColor = AvatarColorUtils.getAvatarColorForLetter(firstLetter)
            val textColor = AvatarColorUtils.getAvatarTextColorForLetter(firstLetter)

            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(avatarColor)
            ) {
                Text(
                    text = user.name.first().uppercase() ?: "A",
                    fontSize = 18.sp,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = textColor,
                    ),
                    color = textColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.height(50.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = user.name.ifBlank { user.phone.ifBlank { "Unknown" } },
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight(500),
                    color = Color(0xFF131313),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = formatDateTime(context, user.timestamp),
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight(400),
                        color = Color(0xFF595959)
                    )
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            HorizontalDivider(
                color = Color(0x0A000000),
                thickness = 1.dp
            )
        }
    }
}