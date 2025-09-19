package com.f19.contacts.ui.view

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import coil.compose.AsyncImage
import com.f19.call.model.Events
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.contacts.ui.state.Seg
import com.f19.contacts.ui.view.components.AlphabetSidebar
import com.f19.contacts.ui.view.components.ContactCard
import com.f19.contacts.ui.viewmodel.ContactsScreenViewModel
import com.f19.designsystem.components.badge.NumberBadge
import com.f19.designsystem.components.rememberDerivedState
import com.f19.designsystem.extensions.outsideClickHideKeyboard
import com.f19.model.response.ReportedBankAccountDomainEntity
import com.f19.model.response.ReportedBankAccountDomainEntity.Classification
import com.f19.phone.ui.view.component.ConfirmBlockDialog
import com.f19.phone.ui.view.component.UnBlockDialog
import com.f19.phone.ui.view.component.blocked_contacts.BlockContactCard
import com.f19.report_bank_account.list_blacklist_bank_account.ListBlacklistBankAccountViewModel
import com.f19.resource.R
import fzPoppins
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import com.f19.l10n.R as L10nR

@Composable
fun ContactsScreen(
    navController: NavController,
    viewModel: ContactsScreenViewModel,
    snackbarViewModel: AppSnackbarViewModel
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    val selectedSeg = state.segFilter
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var showConfirmDialog by remember { mutableStateOf(false) }
    var showUnBlocDialog by remember { mutableStateOf(false) }

    val listReportOfBankAccountViewModel = hiltViewModel<ListBlacklistBankAccountViewModel>()
    val reportedBankAccountPaginated = listReportOfBankAccountViewModel.reportedBankAccountPaginated.collectAsLazyPagingItems()
    val reportUiModel by listReportOfBankAccountViewModel.uiModel.collectAsState()

    // Permission launcher để yêu cầu quyền danh bạ
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val hasReadContacts = results[android.Manifest.permission.READ_CONTACTS] == true
        val hasWriteContacts = results[android.Manifest.permission.WRITE_CONTACTS] == true

        if (hasReadContacts && hasWriteContacts) {
            // Gọi function để khởi tạo khi có quyền danh bạ
            viewModel.initWhenHasContactsPermissions()
        }
    }

    val chipLazyListState = rememberLazyListState()

    LaunchedEffect(selectedSeg) {
        val chipItems = listOf(Seg.MY_CONTACT, Seg.BLOCK_CONTACT, Seg.REPORTED_BANK_ACCOUNT)
        val selectedIndex = chipItems.indexOf(selectedSeg)

        if (selectedIndex >= 0) {
            chipLazyListState.animateScrollToItem(selectedIndex)
        }
    }

    LaunchedEffect(Unit) {
        EventBus.getDefault().register(object : Any() {

            @Subscribe
            fun onRefreshBlockedContacts(event: Events.RefreshBlockedContacts) {
                // Refresh danh sách blocked contacts khi có thay đổi
                viewModel.fetchBlockedContactsVlo()
            }

            @Subscribe
            fun onRefreshBlockedContacts(event: Events.RefreshContacts) {
                // Refresh danh sách contacts khi có thay đổi
                viewModel.getContacts()
            }
        })
    }

    if (showUnBlocDialog) {
        UnBlockDialog(
            title = state.selectBlockedNumber?.primaryPhone.toString(),
            onDismiss = { showUnBlocDialog = false },
            onConfirm = {
                viewModel.unblockPhone()
                showUnBlocDialog = false
            }
        )
    }

    if (showConfirmDialog) {
        ConfirmBlockDialog(
            onDismiss = { showConfirmDialog = false },
            onConfirm = {
                viewModel.blockSelected()
                showConfirmDialog = false
            }
        )
    }

    LaunchedEffect(state.blockSuccess) {
        if (state.blockSuccess) {
            state.blockSuccess.let { errMsg ->
                snackbarViewModel.showSuccess(
                    message = "Thêm số chặn thành công",
                )
            }
        }
    }

    LaunchedEffect(state.unblockSuccess) {
        if (state.unblockSuccess) {
            state.unblockSuccess.let { errMsg ->
                snackbarViewModel.showSuccess(
                    message = "Xóa số chặn thành công",
                )
            }
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (selectedSeg) {
                        Seg.BLOCK_CONTACT -> navController.navigate(Destination.BlockPhoneVlo.path)
                        Seg.MY_CONTACT -> navController.navigate(
                            Destination.AddContact.withArgs(
                                "",
                                "false"
                            )
                        )

                        Seg.REPORTED_BANK_ACCOUNT -> navController.navigate(Destination.AddBlacklistBankAccountScreen())
                    }

                },
                shape = CircleShape,
                containerColor = Color(0xff24A85D),
                modifier = Modifier.size(51.dp),
                elevation = FloatingActionButtonDefaults.elevation()
            ) {
                Icon(
                    painter = when (selectedSeg) {
                        Seg.REPORTED_BANK_ACCOUNT -> painterResource(id = R.drawable.ic_plus)
                        else -> {
                            painterResource(id = R.drawable.ic_add_contact_white)
                        }
                    },
                    contentDescription = "",
                    tint = Color.White,
                )
            }
        }
    ) { padding ->
        val keyboardController = LocalSoftwareKeyboardController.current
        Box(
            modifier = Modifier
                .fillMaxSize()
                .outsideClickHideKeyboard()
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = if (selectedSeg == Seg.REPORTED_BANK_ACCOUNT) reportUiModel.queryString else state.searchQuery,
                    onValueChange = { query ->
                        when (selectedSeg) {
                            Seg.REPORTED_BANK_ACCOUNT ->{
                                listReportOfBankAccountViewModel.onSearchQueryChange(query)
                            }
                            else->{
                               viewModel.onSearchQueryChange(query)
                           }
                        }

                    },
                    singleLine = true,
                    placeholder = {
                        Text(
                            maxLines = 1,
                            text = if(selectedSeg == Seg.REPORTED_BANK_ACCOUNT) stringResource(id = L10nR.string.contactScreen_searchBank_textHint)
                            else stringResource(id = L10nR.string.contactScreen_searchContact_textHint),
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0x66000000),

                                )
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            keyboardController?.hide()
                            viewModel.onSearchSubmit()
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    viewModel.clearSearch()
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_clear_text),
                                    contentDescription = "Clear",
                                    tint = Color.Unspecified,
                                )
                            }
                        }
                    },

                    shape = RoundedCornerShape(100.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF24A85D),
                        unfocusedBorderColor = Color(0x0A000000),
                    )
                )
                LazyRow(
                    state = chipLazyListState,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(
                        listOf(
                            Seg.MY_CONTACT to Pair(
                                if (state.searchQuery.isEmpty()) state.allContacts.size else state.filteredContacts.size,
                                context.getString(L10nR.string.contactScreen_filterCriteria_contact)
                            ),
                            Seg.BLOCK_CONTACT to Pair(
                                if (state.searchQuery.isEmpty()) state.blockContactsVlo.size else state.filteredBlockContacts.size,
                                context.getString(L10nR.string.contactScreen_filterCriteria_blockedContact)
                            ),
                            Seg.REPORTED_BANK_ACCOUNT to Pair(
                                reportedBankAccountPaginated.itemCount,
                                context.getString(L10nR.string.contactScreen_filterCriteria_reportedBankAccount)
                            ),
                        )
                    ) { index, (seg, pair) ->
                        val (number, label) = pair
                        val isSelected = seg == selectedSeg

                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.onSegmentChange(seg) },
                            label = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        label,
                                        style = TextStyle(
                                            fontSize = 12.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(400),
                                            color = if (isSelected) Color(0xFFFFFFFF) else Color.Black,
                                        )
                                    )
                                    NumberBadge(
                                        number = number,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight(500),
                                        contentColor = Color(0xFFFFFFFF),
                                        backgroundColor = if (isSelected) Color(0xFF6BC090) else Color(0xFFE23744),
                                    )
                                }
                            },
                            shape = RoundedCornerShape(100.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) Color(0xFF24A85D) else Color.Transparent
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF24A85D),
                                containerColor = Color(0xFFEFEFEF),
                                disabledContainerColor = Color.Transparent,
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                when (selectedSeg) {
                    Seg.BLOCK_CONTACT -> {
                        val displayList =
                            if (state.searchQuery.isEmpty()) state.blockContactsVlo else state.filteredBlockContacts

                        if (displayList.isNotEmpty()) {
                            LazyColumn(
                                state = listState,
                            ) {
                                items(displayList, key = { it.primaryPhone!! }) { blockedContact ->
                                    BlockContactCard(
                                        blockedNumber = blockedContact,
                                        actionClick = {
                                            showUnBlocDialog = true
                                            viewModel.selectBlock(blockedContact)
                                        }
                                    )
                                }
                            }
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Spacer(modifier = Modifier.height(60.dp))

                                if (state.searchQuery.isNotEmpty()) {
                                    // Hiển thị khi không có kết quả tìm kiếm
                                    Text(
                                        text = stringResource(id = L10nR.string.contactScreen_searchResult_emptyTitle),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 24.dp),
                                        style = TextStyle(
                                            fontSize = 18.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(600),
                                            color = Color(0xFF4A4A4A),
                                            textAlign = TextAlign.Center,
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = stringResource(id = L10nR.string.contactScreen_searchResult_emptySubtitle),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 24.dp),
                                        style = TextStyle(
                                            fontSize = 14.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(400),
                                            color = Color(0xFF9E9E9E),
                                            textAlign = TextAlign.Center,
                                        )
                                    )
                                } else {
                                    // Hiển thị khi chưa có danh sách chặn
                                    Image(
                                        painter = painterResource(id = R.drawable.empty_bloc_call_list),
                                        contentDescription = null,
                                    )
                                    Spacer(modifier = Modifier.height(40.dp))
                                    Text(
                                        text = stringResource(id = L10nR.string.contactScreen_blockedContactFilter_emptyStateTitle),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 24.dp),
                                        style = TextStyle(
                                            fontSize = 18.75.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(600),
                                            color = Color(0xFF4A4A4A),
                                            textAlign = TextAlign.Center,
                                        )
                                    )
                                    Text(
                                        text = stringResource(id = L10nR.string.contactScreen_blockedContactFilter_emptyStateSubtitle),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 24.dp),
                                        style = TextStyle(
                                            fontSize = 14.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(400),
                                            color = Color(0xFF9E9E9E),
                                            textAlign = TextAlign.Center,
                                        )
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_add),
                                        contentDescription = null,
                                        modifier = Modifier.clickable {
                                            navController.currentBackStackEntry?.savedStateHandle?.set(
                                                "blockContactsVlo",
                                                state.blockContactsVlo
                                            )
                                            navController.navigate(Destination.BlockPhoneVlo.path)
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = stringResource(id = L10nR.string.contactScreen_blockedContactButton),
                                        style = TextStyle(
                                            fontSize = 14.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(400),
                                            color = Color(0xFF374151),

                                            textAlign = TextAlign.Center,
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(54.dp))
                                }
                            }
                        }
                    }

                    Seg.MY_CONTACT -> {

                        if (viewModel.hasContactsPermissions()) {
                            val displayContacts =
                                if (state.searchQuery.isEmpty()) state.allContacts else state.filteredContacts
                            if (displayContacts.isNotEmpty()) {
                                LazyColumn(
                                    state = listState,
                                ) {
                                    state.groupedContacts.forEach { (letter, contacts) ->
                                        // Header chữ cái (chỉ hiển thị khi không tìm kiếm hoặc có kết quả)
                                        if (state.searchQuery.isEmpty()) {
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
                                        }

                                        // Danh sách liên hệ trong nhóm
                                        items(contacts, key = { it.id }) { contact ->
                                            val phoneNumber =
                                                contact.phoneNumbers.firstOrNull()?.value ?: ""
                                            val hasProfile =
                                                viewModel.checkProfileForContact(phoneNumber)

                                            ContactCard(
                                                contact,
                                                {
                                                    navController.navigate(
                                                        Destination.ViewProfile.withArgs(
                                                            contact.phoneNumbers[0].value,
                                                            contact.contactId.toString(),
                                                            "false"
                                                        )
                                                    )
                                                },
                                                isInVlo = hasProfile
                                            )
                                        }
                                    }
                                }
                            } else {
                                // Hiển thị khi không có kết quả tìm kiếm
                                if (state.searchQuery.isNotEmpty()) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 20.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.empty_bloc_call_list),
                                            contentDescription = null,
                                        )
                                        Spacer(modifier = Modifier.height(40.dp))
                                        Text(
                                            text = stringResource(id = L10nR.string.contactScreen_searchResult_emptyTitle ),
                                            style = TextStyle(
                                                fontSize = 18.sp,
                                                fontFamily = fzPoppins,
                                                fontWeight = FontWeight(600),
                                                color = Color(0xFF4A4A4A),
                                                textAlign = TextAlign.Center,
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = stringResource(id = L10nR.string.contactScreen_searchResult_emptySubtitle ),
                                            style = TextStyle(
                                                fontSize = 14.sp,
                                                fontFamily = fzPoppins,
                                                fontWeight = FontWeight(400),
                                                color = Color(0xFF9E9E9E),
                                                textAlign = TextAlign.Center,
                                            )
                                        )
                                    }
                                }
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 20.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.empty_bloc_call_list),
                                    contentDescription = null,
                                )
                                Spacer(modifier = Modifier.height(40.dp))
                                Text(
                                    text = stringResource(id = L10nR.string.contactScreen_noContactPermissionTitle),
                                    style = TextStyle(
                                        fontSize = 18.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(600),
                                        color = Color(0xFF4A4A4A),
                                        textAlign = TextAlign.Center,
                                    )
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = stringResource(id = L10nR.string.contactScreen_requestContactPermissionButton),
                                    modifier = Modifier.clickable {
                                        // Yêu cầu quyền READ_CONTACTS và WRITE_CONTACTS
                                        val permissions = arrayOf(
                                            android.Manifest.permission.READ_CONTACTS,
                                            android.Manifest.permission.WRITE_CONTACTS
                                        )
                                        permissionLauncher.launch(permissions)
                                    },
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(400),
                                        color = Color(0xFF0066CC), // Màu xanh để thể hiện có thể click
                                        textAlign = TextAlign.Center,
                                        textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                                    )
                                )
                            }
                        }
                    }

                    Seg.REPORTED_BANK_ACCOUNT -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 4.dp),
                            state = listState
                        ) {
                            if (reportedBankAccountPaginated.itemCount == 0 && reportedBankAccountPaginated.loadState.refresh !is LoadState.Loading) {
                                item {
                                    EmptyReportedBankAccountBackground()
                                }
                            } else {
                                items(
                                    count = reportedBankAccountPaginated.itemCount,
                                    key = reportedBankAccountPaginated.itemKey { it.id }
                                ) { index ->
                                    val shouldShowDivider = rememberDerivedState(index) {
                                        reportedBankAccountPaginated.itemCount > 1 && index != 0
                                    }
                                    reportedBankAccountPaginated[index]?.let { bankAccount ->
                                        BankAccountItem(
                                            bankAccount = bankAccount,
                                            shouldShowDivider = shouldShowDivider.value,
                                            onClick = {
                                                navController.navigate(
                                                    Destination.BlacklistBankAccountDetailScreen(
                                                        bankId = bankAccount.bankId,
                                                        accountNumber = bankAccount.accountNumber
                                                    )
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (selectedSeg == Seg.MY_CONTACT && state.searchQuery.isEmpty()) {
                AlphabetSidebar(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp, top = 20.dp),
                    availableLetters = state.groupedContacts.keys.toList()
                ) { selectedLetter ->
                    viewModel.sectionMap[selectedLetter]?.let { index ->
                        coroutineScope.launch {
                            listState.animateScrollToItem(index)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyReportedBankAccountBackground() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.empty_blacklist),
                contentDescription = "",
                modifier = Modifier
                    .height(187.dp)
                    .width(234.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(id = L10nR.string.contactScreen_reportBankFilter_emptyStateTitle),
                style = TextStyle(
                    fontSize = 18.75.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(600),
                    color = Color(0xFF4A4A4A),
                    textAlign = TextAlign.Center,
                )
            )
            Text(
                text = stringResource(id = L10nR.string.contactScreen_reportBankFilter_emptyStateSubtitle),
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF9E9E9E),
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }
    }
}

@Composable
fun BankAccountItem(
    bankAccount: ReportedBankAccountDomainEntity,
    shouldShowDivider: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth(),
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
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
            )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(56.dp)
            ) {
                AsyncImage(
                    model = bankAccount.bankImageUrl,
                    contentDescription = "",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .border(
                            1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                            shape = CircleShape
                        )
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(0.7f)
            ) {
                Text(
                    text = bankAccount.accountName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 24.sp,
                    color = Color(0xCC000000),
                    fontFamily = fzPoppins,
                    maxLines = 1,
                    )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "${bankAccount.bankCode} · ${bankAccount.accountNumber}",
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontFamily = fzPoppins,
                    color = Color(0x66000000)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .run {
                        if (bankAccount.verified) {
                            background(Color(0xFFFFEBEB), RoundedCornerShape(20.dp))
                        } else {
                            border(0.5.dp, Color(0xFFCB5D00), RoundedCornerShape(20.dp))
                        }
                    }
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            ) {
                Text(
                    text = stringResource(
                        id = if (bankAccount.classification == Classification.SCAM) {
                            L10nR.string.contactScreen_reportBankStatus_approved
                        } else {
                            L10nR.string.contactScreen_reportBankStatus_pending
                        }
                    ),
                    color = if (bankAccount.classification == Classification.SCAM) Color(0xFFD50010) else Color(0xFFCB5D00),
                    fontSize = 9.sp,
                    fontWeight = FontWeight(if (bankAccount.classification == Classification.SCAM) 500 else 400)
                )
            }
        }
    }
}
