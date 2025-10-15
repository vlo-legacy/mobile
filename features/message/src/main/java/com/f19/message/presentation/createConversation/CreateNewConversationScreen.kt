package com.f19.message.presentation.createConversation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.designsystem.components.MaxSizeBox
import com.f19.designsystem.components.MaxSizeColumn
import com.f19.designsystem.components.MaxWidthRow
import com.f19.designsystem.extensions.outsideClickHideKeyboard
import com.f19.resource.R
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateNewConversationScreen(
    onContactClicked: (SmsContactItem) -> Unit,
    onBackPressed: () -> Unit
) {
    LocalBottomNavigationVisibility.current.value = false

    val focusManager = LocalFocusManager.current
    val viewModel = hiltViewModel<CreateNewConversationViewModel>()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(id = com.f19.l10n.R.string.createMessage_topBarTittle),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = fzPoppins,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            if (uiState.value.searchText.isNotEmpty() && uiState.value.searchText.all { it.isDigit() }) {
                FloatingActionButton(
                    onClick = {
                        val threadId = viewModel.getThreadId(phoneNumber = uiState.value.searchText)
                        onContactClicked(
                            SmsContactItem(threadId = threadId, address = uiState.value.searchText)
                        )
                    },
                    shape = CircleShape,
                    containerColor = Color(0xff24A85D),
                    modifier = Modifier
                        .padding(16.dp)
                        .size(51.dp),
                    elevation = FloatingActionButtonDefaults.elevation()
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.check),
                        contentDescription = "",
                        modifier = Modifier
                            .size(width = 26.dp, height = 22.dp),
                        tint = Color.White
                    )
                }
            }
        },
    ) { paddingValues ->
        MaxSizeColumn(
            modifier = Modifier
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .outsideClickHideKeyboard()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        focusManager.clearFocus()
                    })
                }
        ) {
            OutlinedTextField(
                value = uiState.value.searchText,
                onValueChange = { viewModel.updateSearchText(it) },
                placeholder = {
                    Text(
                        stringResource(id = com.f19.l10n.R.string.searchTextField_textHint),
                        color = Color.Gray,
                        fontSize = 16.sp,
                        fontFamily = fzPoppins,
                        )
                },
                leadingIcon = {
                    Text(
                        text = stringResource(id = com.f19.l10n.R.string.searchTextField_toLabel),
                        fontSize = 16.sp,
                        color = Color(0xFF333333),
                        modifier = Modifier.padding(start = 20.dp, end = 16.dp),
                        fontFamily = fzPoppins,
                        )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                singleLine = true,
                shape = RoundedCornerShape(50)
            )

            Spacer(modifier = Modifier.height(8.dp))


//            Card(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(horizontal = 16.dp)
//                    .noRippleClickable{ focusManager.clearFocus() },
//                colors = CardDefaults.cardColors(
//                    containerColor = Color(0xFFD0FECF)
//                ),
//                shape = RoundedCornerShape(50.dp),
//                onClick = {}
//            ) {
//                MaxWidthRow(
//                    modifier = Modifier
//                        .padding(vertical = 8.dp, horizontal = 16.dp),
//                    verticalAlignment = Alignment.CenterVertically,
//                    horizontalArrangement = Arrangement.Center
//                ) {
//                    Icon(
//                        painterResource(id = R.drawable.ic_message_add_group),
//                        contentDescription = "",
//                        tint = Color(0xFF15603E),
//                        modifier = Modifier.size(24.dp)
//                    )
//                    Spacer(modifier = Modifier.width(12.dp))
//                    Text(
//                        text = stringResource(id = com.f19.l10n.R.string.createGroupButton_title),
//                        fontSize = 14.sp,
//                        color = Color(0xFF15603E),
//                        fontWeight = FontWeight.Medium
//                    )
//                }
//            }
//
//            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.value.isLoading) {
                MaxSizeBox(
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier.pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = {
                                focusManager.clearFocus()
                            }
                        ) { _, _ -> }
                    }
                ) {
                    if (uiState.value.searchText.isEmpty()) {
                        uiState.value.groupedContacts?.forEach { (section, contactsInSection) ->
                            item {
                                Text(
                                    text = section,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = fzPoppins,
                                    color = Color(0xFF606060),
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }

                            items(contactsInSection) { contact ->
                                ContactRow(
                                    contact = contact,
                                    onClick = {
                                        onContactClicked(contact)
                                    }
                                )
                            }
                        }
                    } else {
                        uiState.value.filteredContacts.forEach { contact ->
                            item {
                                ContactRow(
                                    contact = contact,
                                    onClick = {
                                        onContactClicked(contact)
                                    }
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
fun ContactRow(
    contact: SmsContactItem,
    onClick: () -> Unit
) {
    MaxWidthRow(
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (contact.avatarUri.isNotBlank()) {
            AsyncImage(
                model = contact.avatarUri,
                contentDescription = "",
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
            )
        } else {
            val (backgroundColor, textColor) = remember(contact.name) {
                getRandomColorPair(contact.name)
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(backgroundColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = contact.name.firstOrNull()?.uppercase() ?: "",
                    color = textColor,
                    fontSize = 16.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = contact.name,
                fontSize = 16.sp,
                fontFamily = fzPoppins,
                color = Color(0xFF131313)
            )
            if (contact.address.isNotEmpty()) {
                Text(
                    text = contact.address,
                    fontSize = 12.sp,
                    fontFamily = fzPoppins,
                    color = Color.Gray
                )
            }
        }
    }
}

fun getRandomColorPair(name: String): Pair<Color, Color> {
    val colorPairs = listOf(
        Pair(Color(0xFFBBEFF1), Color(0xFF1D6D80)),
        Pair(Color(0xFFFFE7BB), Color(0xFFCB631E)),
        Pair(Color(0xFFD3F1BB), Color(0xFF2F8313)),
        Pair(Color(0xFFF7D0D0), Color(0xFF996D5B)),
    )

    val index = kotlin.math.abs(name.hashCode()) % colorPairs.size
    return colorPairs[index]
}