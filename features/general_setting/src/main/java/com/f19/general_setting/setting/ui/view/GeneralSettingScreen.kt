package com.f19.general_setting.setting.ui.view

import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.common.extensions.getFirstCharacterCapitalized
import com.f19.common.utils.ContactUtils.isDefaultDialerApp
import com.f19.common.utils.PhoneUtil
import com.f19.common.utils.requestDefaultDialer
import com.f19.designsystem.components.MaxSizeColumn
import com.f19.designsystem.components.MaxWidthColumn
import com.f19.designsystem.components.MaxWidthRow
import com.f19.designsystem.components.rememberSavableState
import com.f19.general_setting.setting.ui.event.GeneralSettingEvent
import com.f19.general_setting.setting.ui.view.widget.FBottomSheetContent
import com.f19.general_setting.setting.ui.viewmodel.GeneralSettingViewModel
import com.f19.local.key.AppKey
import com.f19.resource.R
import fzPoppins
import kotlinx.coroutines.launch
import com.f19.l10n.R as L10nR

private enum class SheetType { Logout }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneralSettingScreen(
    onNavigateToMyProfile: () -> Unit,
    onNavigateToChangeLanguage: () -> Unit,
    onNavigateToUserGuide: () -> Unit,
    onNavigateToViewedMe: (Boolean) -> Unit,
    onNavigateToPrivacyPolicy: () -> Unit,
    onNavigateToTermsOfService: () -> Unit,
    onNavigateToAuth: () -> Unit
) {
    LocalBottomNavigationVisibility.current.value = true

    val viewModel = hiltViewModel<GeneralSettingViewModel>()
    val state by viewModel.state.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val layoutDirection = LocalLayoutDirection.current

    LaunchedEffect(state.isLogoutConfirmed) {
        if (state.isLogoutConfirmed) {
            onNavigateToAuth()
        }
    }

    val appVersion = remember {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        packageInfo.versionName ?: "Unknown"
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeSheet by remember { mutableStateOf<SheetType?>(null) }

    val isDefaultDialerRole = rememberSavableState { isDefaultDialerApp(context) }

    val defaultDialerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val granted = isDefaultDialerApp(context)
        isDefaultDialerRole.value = granted
    }
    DisposableEffect(Unit) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isDefaultDialerRole.value = isDefaultDialerApp(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // ====== HOST BOTTOM SHEET ======
    if (activeSheet != null) {
        ModalBottomSheet(
            onDismissRequest = { activeSheet = null },
            sheetState = sheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            dragHandle = { BottomSheetDefaults.DragHandle(color = Color.Transparent) }
        ) {
            when (activeSheet) {
                SheetType.Logout -> FBottomSheetContent(
                    title = stringResource(id = L10nR.string.gs_logout_title),
                    description1 = stringResource(id = L10nR.string.gs_logout_subtitile),
                    buttonText = stringResource(id = L10nR.string.gs_logout),
                    buttonIcon = R.drawable.ic_log_out,
                    buttonColor = Color(0xFFE53935),
                    onConfirm = {
                        scope.launch {
                            viewModel.onEvent(GeneralSettingEvent.LogoutClicked)
                            sheetState.hide()
                            activeSheet = null
                        }
                    },
                    onClose = {
                        scope.launch {
                            sheetState.hide()
                            activeSheet = null
                        }
                    }
                )
                null -> Unit
            }
        }
    }

    // ====== NỘI DUNG CHÍNH ======
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFFf2f3f5)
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
            MaxSizeColumn(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(
                        start = padding.calculateStartPadding(layoutDirection),
                        end = padding.calculateEndPadding(layoutDirection),
                    )
                    .align(Alignment.TopStart)
            ) {
                Text(
                    text = stringResource(id = L10nR.string.navgiation_profile),
                    fontSize = 28.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                )  {
                    item {
                        if (!isDefaultDialerRole.value) {
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 20.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        width = 2.dp,
                                        color = Color(0xFFF68511),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .background(Color.White)
                            ) {
                                MaxWidthColumn(
                                    modifier = Modifier
                                        .padding(vertical = 20.dp, horizontal = 20.dp)
                                ) {
                                    MaxWidthRow(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_default_dialer),
                                            contentDescription = "Search",
                                            tint = Color.Unspecified,
                                        )
                                        Spacer(modifier = Modifier.size(10.dp))
                                        Text(
                                            text = stringResource(id = L10nR.string.settingScreen_requestDialerPermisstionCard_title),
                                            style = TextStyle(
                                                fontSize = 14.sp,
                                                lineHeight = 22.sp,
                                                fontFamily = fzPoppins,
                                                fontWeight = FontWeight(600),
                                                color = Color(0xFF000000),

                                                )
                                        )
                                    }

                                    Spacer(modifier = Modifier.size(10.dp))

                                    Text(
                                        text = stringResource(id = L10nR.string.settingScreen_requestDialerPermisstionCard_subtitle),
                                        style = TextStyle(
                                            fontSize = 12.sp,
                                            lineHeight = 18.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(400),
                                            color = Color(0xE56B6B6B),

                                            )
                                    )

                                    Spacer(modifier = Modifier.size(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(shape = RoundedCornerShape(size = 27.dp))
                                                .clickable {
                                                    requestDefaultDialer(
                                                        context = context,
                                                        launcher = defaultDialerLauncher
                                                    ) { isGranted ->
                                                        isDefaultDialerRole.value = isGranted
                                                    }
                                                }
                                                .background(color = Color(0xFF24A85D))
                                                .padding(vertical = 8.dp, horizontal = 16.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = stringResource(id = L10nR.string.settingScreen_requestDialerPermisstionCard_button),
                                                style = TextStyle(
                                                    fontSize = 14.sp,
                                                    lineHeight = 22.sp,
                                                    fontFamily = fzPoppins,
                                                    fontWeight = FontWeight(500),
                                                    color = Color(0xFFFFFFFF),
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.size(16.dp))
                        }

                        SettingsSection(modifier = Modifier.padding(horizontal = 20.dp)){
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(
                                        17.dp,
                                        Alignment.Start
                                    ),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (state.userProfileResponse?.avatarUrl?.isNotEmpty() == true) {
                                            AsyncImage(
                                                model = "${state.userProfileResponse?.avatarUrl}",
                                                contentDescription = "Avatar",
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                                    .border(
                                                        width = 2.dp,
                                                        color = Color(0xFF24A85D),
                                                        shape = CircleShape
                                                    )
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        color = Color(0xFF24A85D),
                                                        shape = CircleShape
                                                    )
                                                    .clip(CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = (state.userProfileResponse?.name
                                                        ?: "").getFirstCharacterCapitalized(),
                                                    style = TextStyle(
                                                        fontSize = with(LocalDensity.current) { (90.dp.toPx() / 2.5f).toSp() },
                                                        fontFamily = fzPoppins,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White,
                                                        textAlign = TextAlign.Center
                                                    ),
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                    Column {

                                        Text(
                                            text = state.userProfileResponse?.name ?: "",
                                            style = TextStyle(
                                                fontSize = 20.sp,
                                                lineHeight = 26.sp,
                                                fontFamily = fzPoppins,
                                                fontWeight = FontWeight(600),
                                                color = Color(0xFF131313),

                                                )
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            val prefs = context.getSharedPreferences(
                                                AppKey.Key,
                                                Context.MODE_PRIVATE
                                            )
                                            val countryCode =
                                                prefs.getString(AppKey.COUNTRY_CODE, "VN") ?: "VN"
                                            Text(
                                                text = PhoneUtil.formatPhoneToLocal(
                                                    state.userProfileResponse?.phoneNumber ?: "",
                                                    countryCode,
                                                )
                                                    ?: "Chưa xác định",
                                                style = TextStyle(
                                                    fontSize = 14.sp,
                                                    lineHeight = 20.sp,
                                                    fontFamily = fzPoppins,
                                                    fontWeight = FontWeight(400),
                                                    color = Color(0xFF595959),
                                                )
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                }

                                SettingsOption(
                                    iconResId = R.drawable.ic_nav_profile,
                                    label = stringResource(L10nR.string.settingScreen_viewProfile),
                                    onClick = onNavigateToMyProfile
                                )
                            }
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    item {
                        SettingsSection(modifier = Modifier.padding(horizontal = 20.dp)) {
                            SettingsOption(
                                iconResId = R.drawable.ic_person_search,
                                label = stringResource(L10nR.string.settingScreen_whoSearchMe),
                                onClick = {onNavigateToViewedMe(true)}
                            )
                            SettingsDivider()
                            SettingsOption(
                                iconResId = R.drawable.ic_eye,
                                label = stringResource(L10nR.string.settingScreen_whoViewMe),
                                onClick = {onNavigateToViewedMe(false)}
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }

                    item {
                        SettingsSection(modifier = Modifier.padding(horizontal = 20.dp)) {
                            SettingsOption(
                                iconResId = R.drawable.ic_share_2,
                                label = stringResource(L10nR.string.gs_share_with_friends),
                                onClick = {shareApp(context)}
                            )
                            SettingsDivider()
                            SettingsOption(
                                iconResId = R.drawable.ic_language,
                                label = stringResource(L10nR.string.profile_mn_language),
                                onClick = onNavigateToChangeLanguage
                            )
                            SettingsDivider()
                            SettingsOption(
                                iconResId = R.drawable.ic_theme,
                                label = stringResource(L10nR.string.settingScreen_changeThemeSetting),
                                onClick = { /* Handle click */ }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }

                    item {
                        SettingsSection(modifier = Modifier.padding(horizontal = 20.dp)) {
                            SettingsOption(
                                iconResId = R.drawable.ic_rate_app,
                                label = stringResource(L10nR.string.gs_app_review),
                                onClick = {viewModel.onEvent(GeneralSettingEvent.RateAppClicked)}
                            )
                            SettingsDivider()
                            SettingsOption(
                                iconResId = R.drawable.ic_user_manual,
                                label = stringResource(L10nR.string.gs_user_manual),
                                onClick = onNavigateToUserGuide
                            )
                            SettingsDivider()
                            SettingsOption(
                                iconResId = R.drawable.ic_support,
                                label = stringResource(L10nR.string.gs_contact_support),
                                onClick = {viewModel.onEvent(GeneralSettingEvent.SupportClicked)}
                            )
                            SettingsDivider()
                            SettingsOption(
                                iconResId = R.drawable.ic_term,
                                label = stringResource(L10nR.string.all_terms_of_service),
                                onClick = onNavigateToTermsOfService
                            )
                            SettingsDivider()
                            SettingsOption(
                                iconResId = R.drawable.ic_policy,
                                label = stringResource(L10nR.string.profile_mn_privacyPolicy),
                                onClick = onNavigateToPrivacyPolicy
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(34.dp)) }

                    item{
                        Text(
                            text = stringResource(L10nR.string.profile_mn_version,appVersion),
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = Color(0xFF969696),
                        )
                    }
                    item { Spacer(modifier = Modifier.height(120.dp)) }
                }
            }
        }
    }
}

@Composable
fun SettingsOption(
    iconResId: Int,
    label: String,
    showChevron: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(iconResId),
                contentDescription = null,
                tint = Color(0xFF131313),
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                color = Color(0xFF131313)
            )
        }
        if (showChevron) {
            Icon(
                painter = painterResource(R.drawable.ic_right_arrow),
                contentDescription = null,
                tint = Color(0xFF969696),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun SettingsSection(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)),
    ) {
        Column {
            content()
        }
    }
}

@Composable
fun SettingsDivider() {
    Divider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = Color(0xFFF3F4F6),
        thickness = 1.dp
    )
}

fun shareApp(context: Context) {
    val shareText = "Hãy thử ứng dụng tuyệt vời này: https://play.google.com/apps/internaltest/4701124257506423472"

    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
    }

    context.startActivity(Intent.createChooser(shareIntent, ""))
}