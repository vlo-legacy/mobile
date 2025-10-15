package com.f19.contact_to_favourite.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.contact_to_favourite.ui.event.ContactToFavouriteEvent
import com.f19.contact_to_favourite.ui.viewmodel.ContactToFavouriteViewModel
import com.f19.contacts.ui.view.components.ContactCard
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.resource.R
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactToFavouriteScreen(
    onBackPressed: () -> Unit,
) {
    LocalBottomNavigationVisibility.current.value = false

    val viewModel = hiltViewModel<ContactToFavouriteViewModel>()
    val snackbarViewModel = hiltViewModel<AppSnackbarViewModel>()
    val state by viewModel.state.collectAsState()
    val listState = rememberLazyListState()

    val successMessage by remember {
        derivedStateOf {
            state.success?.takeIf { it.isNotEmpty() }
        }
    }

    val errorMessage by remember {
        derivedStateOf {
            state.error?.takeIf { it.isNotEmpty() }
        }
    }

    LaunchedEffect(key1 = successMessage) {
        successMessage?.let { success ->
            snackbarViewModel.showSuccess(
                message = success,
            )
            viewModel.clearMessage()
        }
    }

    LaunchedEffect(key1 = errorMessage) {
        errorMessage?.let { errMsg ->
            snackbarViewModel.showError(
                message = errMsg,
            )
            viewModel.clearMessage()
        }
    }

    LoadingOverlay(isLoading = state.isLoading, title = stringResource(com.f19.l10n.R.string.contactToFavouriteScreen_loading)) {
        Scaffold(

        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .background(Color.White)
            ) {
                Spacer(modifier = Modifier.size(12.dp))
                TopBar(
                    onBackClick = onBackPressed,
                    viewModel = viewModel
                )
                Spacer(modifier = Modifier.size(8.dp))
                if(state.searchText.isEmpty()){
                    val groupedContacts = state.allContacts
                        .groupBy { contact ->
                            contact.name.firstOrNull()?.uppercaseChar() ?: '#'
                        }
                        .toSortedMap()

                    LazyColumn(
                        state = listState,
                    ) {
                        groupedContacts.forEach { (letter, contacts) ->
                            // Header chữ cái
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 20.dp, bottom = 12.dp)
                                ) {
                                    Text(
                                        text = letter.toString(),
                                        style = TextStyle(
                                            fontSize = 20.sp,
                                            lineHeight = 24.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(700),
                                            color = Color.Black,
                                        )
                                    )
                                }
                            }

                            // Danh sách liên hệ trong nhóm
                            items(contacts, key = { it.id }) { contact ->
                                ContactCard(
                                    contact,
                                    {
                                        viewModel.onEvent(ContactToFavouriteEvent.OnContactClick(contact))
                                    },
                                    isInVlo = false
                                )
                            }
                        }
                    }
                }else{
                    val groupedContacts = state.matchingContacts
                        .groupBy { contact ->
                            contact.name.firstOrNull()?.uppercaseChar() ?: '#'
                        }
                        .toSortedMap()
                    LazyColumn(
                        state = listState,
                    ) {
                        groupedContacts.forEach { (letter, contacts) ->
                            // Header chữ cái
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 20.dp, bottom = 12.dp)
                                ) {
                                    Text(
                                        text = letter.toString(),
                                        style = TextStyle(
                                            fontSize = 20.sp,
                                            lineHeight = 24.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(700),
                                            color = Color.Black,
                                        )
                                    )
                                }
                            }

                            // Danh sách liên hệ trong nhóm
                            items(contacts, key = { it.id }) { contact ->
                                ContactCardHighLight(
                                    contact,
                                    {
                                        viewModel.onEvent(ContactToFavouriteEvent.OnContactClick(contact))
                                    },
                                    state.searchText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TopBar(
    onBackClick: () -> Unit,
    viewModel: ContactToFavouriteViewModel
) {
    val state by viewModel.state.collectAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!state.isSearching) {
            // Icon quay lại
            Icon(
                painter = painterResource(id = R.drawable.ic_close),
                contentDescription = stringResource(com.f19.l10n.R.string.contactToFavouriteScreen_contentDescription_back),
                modifier = Modifier
                    .size(16.dp)
                    .clickable { 
                        viewModel.onEvent(ContactToFavouriteEvent.OnBackClick)
                        onBackClick() 
                    },
                tint = Color.Black
            )
            Spacer(modifier = Modifier.width(16.dp))

            // Title
            Text(
                text = stringResource(com.f19.l10n.R.string.contactToFavouriteScreen_title),
                style = TextStyle(
                    fontSize = 18.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(500),
                    color = Color(0xFF333333),
                    letterSpacing = 0.25.sp,
                ),
                modifier = Modifier.weight(1f),
            )

            // Icon search
            Icon(
                painter = painterResource(id = R.drawable.ic_search_history),
                contentDescription = stringResource(com.f19.l10n.R.string.contactToFavouriteScreen_contentDescription_search),
                modifier = Modifier
                    .size(24.dp)
                    .clickable { 
                        viewModel.onEvent(ContactToFavouriteEvent.OnSearchClick)
                    },
                tint = Color(0xFF24A85D)
            )
        } else {
            TextField(
                value = state.searchText,
                onValueChange = { text ->
                    viewModel.onEvent(ContactToFavouriteEvent.OnSearchTextChange(text))
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 40.dp).border(1.dp, Color.Gray, RoundedCornerShape(8.dp)),
                placeholder = { Text(stringResource(com.f19.l10n.R.string.contactToFavouriteScreen_searchPlaceholder)) },
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_back),
                        contentDescription = stringResource(com.f19.l10n.R.string.contactToFavouriteScreen_contentDescription_close),
                        modifier = Modifier.size(16.dp).clickable {
                            viewModel.onEvent(ContactToFavouriteEvent.OnSearchClose)
                        }
                    )
                },
                trailingIcon = {
                    if (state.searchText.isNotEmpty()) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_close),
                            contentDescription = stringResource(com.f19.l10n.R.string.contactToFavouriteScreen_contentDescription_clear),
                            modifier = Modifier.size((16.dp)).clickable {
                                viewModel.onEvent(ContactToFavouriteEvent.OnSearchClear)
                            }
                        )
                    }
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color.White,
                    errorContainerColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    errorIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(8.dp)
            )
        }
    }
}

