package com.f19.search_screen.ui.view.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.model.response.SearchHotlineDomainEntity
import com.f19.resource.R
import com.f19.search_screen.ui.state.SearchScreenState
import com.f19.search_screen.ui.state.Seg
import com.f19.search_screen.ui.view.SearchDetailInfo
import com.f19.search_screen.ui.view.component.NoSearchBox
import com.f19.search_screen.ui.view.component.NoSearchResultState
import com.f19.search_screen.ui.view.component.SearchHistoryCard
import fzPoppins
import kotlin.math.abs

@Composable
fun SearchHotlineScreen(
    state: SearchScreenState,
    onSearchHotline: () -> Unit,
    onDeleteHistoryClick: () -> Unit,
    onDetail: (SearchDetailInfo?) -> Unit = {},
) {
    val keyboardManager = LocalSoftwareKeyboardController.current
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column {
            when {
                state.searchQuery.isEmpty() -> {
                    if (state.hotlineHistories.isNotEmpty()) {
                        Column {
                            Spacer(modifier = Modifier.height(20.dp))
                            Row {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_search_history),
                                    contentDescription = stringResource(com.f19.l10n.R.string.searchHotlineScreen_contentDescription_search),
                                    tint = Color.Unspecified,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(com.f19.l10n.R.string.searchHotlineScreen_recentSearch_title),
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(400),
                                        color = Color(0x99333333),

                                        textAlign = TextAlign.Center,
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight(),
                                verticalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                items(state.hotlineHistories) { hotlineHistories ->
                                    SearchHistoryCard(
                                        searchHistory = hotlineHistories,
                                        onDetail = { detailInfo -> onDetail(detailInfo) }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth(),  // tùy chỉnh padding phải
                                horizontalArrangement = Arrangement.End
                            ) {
                                Text(
                                    text = stringResource(com.f19.l10n.R.string.searchHotlineScreen_deleteHistory),
                                    style = TextStyle(
                                        fontSize = 12.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(400),
                                        color = Color(0xFF24A85D),

                                        textAlign = TextAlign.Right,
                                    ),
                                    modifier = Modifier
                                        .clickable(onClick = onDeleteHistoryClick)
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(30.dp))
                        NoSearchBox()
                    }
                }

                else -> {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(com.f19.l10n.R.string.searchHotlineScreen_vlo_title),
                        style = TextStyle(
                            fontSize = 14.sp,
                            lineHeight = 24.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xFFA1A1A1)
                        ),
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(Color(0xFFD0FECF))
                            .clickable {
                                keyboardManager?.hide()
                                onSearchHotline()
                            }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_search_vlo),
                                contentDescription = stringResource(com.f19.l10n.R.string.searchHotlineScreen_contentDescription_search),
                                tint = Color.Unspecified,
                            )

                            Spacer(modifier = Modifier.width(18.dp))

                            Text(
                                text = buildAnnotatedString {
                                    withStyle(style = SpanStyle(fontWeight = FontWeight(400))) {
                                        append(stringResource(com.f19.l10n.R.string.searchHotlineScreen_searchVlo_prefix))
                                    }
                                    withStyle(style = SpanStyle(fontWeight = FontWeight(500))) {
                                        append("\"${state.searchQuery}\"")
                                    }
                                    withStyle(style = SpanStyle(fontWeight = FontWeight(400))) {
                                        append(stringResource(com.f19.l10n.R.string.searchHotlineScreen_searchVlo_suffix))
                                    }
                                },
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontFamily = fzPoppins,
                                    color = Color(0xFF15603E),
                                )
                            )
                        }
                    }
                    if (state.searchHotlineResults.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(20.dp))
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.searchHotlineResults) { hotline ->
                                HotlineSearchResultItem(
                                    hotline = hotline,
                                    onItemClick = {
                                        onDetail(SearchDetailInfo.HotlineDetail(hotline))
                                    }
                                )
                            }
                        }
                    } else if (state.searchedSeg == Seg.HOTLINE){
                        NoSearchResultState()
                    }
                }
            }
        }
    }
}

@Composable
fun HotlineSearchResultItem(
    hotline: SearchHotlineDomainEntity.HotlineInfoDomainEntity,
    onItemClick: () -> Unit,
) {
    val avatarColor = getHotlineAvatarColor(hotline.name)
    val displayName = hotline.name.ifEmpty { stringResource(com.f19.l10n.R.string.searchHotlineScreen_noName) }
    val phoneNumber = hotline.number.ifEmpty { stringResource(com.f19.l10n.R.string.searchHotlineScreen_noNumber) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onItemClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(avatarColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = displayName.firstOrNull()?.uppercase() ?: stringResource(com.f19.l10n.R.string.searchHotlineScreen_defaultInitial),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Thông tin hotline
        Column(
            modifier = Modifier.weight(1f)
        ) {
            // Tên hotline
            Text(
                text = displayName,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = Color.Black,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Số điện thoại
            Text(
                text = phoneNumber,
                fontSize = 14.sp,
                color = Color.Gray,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )

            // Thông tin bổ sung
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Spam score
                if (hotline.spam_score > 0) {
                    Text(
                        text = stringResource(com.f19.l10n.R.string.searchHotlineScreen_spamScore, String.format("%.2f", hotline.spam_score)),
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontWeight = FontWeight(400),
                            color = if (hotline.spam_score < 0.1) Color(0xFF4CAF50) else Color(0xFFFF5722)
                        )
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Phone type
                if (hotline.phone_type.isNotEmpty()) {
                    Text(
                        text = when (hotline.phone_type) {
                            "1" -> stringResource(com.f19.l10n.R.string.searchHotlineScreen_phoneType_personal)
                            "2" -> stringResource(com.f19.l10n.R.string.searchHotlineScreen_phoneType_business)
                            "3" -> stringResource(com.f19.l10n.R.string.searchHotlineScreen_phoneType_hotline)
                            else -> stringResource(com.f19.l10n.R.string.searchHotlineScreen_phoneType_other)
                        },
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontWeight = FontWeight(400),
                            color = Color(0xFF24A85D)
                        )
                    )
                }
            }
        }

        // Icon hoặc badge
        if (hotline.type.isNotEmpty()) {
            if (hotline.type == "1") {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF4CAF50)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(com.f19.l10n.R.string.searchHotlineScreen_verified),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun getHotlineAvatarColor(name: String): Color {
    val colors = listOf(
        Color(0xFF1976D2), // Blue
        Color(0xFF388E3C), // Green
        Color(0xFFE91E63), // Pink
        Color(0xFFFF9800), // Orange
        Color(0xFF9C27B0), // Purple
        Color(0xFF00ACC1), // Cyan
        Color(0xFFFF5722), // Deep Orange
        Color(0xFF795548), // Brown
        Color(0xFF607D8B), // Blue Grey
        Color(0xFF3F51B5)  // Indigo
    )
    return colors[abs(name.hashCode()) % colors.size]
}