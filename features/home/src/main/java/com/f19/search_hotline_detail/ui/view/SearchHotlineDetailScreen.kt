package com.f19.search_hotline_detail.ui.view


import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.call.extensions.openOnGoogleSearch
import com.f19.call.extensions.shareNativeModel
import com.f19.call_ui_handle.view.CallUiHandle
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.designsystem.components.appbar.TopBarCustom
import com.f19.designsystem.components.card.InfoListCard
import com.f19.designsystem.components.card.InfoListItem
import com.f19.model.response.HotlineInfo
import com.f19.model.response.SearchHotlineDomainEntity
import com.f19.resource.R
import com.f19.search_hotline_detail.ui.viewmodel.SearchHotlineDetailViewModel
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchHotlineDetailScreen(
    hotlineInfo: SearchHotlineDomainEntity.HotlineInfoDomainEntity?,
    onBackPressed: () -> Unit,
) {
    LocalBottomNavigationVisibility.current.value = false

    val viewModel = hiltViewModel<SearchHotlineDetailViewModel>()
    val context = LocalContext.current

    LaunchedEffect(hotlineInfo) {
        viewModel.init(hotlineInfo)
    }

    val uiState by viewModel.state.collectAsState()

    val shareHotlineBody = stringResource(com.f19.l10n.R.string.searchHotlineDetailScreen_shareHotlineBody, hotlineInfo?.number ?: "", hotlineInfo?.name ?: "")
    val shareHotlineTitle = stringResource(com.f19.l10n.R.string.searchHotlineDetailScreen_shareHotlineTitle)

    if (uiState.showCallUiHandle) {
        CallUiHandle(
            phoneNumber = hotlineInfo?.number ?: "",
            onDismiss = { viewModel.onCallUiHandleDismiss() },
        )
    }

    Scaffold(
        topBar = {
            TopBarCustom(
                title = stringResource(com.f19.l10n.R.string.searchHotlineDetailScreen_title),
                titleStyle = TextStyle(
                    fontSize = 18.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(500),
                    color = Color(0xFF333333),
                    letterSpacing = 0.25.sp,
                ),
                iconColor = Color.Black,
                iconPainter = painterResource(id = R.drawable.ic_back),
                iconContentDescription = stringResource(com.f19.l10n.R.string.searchHotlineDetailScreen_back),
                onIconClick = onBackPressed
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Color.White)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.size(18.dp))
            Icon(
                painter = painterResource(id = R.drawable.ic_call_test),
                contentDescription = null,
                modifier = Modifier.size(96.dp),
                tint = Color.Gray,
            )
            Spacer(modifier = Modifier.size(16.dp))
            Text(
                text = hotlineInfo?.name ?: "...",
                style = TextStyle(
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(700),
                    color = Color(0xFF131313),
                    textAlign = TextAlign.Center,
                )
            )
            Spacer(modifier = Modifier.size(24.dp))
            InfoListCard(
                items = listOf(
                    InfoListItem(stringResource(com.f19.l10n.R.string.searchHotlineDetailScreen_hotlineNumber), hotlineInfo?.number ?: "..."),
                    InfoListItem(stringResource(com.f19.l10n.R.string.searchHotlineDetailScreen_hotlineName), hotlineInfo?.name ?: "..."),
                    InfoListItem(stringResource(com.f19.l10n.R.string.searchHotlineDetailScreen_classification), hotlineInfo?.classification ?: "..."),
                    InfoListItem(stringResource(com.f19.l10n.R.string.searchHotlineDetailScreen_phoneType), hotlineInfo?.phone_type ?: "..."),
                    InfoListItem(stringResource(com.f19.l10n.R.string.searchHotlineDetailScreen_type), hotlineInfo?.type ?: "..."),
                    InfoListItem(stringResource(com.f19.l10n.R.string.searchHotlineDetailScreen_spamScore), hotlineInfo?.spam_score?.toString() ?: "...")
                ),
                titleTextStyle = TextStyle(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF595959),
                ),
                valueTextStyle = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF131313),
                )
            )
            Spacer(Modifier.size(8.dp))

            // Card 2: Báo cáo
            InfoListCard(
                items = listOf(
                    InfoListItem(
                        title = stringResource(com.f19.l10n.R.string.searchHotlineDetailScreen_report),
                        value = stringResource(com.f19.l10n.R.string.searchHotlineDetailScreen_reportCount, 0),
                        trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                        onClick = { /* xử lý click */ }
                    )
                ),
                titleTextStyle = TextStyle(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF595959),
                ),
                valueTextStyle = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(500),
                    color = Color(0xFF131313),
                )
            )

            Spacer(Modifier.size(8.dp))

            // Card 3: Hành động
            InfoListCard(
                items = listOf(
                    InfoListItem(
                        title = stringResource(com.f19.l10n.R.string.searchHotlineDetailScreen_callHotline),
                        leadingIcon = painterResource(id = R.drawable.ic_call),
                        trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                        onClick = viewModel::callHandle
                    ),
                    InfoListItem(
                        title = stringResource(com.f19.l10n.R.string.searchHotlineDetailScreen_searchOnWeb),
                        leadingIcon = painterResource(id = R.drawable.ic_web_search),
                        trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                        onClick = {
                            context.openOnGoogleSearch(hotlineInfo?.number ?: "")
                        }
                    ),
                    InfoListItem(
                        title = stringResource(com.f19.l10n.R.string.searchHotlineDetailScreen_shareHotline),
                        leadingIcon = painterResource(id = R.drawable.ic_share),
                        trailingIcon = painterResource(id = R.drawable.ic_arrow_right),
                        onClick = {
                            context.shareNativeModel(
                                body = shareHotlineBody,
                                title = shareHotlineTitle
                            )
                        }
                    )
                ),
                titleTextStyle = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(500),
                    color = Color(0xFF131313),
                    textAlign = TextAlign.Center,
                )
            )
            Spacer(Modifier.size(40.dp))
        }
    }
}