package com.f19.general_setting.list_block.ui.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.TabRowDefaults.Divider
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.designsystem.constants.DeviceUtils
import com.f19.general_setting.list_block.ui.event.ListBlockEvent
import com.f19.general_setting.list_block.ui.state.BlockFilterCriteriaChip
import com.f19.general_setting.list_block.ui.viewmodel.ListBlockViewModel
import com.f19.local.model.BlockByCountryEntity
import com.f19.local.model.BlockBySerialEntity
import com.f19.local.model.ContactVloBlockEntity
import com.f19.model.response.BlockedContactToDB
import com.f19.resource.R
import fzPoppins
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ListBlockScreen(
    onBackPress: () -> Unit
) {
    LocalBottomNavigationVisibility.current.value = false

    val viewModel = hiltViewModel<ListBlockViewModel>()
    val snackbarViewModel = hiltViewModel<AppSnackbarViewModel>()
    val state by viewModel.state.collectAsState()
    var showUnBlocDialog by remember { mutableStateOf(false) }

    val currentList = when (state.selectedTab) {
        BlockFilterCriteriaChip.NUMBER -> state.blockedContacts.map { contact ->
            BlockedNumber(
                number = contact.primaryPhone.toString(),
                date = formatDate(contact.updatedAt),
                isBlocked = true,
                label = contact.fileAs,
                entity = contact
            )
        }
        BlockFilterCriteriaChip.SERIAL -> state.blockedSerials.map { serial ->
            BlockedNumber(
                number = serial.blockValue,
                date = formatDate(serial.createdAt),
                isSerial = true,
                label = serial.serialType,
                entity = serial
            )
        }
        BlockFilterCriteriaChip.COUNTRY -> state.blockedCountries.map { country ->
            BlockedNumber(
                number = country.phoneCode,
                date = formatDate(country.createdAt),
                isCountryCode = true,
                label = country.countryName,
                entity = country
            )
        }
        else -> emptyList()
    }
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

    if (showUnBlocDialog) {
        val dialogTitle = when {
            state.selectBlockedContact != null -> state.selectBlockedContact!!.primaryPhone.toString()
            state.selectBlockedSerial != null -> state.selectBlockedSerial!!.blockValue
            state.selectBlockedCountry != null -> state.selectBlockedCountry!!.countryName
            else -> ""
        }
        
        UnBlockDialog(
            title = dialogTitle,
            onDismiss = { showUnBlocDialog = false },
            onConfirm = {
                viewModel.unblockPhone()
                showUnBlocDialog = false
            }
        )
    }

    LoadingOverlay(isLoading = state.isLoading, title = stringResource(com.f19.l10n.R.string.listBlockScreen_loading)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFFFFFF))
        ) {
            Spacer(modifier = Modifier.height(DeviceUtils.statusBarHeight() + 11.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFFFFF))
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFFFFF))
                        .padding(horizontal = 8.dp)
                        .height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackPress,
                        modifier = Modifier
                            .size(32.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.arrow_back),
                            contentDescription = stringResource(com.f19.l10n.R.string.listBlockScreen_contentDescription_back),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = stringResource(com.f19.l10n.R.string.listBlockScreen_title),
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight(500),
                            color = Color(0xFF333333),
                            letterSpacing = 0.25.sp,
                        )
                    )
                }
            }

            // Tab bar (FilterChip)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                BlockFilterCriteriaChip.entries.forEach { tab ->
                    val isSelected = state.selectedTab == tab
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.onEvent(ListBlockEvent.TabChanged(tab)) },
                        label = {
                            Text(
                                text = stringResource(
                                    when (tab) {
                                        BlockFilterCriteriaChip.NUMBER -> com.f19.l10n.R.string.listBlockScreen_tab_blockedNumbers
                                        BlockFilterCriteriaChip.SERIAL -> com.f19.l10n.R.string.listBlockScreen_tab_blockedSerials
                                        BlockFilterCriteriaChip.COUNTRY -> com.f19.l10n.R.string.listBlockScreen_tab_blockedCountries
                                    }
                                ),
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight(400),
                                    color = if (isSelected) Color.White else Color.Black ,
                                    letterSpacing = 0.25.sp,
                                )
                            )
                        },
                        shape = RoundedCornerShape(100.dp),
                        border = BorderStroke(
                            1.dp,
                            Color.Transparent
                        ),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF24A85D),
                            containerColor = Color(0xFFE0E0E0),
                            disabledContainerColor = Color.Transparent,
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (currentList.isEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(60.dp))
                        Image(
                            painter = painterResource(id = R.drawable.empty_log_call_list),
                            contentDescription = null,
                        )
                        Spacer(modifier = Modifier.height(40.dp))
                        Text(
                            text = stringResource(com.f19.l10n.R.string.listBlockScreen_emptyState),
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
                    }
                } else {
                    items(currentList) { number ->
                        BlockedNumberItem(
                            number = number,
                            onClick = {
                                when (number.entity) {
                                    is BlockedContactToDB -> {
                                        viewModel.onEvent(ListBlockEvent.SelectBlockedContact(number.entity))
                                    }
                                    is BlockBySerialEntity -> {
                                        viewModel.onEvent(ListBlockEvent.SelectBlockedSerial(number.entity))
                                    }
                                    is BlockByCountryEntity -> {
                                        viewModel.onEvent(ListBlockEvent.SelectBlockedCountry(number.entity))
                                    }
                                    else -> {}
                                }
                                showUnBlocDialog = true
                            },
                        )
                        if (number != currentList.last()) {
                            Divider(
                                color = Color(0xFFF5F5F5),
                                thickness = 1.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// Dữ liệu cho số bị chặn
data class BlockedNumber(
    val number: String,
    val date: String,
    val isBlocked: Boolean = false,
    val isSerial: Boolean = false,
    val isCountryCode: Boolean = false,
    val label: String? = null,
    val entity: Any? = null
)

@Composable
fun BlockedNumberItem(
    number: BlockedNumber,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
            ) {
                Text(
                    text = number.label ?: number.number,
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight(500),
                        color = if (number.isBlocked) Color(0xFFE23744) else Color.Black
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row {
                    Text(
                        text = number.number,
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight(400),
                            color = Color(0x66000000)
                        )
                    )
                    Text(
                        text = "・",
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight(400),
                            color = Color(0x66000000)
                        )
                    )
                    Text(
                        text = number.date,
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight(400),
                            color = Color(0x66000000)
                        )
                    )
                }
            }
            Row(
                modifier = Modifier
                    .clickable { onClick() }
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_unblock), // Giả sử icon chặn
                    contentDescription = stringResource(com.f19.l10n.R.string.listBlockScreen_contentDescription_blocked),
                    modifier = Modifier.size(10.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(com.f19.l10n.R.string.listBlockScreen_unblock),
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight(400),
                        color = Color(0xFF595959)
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Divider(
            color = Color(0xFFF5F5F5),
            thickness = 1.dp,
            modifier = Modifier
                .fillMaxWidth()
        )
    }
}

private fun formatDate(timestamp: Long): String {
    val date = Date(timestamp)
    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return formatter.format(date)
}