package com.f19.home_container.ui.view.compose

import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.f19.call.extensions.formatDayCode
import com.f19.call.model.CallLogItem
import com.f19.call.model.RecentCall
import com.f19.call.model.contacts.Contact
import com.f19.call_ui_handle.view.CallUiHandle
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.common.utils.AvatarColorUtils
import com.f19.common.utils.ContactUtils.hasContactPermission
import com.f19.common.utils.openPermissionSetting
import com.f19.common.utils.requestContactPermission
import com.f19.designsystem.components.rememberSavableState
import com.f19.designsystem.components.textfield.AnimatedSearchField
import com.f19.home_container.ui.viewmodel.HomeViewModel
import com.f19.model.ViewProfileArgs
import com.f19.phone.ui.state.ProfileLoadingState
import com.f19.phone.ui.view.component.call_log.LoadingRingAnimation
import com.f19.phone.ui.view.component.call_log.formatTimestampToAmPm
import com.f19.resource.R
import com.f19.view_profile.ui.state.toProfileTypeCode
import fzPoppins
import com.f19.l10n.R as L10nR

@Composable
fun HomeScreen(
    navigateToCallLog: () -> Unit,
    navigateToContact: () -> Unit,
    navigateToSearch: () -> Unit,
    navigateToBlockPhone: () -> Unit,
    navigateToReportBank: () -> Unit,
    navigateToViewProfile: (ViewProfileArgs) -> Unit,
    navigateToAdvancedBlock: () -> Unit
) {
    LocalBottomNavigationVisibility.current.value = true
    val context = LocalContext.current
    val layoutDirection = LocalLayoutDirection.current
    val activity = LocalActivity.current

    val viewModel = hiltViewModel<HomeViewModel>()
    val state by viewModel.state.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    val hasContactPermission = rememberSavableState { hasContactPermission(context) }

    var showCallDialog by remember { mutableStateOf(false) }
    var phoneNumberToCall by remember { mutableStateOf("") }

    val contactPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        hasContactPermission.value = allGranted

        if (allGranted) {
            viewModel.getContacts()
        }
    }

    DisposableEffect(Unit) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val isGrantedContactSmsPermission = hasContactPermission(context)
                if (isGrantedContactSmsPermission != hasContactPermission.value) {
                    hasContactPermission.value = isGrantedContactSmsPermission
                    viewModel.getContacts()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (showCallDialog) {
        CallUiHandle(
            phoneNumber = phoneNumberToCall,
            onDismiss = {
                showCallDialog = false
                phoneNumberToCall = ""
            }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {},
                shape = CircleShape,
                containerColor = Color(0xff24A85D),
                modifier = Modifier
                    .size(51.dp)
                    .offset(y = (-90).dp),
                elevation = FloatingActionButtonDefaults.elevation()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_keyboard),
                    contentDescription = stringResource(com.f19.l10n.R.string.phoneScreen_contentDescription_dialPad),
                    modifier = Modifier.size(width = 26.dp, height = 22.dp)
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.home_background),
                contentDescription = "",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = padding.calculateStartPadding(layoutDirection),
                        end = padding.calculateEndPadding(layoutDirection),

                    )
                    .statusBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                        Icon(
                            painter = painterResource(id = R.drawable.home_screen_logo),
                            contentDescription = "",
                            tint = Color.Unspecified,
                            modifier = Modifier.width(120.dp)
                        )
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                }

                item {
                    AnimatedSearchField(
                        searchQuery = "",
                        onClick = navigateToSearch,
                        onMenuAction = {},
                        isSearchAll = true,
                        simCount = 1,
                        hasFilter = false
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max)
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FeatureCard(
                            iconResId = R.drawable.ic_block_call,
                            title = stringResource(id = L10nR.string.homeScreen_featureCard_blockPhone),
                            modifier = Modifier.weight(1f),
                            onClick = navigateToBlockPhone
                        )
                        FeatureCard(
                            iconResId = R.drawable.ic_report_bank,
                            title = stringResource(id = L10nR.string.homeScreen_featureCard_reportBank),
                            modifier = Modifier.weight(1f),
                            onClick = navigateToReportBank
                        )
                        FeatureCard(
                            iconResId = R.drawable.ic_advanced_block,
                            title = stringResource(id = L10nR.string.homeScreen_featureCard_advancedBlock),
                            modifier = Modifier.weight(1f),
                            onClick = navigateToAdvancedBlock
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if(state.allLogs.isNotEmpty()) {

                    val maxRecentCalls = 3
                    var recentCallCount = 0

                    item {
                        Text(
                            text = stringResource(id = L10nR.string.homeScreen_recentCalls_title),
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            textAlign = TextAlign.Start,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    items(state.allLogs.takeWhile {
                        when (it) {
                            is RecentCall -> {
                                recentCallCount++
                                recentCallCount <= maxRecentCalls
                            }

                            else -> recentCallCount < maxRecentCalls
                        }
                    }) { item ->
                        when (item) {
                            is CallLogItem.Date -> {
                                Text(
                                    text = formatDayCode(item.timestamp, context),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp, horizontal = 16.dp),
                                    style = TextStyle(
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(400),
                                    )
                                )
                            }

                            is RecentCall -> {
                                val profileLoadingState =
                                    remember(item.phoneNumber, state.profileLoadingStates) {
                                        state.profileLoadingStates[item.phoneNumber]
                                            ?: ProfileLoadingState.IDLE
                                    }
                                val isItemLoading =
                                    profileLoadingState == ProfileLoadingState.LOADING

                                HomeCallLogItemCard(
                                    item,
                                    onClick = {
                                        navigateToViewProfile(
                                            ViewProfileArgs(
                                                item.phoneNumber,
                                                item.contactId.toString(),
                                                false
                                            )
                                        )
                                    },
                                    isLoading = isItemLoading,
                                    onCall = {
                                        phoneNumberToCall = item.phoneNumber
                                        showCallDialog = true
                                    },
                                    simCount = 1
                                )
                            }
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { navigateToCallLog() }
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(id = L10nR.string.homeScreen_viewAll),
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF24A85D)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                painter = painterResource(id = R.drawable.ic_arrow_down),
                                contentDescription = null,
                                tint = Color(0xFF24A85D),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                if(state.contacts.isNotEmpty()) {
                    item {
                        Text(
                            text = stringResource(id = L10nR.string.homeScreen_contacts_title),
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            textAlign = TextAlign.Start,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    if (hasContactPermission.value) {
                        items(state.contacts) { contact ->
                            val hasProfile =
                                state.profileLoadingStates[contact.phoneNumbers.firstOrNull()?.value]
                                    ?.let { it == ProfileLoadingState.SUCCESS } ?: false

                            HomeContactCard(
                                contact,
                                onDetail = {
                                    navigateToViewProfile(
                                        ViewProfileArgs(
                                            contact.phoneNumbers[0].value,
                                            contact.contactId.toString(),
                                            false
                                        )
                                    )
                                },
                                onCall = {
                                    phoneNumberToCall = contact.phoneNumbers[0].value
                                    showCallDialog = true
                                },
                                isInVlo = hasProfile
                            )
                        }
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { navigateToContact() }
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(id = L10nR.string.homeScreen_viewAll),
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF24A85D)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_arrow_down),
                                    contentDescription = null,
                                    tint = Color(0xFF24A85D),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    } else {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.contact_background),
                                    contentDescription = "",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = stringResource(id = L10nR.string.homeScreen_contactPermission_message),
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp,
                                        textAlign = TextAlign.Center
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Button(
                                        onClick = {
                                            requestContactPermission(
                                                activity = activity,
                                                launcher = contactPermissionLauncher,
                                                onShowRationale = context::openPermissionSetting
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF24A85D)
                                        )
                                    ) {
                                        Text(
                                            text = stringResource(id = L10nR.string.homeScreen_contactPermission_button),
                                            fontSize = 14.sp,
                                            lineHeight = 20.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(120.dp))
                }
            }
        }
    }
}

@Composable
fun FeatureCard(
    iconResId: Int,
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier
            .fillMaxHeight(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = Color(0x1F24A85D),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconResId),
                    contentDescription = "",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    color = Color(0xFF1C1C1E),
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeCallLogItemCard(
    entry: RecentCall,
    onClick: () -> Unit,
    isLoading: Boolean,
    onItemVisible: (String) -> Unit = {},
    onCall: () -> Unit,
    simCount: Int
) {

    LaunchedEffect(entry.phoneNumber) {
        onItemVisible(entry.phoneNumber)
    }

    val type = entry.classification.toProfileTypeCode()

    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(
                start = 20.dp,
                top = 12.dp,
                end = 20.dp,
                bottom = 0.dp
            ),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .width(56.dp)
                .padding(end = 8.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            if (type in setOf(2, 3, 4)) {
                LoadingRingAnimation(isLoading = isLoading) {
                    Icon(
                        painter = painterResource(R.drawable.ic_scam_alert),
                        contentDescription = null,
                        tint = Color(0xFFE23744),
                        modifier = Modifier.size(48.dp)
                    )
                }
            } else if (entry.photoUri.isNotEmpty()) {
                LoadingRingAnimation(
                    isLoading = isLoading
                ) {
                    AsyncImage(
                        model = entry.photoUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape),
                        placeholder = painterResource(R.drawable.avatar_placeholder),
                        error = painterResource(R.drawable.avatar_placeholder),
                    )
                }
            } else if (entry.name.isNotEmpty()) {
                LoadingRingAnimation(
                    isLoading = isLoading
                ) {
                    val firstLetter = entry.name.first()
                    val backgroundColor = AvatarColorUtils.getAvatarColorForLetter(firstLetter)
                    val textColor = AvatarColorUtils.getAvatarTextColorForLetter(firstLetter)

                    Surface(
                        shape = CircleShape,
                        color = backgroundColor,
                        modifier = Modifier
                            .size(48.dp),
                    ) {
                        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = firstLetter.uppercase(),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = textColor,
//                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            } else {
                LoadingRingAnimation(
                    isLoading = isLoading
                ) {
                    Icon(
                        painter = painterResource(R.drawable.avatar_placeholder),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                    )
                }
            }
            if (entry.userId != null) {
                Image(
                    painter = painterResource(id = R.drawable.ic_logo_small),
                    contentDescription = "Verified",
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.BottomEnd)
                        .offset(y = 6.dp, x = 3.dp)
                )
            }
        }

        Spacer(Modifier.width(16.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${entry.name.ifBlank { entry.phoneNumber }} ${if (entry.groupedCalls != null && (entry.groupedCalls?.size ?: 0) >= 2) "(${entry.groupedCalls?.size})" else ""}",
                            style = TextStyle(
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(500),
                                color = if (entry.verified == true) Color(0xFF24A85D) else Color(
                                    0xFF131313
                                ),
                            )
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(), verticalAlignment = Alignment.CenterVertically
                    ) {
                        val icon = when (entry.type) {
                            1 -> R.drawable.ic_incoming_call
                            2 -> R.drawable.ic_outgoing_call
                            3 -> R.drawable.ic_missed_call
                            4 -> R.drawable.ic_voice_mail
                            5 -> R.drawable.ic_call_refuse
                            6 -> R.drawable.ic_number_has_been_blocked
                            else -> {
                                R.drawable.ic_number_has_been_blocked
                            }
                        }
                        Image(
                            painter = painterResource(id = icon),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(7.dp))
                        if (simCount > 1) Image(
                            painter = if (entry.simID == 1) painterResource(id = R.drawable.ic_sim1) else painterResource(
                                id = R.drawable.ic_simcard_2
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(width = 14.dp, height = 18.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            formatTimestampToAmPm(entry.startTS), style = TextStyle(
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF595959),

                                )
                        )
                        Spacer(Modifier.width(7.dp))
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            color = Color(0xFFF2F3F5),
                            shape = CircleShape
                        )
                        .clickable { onCall() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_call),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = Color(0xFF333333)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            HorizontalDivider(
                color = Color(0xfff5f5f5)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeContactCard(
    contact: Contact,
    onDetail: () -> Unit,
    onCall: () -> Unit,
    isInVlo: Boolean
) {
    Column(
        modifier = Modifier
            .clickable { onDetail() }
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            if (contact.photoUri.isNotEmpty()) {
                Box {
                    AsyncImage(
                        model = contact.photoUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                    )
                    if (isInVlo) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_logo_small),
                            contentDescription = "Verified",
                            modifier = Modifier
                                .size(20.dp)
                                .align(Alignment.BottomEnd)
                                .offset(y = 6.dp, x = 3.dp)
                        )
                    }
                }
            } else {
                Box {
                    val firstLetter = contact.name.firstOrNull() ?: '#'
                    val backgroundColor = AvatarColorUtils.getAvatarColorForLetter(firstLetter)
                    val textColor = AvatarColorUtils.getAvatarTextColorForLetter(firstLetter)

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(backgroundColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = firstLetter.uppercase(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = textColor,
                            )
                        )
                    }
                    if (isInVlo) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_logo_small),
                            contentDescription = "Verified",
                            modifier = Modifier
                                .size(20.dp)
                                .align(Alignment.BottomEnd)
                                .offset(y = 6.dp, x = 3.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.name.ifBlank {
                        contact.phoneNumbers.firstOrNull()?.value ?: "No Name"
                    },
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF131313)
                    )
                )
                Spacer(Modifier.width(4.dp))

                contact.phoneNumbers.firstOrNull()?.value?.let { phoneNumber ->
                    Text(
                        text = phoneNumber,
                        style = TextStyle(
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontFamily = fzPoppins,
                            color = Color(0xFF595959)
                        )
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = Color(0xFFF2F3F5),
                        shape = CircleShape
                    )
                    .clickable { onCall() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_call),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = Color(0xFF333333)
                )
            }

        }
        Spacer(Modifier.height(16.dp))

        HorizontalDivider(
            color = Color(0xfff5f5f5),
            modifier = Modifier.padding(start = 48.dp)
        )
    }
}
