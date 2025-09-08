package com.f19.general_setting.black_list_account_number.ui.view

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.f19.common.constants.Destination
import com.f19.designsystem.components.MaxWidthColumn
import com.f19.designsystem.components.MaxWidthRow
import com.f19.designsystem.components.encode.encodeUrl
import com.f19.designsystem.constants.AppConstants.BackEndProfileAvaUrl
import com.f19.designsystem.constants.DeviceUtils
import com.f19.general_setting.black_list_account_number.ui.event.BlackListEvent
import com.f19.general_setting.black_list_account_number.ui.viewmodel.BlackListViewModel
import com.f19.model.response.AccountBlockedDomain
import com.f19.resource.R
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import fzPoppins
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlackListScreen(
    navController: NavController,
    viewModel: BlackListViewModel
) {
    val state by viewModel.state.collectAsState()
    var showDialog by remember { mutableStateOf<AccountBlockedDomain?>(null) }
    val swipeRefreshState = rememberSwipeRefreshState(isRefreshing = state.isLoading)
    val lazyListState = rememberLazyListState()
    val context = LocalContext.current

    LaunchedEffect(state.error) {
        state.error?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            // Reset error sau khi hiển thị
            viewModel.onEvent(BlackListEvent.Refresh)
        }
    }

    // Trigger refresh when swiping down
    LaunchedEffect(swipeRefreshState.isRefreshing) {
        if (swipeRefreshState.isRefreshing) {
            viewModel.onEvent(BlackListEvent.Refresh)
            swipeRefreshState.isRefreshing = false
        }
    }

    // Detect when user scrolls to the bottom to load more
    LaunchedEffect(lazyListState) {
        snapshotFlow { lazyListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastVisibleItemIndex ->
                val totalItems = lazyListState.layoutInfo.totalItemsCount
                if (lastVisibleItemIndex == totalItems - 1 && state.hasMore && !state.isLoadingMore) {
                    viewModel.onEvent(BlackListEvent.LoadMore)
                }
            }
    }

    SwipeRefresh(
        state = swipeRefreshState,
        onRefresh = { swipeRefreshState.isRefreshing = true },
        modifier = Modifier.fillMaxSize()
    ) {
        Scaffold(
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        viewModel.onEvent(BlackListEvent.AddBlackList(navController))
                    },
                    shape = CircleShape,
                    containerColor = Color(0xff24A85D),
                    modifier = Modifier.size(51.dp),
                    elevation = FloatingActionButtonDefaults.elevation()
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Thêm mới",
                        tint = Color.White,
                        modifier = Modifier.size(25.dp)
                    )
                }
            },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(id = com.f19.l10n.R.string.bl_titile_app),
                            style = TextStyle(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF333333)
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color(0xFF333333)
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
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    if (state.blockedAccounts.isEmpty() && !state.isLoadingMore) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 100.dp), // hoặc centerVertically nếu muốn
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.empty_blacklist),
                                    contentDescription = null,
                                    modifier = Modifier.size(width = 234.dp, height = 187.dp)
                                )
                            }
                        }
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 48.dp, vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = stringResource(id = com.f19.l10n.R.string.bl_empty_list),
                                    style = TextStyle(
                                        fontSize = 18.75.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight.SemiBold, // hoặc FontWeight(600)
                                        color = Color(0xFF4A4A4A),
                                        textAlign = TextAlign.Center
                                    )
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = stringResource(id = com.f19.l10n.R.string.bl_subtitle_empty_list),
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight.Normal, // hoặc FontWeight(400)
                                        color = Color(0xFF9E9E9E),
                                        textAlign = TextAlign.Center
                                    )
                                )
                            }
                        }

                    } else {
                        items(state.blockedAccounts, key = { it.id }) { account ->
                            CustomSwipeToDismissItem(
                                navController = navController,
                                account = account,
                                onEdit = {
                                    viewModel.onEvent(
                                        BlackListEvent.OnEditClick(
                                            account.id,
                                            account.bankCode,
                                            account.accountName,
                                            account.accountNumber,
                                            navController
                                        )
                                    )
                                },
                                onDelete = { showDialog = account }
                            )
                        }

                        item {
                            Spacer(Modifier.height(DeviceUtils.navigationBarHeight() + 40.dp))
                        }

                        if (state.isLoadingMore) {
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

            }
        }

        if (showDialog != null) {
            ConfirmDeleteBlacklistBankDialog(
                onDismiss = { showDialog = null },
                onConfirm = {
                    viewModel.onEvent(BlackListEvent.DeleteAccount(showDialog!!.id))
                    showDialog = null
                }

            )
        }
    }
}

@SuppressLint("AutoboxingStateCreation")
@OptIn(ExperimentalMaterialApi::class)
@Composable
fun CustomSwipeToDismissItem(
    account: AccountBlockedDomain,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    navController: NavController,
) {
    val density = LocalDensity.current
    var offsetX by remember { mutableFloatStateOf(0f) }
    val maxSwipeOffset = with(density) { 128.dp.toPx() }
    val swipeThreshold = maxSwipeOffset * 0.25f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .height(64.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(Color.White)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = {
                        onEdit()
                        offsetX = 0f
                    },
                    modifier = Modifier
                        .width(64.dp)
                        .height(64.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8D82B)),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(0.dp),
                    enabled = offsetX < 0f && offsetX <= -swipeThreshold
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_pencil),
                            contentDescription = "Sửa tên",
                            contentScale = ContentScale.Fit,
                            colorFilter = ColorFilter.tint(Color.White),
                            modifier = Modifier
                                .size(24.dp)
                                .align(Alignment.CenterHorizontally)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(id = com.f19.l10n.R.string.bl_edit_name),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
                Button(
                    onClick = {
                        onDelete()
                        offsetX = 0f
                    },
                    modifier = Modifier
                        .width(64.dp)
                        .height(64.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE82B2E)),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(0.dp),
                    enabled = offsetX < 0f && offsetX <= -swipeThreshold
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_delete),
                            contentDescription = "Xoá",
                            contentScale = ContentScale.Fit,
                            colorFilter = ColorFilter.tint(Color.White),
                            modifier = Modifier
                                .size(24.dp)
                                .align(Alignment.CenterHorizontally)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(id = com.f19.l10n.R.string.bl_remove),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .height(64.dp)
                .background(Color.White)
                .clickable(onClick = {
                    navController.navigate(
                        Destination.DetailBlackList.withArgs(
                            account.id,
                            account.bankName,
                            account.countryName,
                            account.accountName,
                            account.accountNumber,
                            account.bankCode,
                            encodeUrl(account.bankImageUrl),
                        )
                    )
                })
                .draggable(
                    state = rememberDraggableState { delta ->
                        val newOffset = offsetX + delta
                        offsetX = newOffset.coerceIn(-maxSwipeOffset, 0f)
                    },
                    orientation = Orientation.Horizontal,
                    onDragStopped = {
                        if (offsetX < -swipeThreshold) {
                            // Maintain swiped state for action selection
                        } else {
                            offsetX = 0f
                        }
                    }
                )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(bottom = 16.dp)
            ) {
                Spacer(modifier = Modifier.width(16.dp))
                Box(
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = Color(0x0A000000),
                            shape = RoundedCornerShape(size = 48.dp)
                        )
                        .size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data("${BackEndProfileAvaUrl}${account.bankImageUrl}")
                            .crossfade(true)
                            .build(),
                        contentDescription = "Cờ quốc gia",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = account.accountName,
                        style = TextStyle(
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight(500),
                            color = Color(0xFF131313)
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${account.bankCode} • ${account.accountNumber}",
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
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ConfirmDeleteBlacklistBankDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ),
        modifier = Modifier
            .padding(horizontal = 6.dp)
    ) {
        MaxWidthColumn(
            modifier = Modifier
                .background(
                    Color.White,
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(
                    vertical = 10.dp,
                    horizontal = 20.dp
                )
        ) {
            Text(
                text = stringResource(id = com.f19.l10n.R.string.bl_remove_account),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF333333)
                )
            )

            Spacer(Modifier.height(5.dp))

            Text(
                text = stringResource(id = com.f19.l10n.R.string.bl_subtitile_remove_account),
                style = TextStyle(
                    fontSize = 12.sp,
                    color = Color(0xB2000000)
                )
            )

            Spacer(Modifier.height(5.dp))

            MaxWidthRow(
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(100.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = Color(0x1A000000)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color(0xB2333333),
                    ),
                    contentPadding = PaddingValues(
                        vertical = 7.dp,
                        horizontal = 15.dp
                    )
                ) {
                    Text(
                        text = stringResource(id = com.f19.l10n.R.string.bl_no),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    )
                }

                Spacer(Modifier.width(6.dp))

                Button(
                    onClick = onConfirm,
                    shape = RoundedCornerShape(100.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0x33E23744),
                        contentColor = Color(0xFFE23744)
                    ),
                    contentPadding = PaddingValues(
                        vertical = 7.dp,
                        horizontal = 15.dp
                    )
                ) {
                    Text(
                        text = stringResource(id = com.f19.l10n.R.string.bl_remove_2),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    )
                }
            }
        }
    }
}