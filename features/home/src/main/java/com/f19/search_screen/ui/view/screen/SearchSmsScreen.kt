package com.f19.search_screen.ui.view.screen

import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import coil.compose.AsyncImage
import com.f19.common.utils.SmsUtils.hasReadSmsPermission
import com.f19.common.utils.formatMessageTime
import com.f19.common.utils.openPermissionSetting
import com.f19.common.utils.requestReadSmsPermission
import com.f19.designsystem.components.MaxSizeColumn
import com.f19.designsystem.components.rememberSavableState
import com.f19.model.message.ConversationDomainEntity
import com.f19.resource.R
import com.f19.search_screen.ui.view.component.NoSearchBox
import com.f19.search_screen.ui.view.component.NoSearchResultState
import fzPoppins
import kotlin.math.max
import com.f19.l10n.R as L10nR

@Composable
internal fun SearchSmsScreen(
    paginatedConversation: LazyPagingItems<ConversationDomainEntity>,
    searchQuery: String,
    navigateToChatScreen: (ConversationDomainEntity) -> Unit,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val hasReadSmsPermission = rememberSavableState { hasReadSmsPermission(context) }
    val smsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasReadSmsPermission.value = granted
        if (granted) {
            paginatedConversation.refresh()
        }
    }

    DisposableEffect(Unit) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val isGrantedReadSmsPermission = hasReadSmsPermission(context)
                if (isGrantedReadSmsPermission != hasReadSmsPermission.value) {
                    hasReadSmsPermission.value = isGrantedReadSmsPermission
                    paginatedConversation.refresh()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    when {
        hasReadSmsPermission.value.not() -> NoSmsPermissionCTA {
            requestReadSmsPermission(
                activity = activity,
                launcher = smsPermissionLauncher,
                onShowRationale = context::openPermissionSetting
            )
        }

        paginatedConversation.loadState.isIdle && paginatedConversation.itemCount == 0 -> {
            if (searchQuery.isNotBlank())
                NoSearchResultState()
            else
                NoSearchBox()
        }

        else ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    count = paginatedConversation.itemCount,
                    key = paginatedConversation.itemKey { it.threadId }
                ) { index ->
                    paginatedConversation[index]?.let { result ->
                        MessageSearchResultItem(
                            result = result,
                            shouldShowDivider = index != 0,
                            searchQuery = searchQuery,
                            onItemClick = {
                                navigateToChatScreen(result)
                            }
                        )
                    }
                }
            }
    }
}

@Composable
internal fun MessageSearchResultItem(
    result: ConversationDomainEntity,
    shouldShowDivider: Boolean,
    searchQuery: String,
    onItemClick: () -> Unit,
) {
    val context = LocalContext.current

    val formattedTime = remember(result.date) {
        formatMessageTime(result.date, context)
    }

    val highlightedContactName = remember(result.contactName, result.address, searchQuery) {
        createHighlightedText(result.contactName.ifBlank { result.address }, searchQuery.trim())
    }

    val highlightedSnippet = remember(result.snippet, searchQuery) {
        createTruncatedHighlightedText(result.snippet, searchQuery.trim())
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onItemClick),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        ),
        shape = RectangleShape
    ) {
        if (shouldShowDivider)
            HorizontalDivider(
                modifier = Modifier.padding(start = 84.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
            )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = result.avatarUri?.takeIf { it.isNotBlank() },
                contentDescription = stringResource(com.f19.l10n.R.string.searchSmsScreen_contentDescription_avatar),
                placeholder = painterResource(id = R.drawable.avatar_placeholder),
                error = painterResource(id = R.drawable.avatar_placeholder),
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape),
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = highlightedContactName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1F2A37),
                    fontFamily = fzPoppins,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = highlightedSnippet,
                    fontSize = 12.sp,
                    color = Color(0xFF71717A),
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontFamily = fzPoppins,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = formattedTime,
                fontSize = 12.sp,
                fontFamily = fzPoppins,
                color = Color(0x66000000)
            )
        }
    }
}

@Composable
private fun NoSmsPermissionCTA(
    onClick: () -> Unit,
) {
    MaxSizeColumn(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(30.dp))
        Image(
            painter = painterResource(
                id = R.drawable.img_lock_message
            ),
            contentDescription = null,
            contentScale = ContentScale.Crop,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(L10nR.string.search_searchSms_noPermissionCTA_title),
            style = TextStyle(
                fontSize = 18.75.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(600),
                color = Color(0xFF4A4A4A),

                textAlign = TextAlign.Center,
            )
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(L10nR.string.search_searchSms_noPermissionCTA_subtitle),
            style = TextStyle(
                fontSize = 14.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = Color(0xFF9E9E9E),

                textAlign = TextAlign.Center,
            )
        )

        Button(
            onClick = onClick,
            shape = RoundedCornerShape(100.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0x0D000000),
                contentColor = Color(0xFF24A85D)
            ),
        ) {
            Text(
                text = stringResource(L10nR.string.search_searchSms_noPermissionCTA_action),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

private fun createHighlightedText(
    text: String,
    searchQuery: String,
    highlightColor: Color = Color(0xFF24A85D),
): AnnotatedString {
    if (searchQuery.isEmpty()) {
        return AnnotatedString(text)
    }

    return buildAnnotatedString {
        var startIndex = 0
        val lowercaseText = text.lowercase()
        val lowercaseQuery = searchQuery.lowercase()

        while (startIndex < text.length) {
            val matchIndex = lowercaseText.indexOf(lowercaseQuery, startIndex)
            if (matchIndex == -1) {
                append(text.substring(startIndex))
                break
            }

            append(text.substring(startIndex, matchIndex))

            withStyle(style = SpanStyle(color = highlightColor)) {
                append(text.substring(matchIndex, matchIndex + searchQuery.length))
            }

            startIndex = matchIndex + searchQuery.length
        }
    }
}

private fun createTruncatedHighlightedText(
    text: String,
    searchQuery: String,
    maxContextChars: Int = 20,
    highlightColor: Color = Color(0xFF24A85D),
): AnnotatedString {
    if (searchQuery.isEmpty()) {
        return AnnotatedString(text)
    }

    val lowercaseText = text.lowercase()
    val lowercaseQuery = searchQuery.lowercase()
    val matchIndex = lowercaseText.indexOf(lowercaseQuery)

    if (matchIndex == -1) {
        return AnnotatedString(text)
    }

    val startContext = max(0, matchIndex - maxContextChars)
    val needsLeadingEllipsis = startContext > 0

    val truncatedText = if (needsLeadingEllipsis) {
        "..." + text.substring(startContext)
    } else {
        text
    }

    return createHighlightedText(truncatedText, searchQuery, highlightColor)
}
