package com.f19.message.presentation.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onFirstVisible
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.designsystem.components.MaxSizeColumn
import com.f19.designsystem.components.MaxWidthBox
import com.f19.designsystem.components.MaxWidthRow
import com.f19.designsystem.components.rememberDerivedState
import com.f19.message.presentation.conversationList.ConversationItem
import com.f19.model.message.ConversationDomainEntity
import com.f19.l10n.R as L10nR
import com.f19.resource.R as ResourceR

@Composable
fun SearchConversationScreen(
    onBack: () -> Unit,
    navigateToChatScreen: (ConversationDomainEntity) -> Unit,
) {
    LocalBottomNavigationVisibility.current.value = false

    val viewModel: SearchMessageViewModel = hiltViewModel()

    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val lazyColumnState = rememberLazyListState()
    val paginatedConversation = viewModel.paginatedThread.collectAsLazyPagingItems()

    val searchText = viewModel.searchText.collectAsStateWithLifecycle()

    MaxSizeColumn(
        modifier = Modifier
            .background(color = Color.White)
            .safeDrawingPadding()
    ) {
        MaxWidthRow(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(end = 16.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    painter = painterResource(ResourceR.drawable.ic_back),
                    contentDescription = "",
                    modifier = Modifier.size(16.dp)
                )
            }

            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .onFirstVisible(500) {
                        focusRequester.requestFocus()
                    }
                    .focusRequester(focusRequester),
                placeholder = {
                    Text(
                        text = stringResource(id = L10nR.string.searchConversation_searchBar_hint),
                        fontSize = 16.sp,
                    )
                },
                value = searchText.value,
                onValueChange = viewModel::onSearchTextChange,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        focusManager.clearFocus()
                    }
                ),
                singleLine = true,
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = ResourceR.drawable.ic_search),
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                },
                trailingIcon = {
                    if (searchText.value.text.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchTextChange(TextFieldValue()) }) {
                            Icon(
                                imageVector = ImageVector.vectorResource(id = ResourceR.drawable.ic_clear_text),
                                contentDescription = "",
                                tint = Color.Unspecified
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(100.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF24A85D),
                    unfocusedBorderColor = Color(0x0A000000)
                )
            )
        }

        if (paginatedConversation.itemCount == 0 && paginatedConversation.loadState.refresh is LoadState.NotLoading && searchText.value.text.isNotEmpty())
            EmptyResultState()
        else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = lazyColumnState
            ) {
                items(
                    count = paginatedConversation.itemCount,
                    key = paginatedConversation.itemKey { it.threadId }
                ) { index ->
                    val shouldShowDivider = rememberDerivedState(index) {
                        paginatedConversation.itemCount > 1 && index != 0
                    }
                    paginatedConversation[index]?.let { conversation ->
                        ConversationItem(
                            conversation = conversation,
                            shouldShowDivider = shouldShowDivider.value,
                            onClick = {
                                navigateToChatScreen(conversation)
                            },
                        )
                    }
                }

                if (paginatedConversation.loadState.append == LoadState.Loading) {
                    item(
                        key = "load_more"
                    ) {
                        MaxWidthBox(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .padding(
                                    vertical = 4.dp
                                )
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.height(40.dp),
                                color = Color.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyResultState() {
    MaxSizeColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = ResourceR.drawable.ic_empty_message),
            contentDescription = ""
        )

        Text(
            text = stringResource(id = L10nR.string.searchConversation_emptyState_description),
            fontSize = 16.sp,
            color = Color(0xFF4A4A4A),
            textAlign = TextAlign.Center,
        )
    }
}