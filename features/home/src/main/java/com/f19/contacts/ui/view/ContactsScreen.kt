package com.f19.contacts.ui.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.call.model.Events
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.contacts.ui.state.Seg
import com.f19.contacts.ui.view.components.AlphabetSidebar
import com.f19.contacts.ui.view.components.BlockedContactCard
import com.f19.contacts.ui.view.components.ContactCard
import com.f19.contacts.ui.viewmodel.ContactsScreenViewModel
import com.f19.designsystem.components.badge.NumberBadge
import com.f19.phone.ui.view.component.ConfirmBlockDialog
import com.f19.phone.ui.view.component.UnBlockDialog
import com.f19.phone.ui.view.component.blocked_contacts.BlockContactCard
//import coil.ImageLoader
import com.f19.resource.R
import com.f19.search_screen.ui.event.SearchScreenEvent
import fzPoppins
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

@Composable
fun ContactsScreen(
    navController: NavController,
    viewModel: ContactsScreenViewModel,
    snackbarViewModel: AppSnackbarViewModel
) {
    val state by viewModel.state.collectAsState()
    val selectedSeg = state.segFilter
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var showConfirmDialog by remember { mutableStateOf(false) }
    var showUnBlocDialog by remember { mutableStateOf(false) }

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
                        Seg.MY_CONTACT -> navController.navigate(Destination.AddContact.withArgs("","false")
                        )
                    }

                },
                shape = CircleShape,
                containerColor = Color(0xff24A85D),
                modifier = Modifier.size(51.dp),
                elevation = FloatingActionButtonDefaults.elevation()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_add_contact),
                    contentDescription = null,
                    modifier = Modifier
                        .size(width = 26.dp, height = 22.dp),
                    colorFilter = ColorFilter.tint(Color.White)
                )
            }
        }
    ) { padding ->
        val keyboardController = LocalSoftwareKeyboardController.current
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { query ->
                        viewModel.onSearchQueryChange(query)
                    },
                    singleLine = true,
                    placeholder = {              // <-- đây là hint text
                        Text(
                            maxLines = 1,
                            text = "Tìm kiếm số điện thoại, tin nhắn, MST...",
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
                            // Ẩn bàn phím khi bấm tìm kiếm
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
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Seg.MY_CONTACT to Pair(
                            if (state.searchQuery.isEmpty()) state.allContacts.size else state.filteredContacts.size,
                            "Liên hệ đã lưu"
                        ),
                        Seg.BLOCK_CONTACT to Pair(
                            if (state.searchQuery.isEmpty()) state.blockContactsVlo.size else state.filteredBlockContacts.size,
                            "Danh sách đen"
                        ),
                    ).forEach { (seg, pair) ->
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
                                        backgroundColor = if (isSelected) Color(0xFF6BC090) else Color(
                                            0xFFE23744
                                        ),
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
                                        text = "Không tìm thấy kết quả nào",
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
                                        text = "Thử tìm kiếm với từ khóa khác",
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
                                        text = "Bạn chưa chặn số điện thoại nào",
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
                                        text = "Bắt đầu trải nghiệm chặn ai đó trên VLO",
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
                                        text = "Thêm vào mục chặn",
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

                        if(viewModel.hasContactsPermissions()){
                            val displayContacts =
                                if (state.searchQuery.isEmpty()) state.allContacts else state.filteredContacts
                            val groupedContacts = displayContacts
                                .groupBy { contact ->
                                    contact.name.firstOrNull()?.uppercaseChar() ?: '#'
                                }
                                .toSortedMap()



                            if (displayContacts.isNotEmpty()) {
                                LazyColumn(
                                    state = listState,
                                ) {
                                    groupedContacts.forEach { (letter, contacts) ->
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
                                            text = "Không tìm thấy kết quả nào",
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
                                            text = "Thử tìm kiếm với từ khóa khác",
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
                        }else{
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
                                    text = "Không thể truy cập danh bạ của bạn",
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
                                    text = "Yêu cầu quyền truy cập",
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
                }
            }
            // Chỉ hiển thị AlphabetSidebar khi ở tab MY_CONTACT và không tìm kiếm
            if (selectedSeg == Seg.MY_CONTACT && state.searchQuery.isEmpty()) {
                val availableLetters = state.allContacts
                    .mapNotNull { contact ->
                        contact.name.firstOrNull()?.uppercaseChar()
                    }
                    .distinct()
                    .sorted()

                AlphabetSidebar(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp, top = 20.dp),
                    availableLetters = availableLetters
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
