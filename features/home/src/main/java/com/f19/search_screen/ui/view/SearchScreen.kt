package com.f19.search_screen.ui.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.paging.compose.collectAsLazyPagingItems
import com.f19.call.model.Events
import com.f19.call_ui_handle.view.CallUiHandle
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.extensions.outsideClickHideKeyboard
import com.f19.resource.R
import com.f19.search_screen.ui.event.SearchScreenEvent
import com.f19.search_screen.ui.state.Seg
import com.f19.search_screen.ui.view.component.ReachSearchLimitState
import com.f19.search_screen.ui.view.component.SegmentChips
import com.f19.search_screen.ui.view.screen.SearchAllScreen
import com.f19.search_screen.ui.view.screen.SearchHotlineScreen
import com.f19.search_screen.ui.view.screen.SearchPersonalTaxCodeScreen
import com.f19.search_screen.ui.view.screen.SearchPhoneScreen
import com.f19.search_screen.ui.view.screen.SearchSmsScreen
import com.f19.search_screen.ui.view.screen.SearchStkScreen
import com.f19.search_screen.ui.view.screen.SearchTaxIdentificationNumberScreen
import com.f19.search_screen.ui.viewmodel.SearchScreenViewModel
import fzPoppins
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    navController: NavController,
    viewModel: SearchScreenViewModel,
    snackbarViewModel: AppSnackbarViewModel,
) {

    val state by viewModel.state.collectAsState()
    val paginatedConversation = viewModel.paginatedThread.collectAsLazyPagingItems()

    var skipHalfExpanded by remember { mutableStateOf(true) }
    val sheetState = rememberModalBottomSheetState(
        initialValue = ModalBottomSheetValue.Hidden,
        skipHalfExpanded = skipHalfExpanded
    )
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        EventBus.getDefault().register(object : Any() {
            @Subscribe
            fun onRefreshSearchProfileHistory(event: Events.RefreshSearchProfileHistory) {
                viewModel.getPhoneSearchHistories()
            }

            @Subscribe
            fun onRefreshSearchHotlineHistory(event: Events.RefreshSearchHotlineHistory) {
                viewModel.getHotlineSearchHistories()
            }

            @Subscribe
            fun onRefreshSearchBankHistory(event: Events.RefreshSearchBankHistory) {
                viewModel.getBankAccountSearchHistories()
            }

            @Subscribe
            fun onRefreshSearchPersonalTaxHistory(event: Events.RefreshSearchPersonalTaxHistory) {
                viewModel.getPersonalTaxSearchHistories()
            }

            @Subscribe
            fun onRefreshSearchBusinessTaxHistory(event: Events.RefreshSearchBusinessTaxHistory) {
                viewModel.getBusinessTaxSearchHistories()
            }
        })
    }

//    LaunchedEffect(state.errorMessage) {
//        state.errorMessage?.let { errMsg ->
//            snackbarViewModel.showError(
//                message = errMsg
//            )
//            viewModel.clearErrorMessage()
//        }
//    }

    ModalBottomSheetLayout(
        sheetState = sheetState,
        sheetBackgroundColor = Color(0xffF2F3F5),
        sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        sheetContent = {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(text = stringResource(com.f19.l10n.R.string.searchScreen_modalBottomSheet_title))
            }
        }
    ) {
        Scaffold(
            modifier = Modifier.imePadding(),
            content = { padding ->
                val keyboardController = LocalSoftwareKeyboardController.current
                Column(
                    Modifier
                        .padding(padding)
                        .padding(horizontal = 20.dp)
                        .fillMaxSize()
                        .outsideClickHideKeyboard()
                ) {
                    Spacer(Modifier.height(5.dp))
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = { it ->
                            viewModel.onEvent(
                                SearchScreenEvent.OnSearchQueryChange(
                                    it
                                )
                            )
                        },
                        singleLine = true,
                        placeholder = {              // <-- đây là hint text
                            Text(
                                maxLines = 1,
                                text = stringResource(com.f19.l10n.R.string.searchScreen_searchField_placeholder),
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

                                when (state.selectedSegment) {
                                    Seg.PHONE_NUMBER -> {
                                        viewModel.onEvent(SearchScreenEvent.OnSearchPhone)
                                    }

                                    Seg.SMS -> {
                                        viewModel.onEvent(SearchScreenEvent.OnSearchSMS)
                                    }

                                    Seg.HOTLINE -> {
                                        viewModel.onEvent(SearchScreenEvent.OnSearchHotline)
                                    }

                                    Seg.STK -> {
                                        viewModel.onEvent(SearchScreenEvent.OnSearchSTK)
                                    }

                                    Seg.PERSONAL_TAX_IDENTIFICATION_NUMBER -> {
                                        viewModel.onEvent(SearchScreenEvent.OnSearchPersonalTaxIdentificationNumber)
                                    }

                                    Seg.BUSINESS_TAX_IDENTIFICATION_NUMBER -> {
                                        viewModel.onEvent(SearchScreenEvent.OnSearchBusinessTaxIdentificationNumber)
                                    }

                                    Seg.ALL -> {
                                        viewModel.onEvent(SearchScreenEvent.OnSearchAll)
                                    }
                                }
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth(),

                        leadingIcon = {
                            IconButton(
                                onClick = {
                                    navController.navigateUp()
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.arrow_back),
                                    contentDescription = stringResource(com.f19.l10n.R.string.searchScreen_contentDescription_back),
                                    tint = Color(0xFF595959),
                                    modifier = Modifier
                                        .width(16.dp)
                                        .height(14.dp)
                                )
                            }
                        },
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        viewModel.onEvent(SearchScreenEvent.OnSearchQueryChange(""))
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_clear_text),
                                        contentDescription = stringResource(com.f19.l10n.R.string.searchScreen_contentDescription_clear),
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
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = stringResource(com.f19.l10n.R.string.searchScreen_suggestions_title),
                        style = TextStyle(
                            fontSize = 12.sp,
                            lineHeight = 24.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(500),
                            color = Color(0xFF595959),

                            )
                    )
                    Spacer(Modifier.height(10.dp))
                    SegmentChips(
                        selectedSegment = state.selectedSegment,
                        onSegmentSelected = {
                            viewModel.onEvent(SearchScreenEvent.OnSegmentSelected(it))
                        },
                        showTaxSearchOptions = state.showTaxSearchOptions
                    )

                    if (state.hasReachedSearchLimit) {
                        ReachSearchLimitState(modifier = Modifier.weight(1f))
                    } else {
                        when (state.selectedSegment) {
                            Seg.ALL -> SearchAllScreen(
                                state,
                                paginatedConversation = paginatedConversation,
                                onDetailBank = { detailInfo ->
                                    if (detailInfo is SearchDetailInfo.BankAccountDetail) {
//                                        val bankInfo = detailInfo.info
//                                        navController.currentBackStackEntry?.savedStateHandle?.set(
//                                            "bankInfo",
//                                            bankInfo
//                                        )
//                                        navController.navigate(Destination.SearchBankAccountDetail.path)
                                        viewModel.saveBankAccountToHistory(detailInfo.info)
                                        navController.navigate(
                                            Destination.BlacklistBankAccountDetailScreen(
                                                bankCode = detailInfo.info.bank_code,
                                                accountNumber = detailInfo.info.number
                                            )
                                        )
                                    }

                                },
                                onDetailHotline = { detailInfo ->
                                    if (detailInfo is SearchDetailInfo.HotlineDetail) {
                                        val hotlineInfo = detailInfo.info
                                        navController.currentBackStackEntry?.savedStateHandle?.set(
                                            "hotlineInfo",
                                            hotlineInfo
                                        )
                                        navController.navigate(Destination.SearchHotlineDetail.path)
                                    }

                                },
                                onDetailProfile = { detailInfo ->
                                    if (detailInfo is SearchDetailInfo.PhoneNumberDetail) {
                                        val phoneInfo = detailInfo.info
                                        viewModel.savePhoneNumberToHistory(phoneInfo)

                                        navController.navigate(
                                            Destination.ViewProfile.withArgs(
                                                phoneInfo.number,
                                                "",
                                                "false"
                                            )
                                        )
                                    }

                                },
                                onTaxBusinessHistoryDetail = { historyDetail ->
                                    navController.navigate(
                                        Destination.SearchBusinessTaxIdentificationDetail.withArgs(
                                            historyDetail?.entityId ?: "0",
                                        )
                                    )

                                },
                                onTaxPersonalHistoryDetail = { historyDetail ->
                                    navController.navigate(
                                        Destination.SearchPersonalTaxIdentificationDetail.withArgs(
                                            historyDetail?.entityId ?: "0",
                                        )
                                    )

                                },
                                onDetailToViewProfile = { phoneNumber, contactId ->
                                    navController.navigate(
                                        Destination.ViewProfile.withArgs(phoneNumber, contactId, "false")
                                    )
                                },
                                navigateToChatScreen = { conversation ->
                                    navController.navigate(
                                        Destination.MessageDetail(
                                            threadId = conversation.threadId,
                                            contactName = conversation.contactName,
                                            contactAddress = conversation.address,
                                        )
                                    )
                                },
                                onClickviewMoreSearchSmsResult = {
                                    viewModel.onEvent(SearchScreenEvent.OnSegmentSelected(Seg.SMS))
                                },
                                onDetailTaxPersonal = { detailInfo ->
                                    if (detailInfo is SearchDetailInfo.TaxDetail) {
                                        val taxInfo = detailInfo.info?.id
                                        navController.navigate(
                                            Destination.SearchPersonalTaxIdentificationDetail.withArgs(
                                                taxInfo ?: "0",
                                            )
                                        )
                                    }
                                },
                                onDetailTaxBusiness = { detailInfo ->
                                    if (detailInfo is SearchDetailInfo.BusinessTaxDetail) {
                                        val taxInfo = detailInfo.info?.id
                                        navController.navigate(
                                            Destination.SearchBusinessTaxIdentificationDetail.withArgs(
                                                taxInfo ?: "0",
                                            )
                                        )
                                    }
                                },
                                onSearchVlo = {
                                    viewModel.onEvent(SearchScreenEvent.OnSearchAllVLo)
                                },
                                onDeleteHistoryClick = viewModel::deleteAllSearchHistories,
                                onCall =  {it->
                                    viewModel.onEvent(SearchScreenEvent.OnCall(it))
                                },
                            )

                            Seg.PHONE_NUMBER -> SearchPhoneScreen(
                                state,
                                onSearchPhone = { viewModel.onEvent(SearchScreenEvent.OnSearchPhone) },
                                onDetail = { detailInfo ->
                                    if (detailInfo is SearchDetailInfo.PhoneNumberDetail) {
                                        val phoneInfo = detailInfo.info
                                        viewModel.savePhoneNumberToHistory(phoneInfo)
                                        navController.navigate(
                                            Destination.ViewProfile.withArgs(
                                                phoneInfo.number,
                                                "",
                                                "false"
                                            )
                                        )
                                    }
                                },
                                onDetailToViewProfile = { phoneNumber,contactId ->
                                    navController.navigate(
                                        Destination.ViewProfile.withArgs(phoneNumber,contactId, "false")
                                    )
                                },
                                onDeleteHistoryClick = viewModel::deleteAllSearchHistories,
                                onCall =  {it->
                                    viewModel.onEvent(SearchScreenEvent.OnCall(it))
                                },
                            )

                            Seg.SMS -> SearchSmsScreen(
                                paginatedConversation = paginatedConversation,
                                searchQuery = state.searchQuery,
                                navigateToChatScreen = { conversation ->
                                    navController.navigate(
                                        Destination.MessageDetail(
                                            threadId = conversation.threadId,
                                            contactName = conversation.contactName,
                                            contactAddress = conversation.address,
                                        )
                                    )
                                }
                            )

                            Seg.HOTLINE -> SearchHotlineScreen(
                                state = state,
                                onDetail = { detailInfo ->
                                    if (detailInfo is SearchDetailInfo.HotlineDetail) {
                                        val hotlineInfo = detailInfo.info
                                        navController.currentBackStackEntry?.savedStateHandle?.set(
                                            "hotlineInfo",
                                            hotlineInfo
                                        )
                                        navController.navigate(Destination.SearchHotlineDetail.path)
                                    }
                                },
                                onSearchHotline = {
                                    viewModel.onEvent(SearchScreenEvent.OnSearchHotline)
                                },
                                onDeleteHistoryClick = viewModel::deleteAllSearchHistories,
                            )

                            Seg.STK -> SearchStkScreen(state, onDetail = { detailInfo ->
                                if (detailInfo is SearchDetailInfo.BankAccountDetail) {
//                                    val bankInfo = detailInfo.info
//                                    navController.currentBackStackEntry?.savedStateHandle?.set(
//                                        "bankInfo",
//                                        bankInfo
//                                    )
//                                    navController.navigate(Destination.SearchBankAccountDetail.path)
                                    viewModel.saveBankAccountToHistory(detailInfo.info)
                                    navController.navigate(
                                        Destination.BlacklistBankAccountDetailScreen(
                                            bankCode = detailInfo.info.bank_code,
                                            accountNumber = detailInfo.info.number
                                        )
                                    )
                                }
                            }, onSearchStk = { viewModel.onEvent(SearchScreenEvent.OnSearchSTK) })

                            Seg.PERSONAL_TAX_IDENTIFICATION_NUMBER -> SearchPersonalTaxCodeScreen(
                                state,
                                onDetail = { detailInfo ->
                                    if (detailInfo is SearchDetailInfo.TaxDetail) {
                                        val taxInfo = detailInfo.info?.id
                                        navController.navigate(
                                            Destination.SearchPersonalTaxIdentificationDetail.withArgs(
                                                taxInfo ?: "0",
                                            )
                                        )
                                    }
                                },
                                onHistoryDetail = { historyDetail ->
                                    navController.navigate(
                                        Destination.SearchPersonalTaxIdentificationDetail.withArgs(
                                            historyDetail?.entityId ?: "0",
                                        )
                                    )
                                },
                                onSearchPersonalTaxCode = { viewModel.onEvent(SearchScreenEvent.OnSearchPersonalTaxIdentificationNumber) })

                            Seg.BUSINESS_TAX_IDENTIFICATION_NUMBER -> SearchTaxIdentificationNumberScreen(
                                state,
                                onDetail = { detailInfo ->
                                    if (detailInfo is SearchDetailInfo.BusinessTaxDetail) {
                                        val taxInfo = detailInfo.info?.id
                                        navController.navigate(
                                            Destination.SearchBusinessTaxIdentificationDetail.withArgs(
                                                taxInfo ?: "0",
                                            )
                                        )
                                    }
                                },
                                onHistoryDetail = { historyDetail ->
                                    navController.navigate(
                                        Destination.SearchBusinessTaxIdentificationDetail.withArgs(
                                            historyDetail?.entityId ?: "0",
                                        )
                                    )
                                },
                                onSearchTaxIdentificationNumber = { viewModel.onEvent(SearchScreenEvent.OnSearchBusinessTaxIdentificationNumber) }
                            )
                        }
                    }
                }

                if (state.showCallUiHandle) {
                    CallUiHandle(
                        phoneNumber = state.phoneNumberToCall,
                        onDismiss = { viewModel.onEvent(SearchScreenEvent.OnCallUiHandleDismiss) }
                    )
                }
            }
        )
    }
}