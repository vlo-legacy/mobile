package com.f19.auth.check_phone.ui.view

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.svg.SvgDecoder
import com.f19.auth.check_phone.ui.event.CheckPhoneScreenEvent
import com.f19.auth.check_phone.ui.viewmodel.CheckPhoneViewModel
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.components.button.GradientButton
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.designsystem.constants.DeviceUtils
import com.f19.resource.R
import com.f19.l10n.R as L10nR
import kotlinx.coroutines.launch
import androidx.core.net.toUri
import com.f19.common.utils.PhoneUtil.checkPhoneValid

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckPhoneScreen(
    navController: NavController,
    viewModel: CheckPhoneViewModel,
    snackbarViewModel: AppSnackbarViewModel,
) {

    val state by viewModel.state.collectAsState()
    val configuration = LocalConfiguration.current
    val screenHeightDp = configuration.screenHeightDp

    val twoThirdsHeight = with(LocalDensity.current) {
        (screenHeightDp.dp * 5f / 6f)
    }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    val scope = rememberCoroutineScope()
//    val scroll = rememberScrollState()

    val suggested = viewModel.getSuggestedCountries()
    val filtered = state.countries
    val imageHeight = DeviceUtils.statusBarHeight() + 264.dp
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current

    var errorMessage by remember { mutableStateOf("") }
    // Get app version
    val appVersion = remember {
        try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            packageInfo.versionName ?: "Unknown"
        } catch (e: Exception) {
            "Unknown"
        }
    }
    LaunchedEffect(sheetState.isVisible) {
        focusManager.clearFocus()
    }

    LaunchedEffect(state.phoneNumber) {
        if (state.phoneNumber.isNotEmpty() && errorMessage.isNotEmpty()) {
            errorMessage = ""
        }
    }

    LaunchedEffect(state.sendOtpRegister) {
        state.sendOtpRegister?.let {
            if (!state.error && !state.isSpamOtp)
                navController.navigate(
                    Destination.OtpCheck.withArgs(
                        state.identifier,
                        it.id,
                        "REGISTER"
                    )
                )
            if (state.error) {
                errorMessage =
                    context.getString(com.f19.l10n.R.string.authScreen_errorMessage_invalidPhoneNumber)
            }
            if (state.isSpamOtp) {
                state.sendOtpRegister?.let {
                    it.ui.messages.firstOrNull()?.context?.let { it1 ->
                        navController.navigate(
                            Destination.OtpSpamScreen(
                                it1.expiredAt
                            )
                        )
                    }
                }
            }
            viewModel.clearOtpData()
        }
    }

    LaunchedEffect(state.sendOtpLogin) {
        state.sendOtpLogin?.let {
            if (!state.error && !state.isSpamOtp) {
                navController.navigate(
                    Destination.OtpCheck.withArgs(
                        state.identifier,
                        it.id,
                        "LOGIN"
                    )
                )
            }
            if (state.error) {
                errorMessage =
                    context.getString(com.f19.l10n.R.string.authScreen_errorMessage_invalidPhoneNumber)
            }
            if (state.isSpamOtp) {
                state.sendOtpLogin?.let {
                    it.ui.messages.firstOrNull()?.context?.let { it1 ->
                        navController.navigate(
                            Destination.OtpSpamScreen(
                                it1.expiredAt
                            )
                        )
                    }
                }
            }
            viewModel.clearOtpData()
        }
    }

    val loader = ImageLoader.Builder(LocalContext.current)
        .components {
            add(SvgDecoder.Factory())
        }
        .build()

    if (state.showCountrySheet) {
        ModalBottomSheet(
            onDismissRequest = {   viewModel.onEvent(CheckPhoneScreenEvent.ToggleCountrySheet) },
            sheetState = sheetState,
            containerColor = Color(0xffF2F3F5),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        ) {
            CountrySheetContent(
                countrySearchQuery = state.countrySearchQuery,
                onSearchQueryChanged = viewModel::onEvent,
                suggested = suggested,
                filtered = filtered,
                countrySearch = state.countriesSearch,
                selectedCountry = state.selectedCountryData,
                onCountrySelected = { data ->
                    viewModel.onEvent(CheckPhoneScreenEvent.CountrySelected(data))
                },
                onEvent = viewModel::onEvent,
                onClose = {
                    viewModel.onEvent(CheckPhoneScreenEvent.ToggleCountrySheet) },
                sheetHeight = twoThirdsHeight,
                imageLoader = loader
            )
        }
    }

    LoadingOverlay(isLoading = state.isLoading, title = "Loading ...") {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .clickable(
                    onClick = { focusManager.clearFocus() },
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                )
        ) {
            Image(
                painter = painterResource(id = R.drawable.bg_checkphone),
                contentDescription = "",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(imageHeight)
                    .align(Alignment.TopCenter)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.image_phone),
                        contentDescription = "",
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = stringResource(id = L10nR.string.check_phone_greeting),
                    textAlign = TextAlign.Start,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(id = L10nR.string.check_phone_subtitle),
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            onClick = {
                                focusManager.clearFocus()
                            },
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFF595959)
                    )
                )
                Spacer(modifier = Modifier.height(64.dp))
                Text(
                    text = stringResource(id = L10nR.string.check_phone_phone_number_label),
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            onClick = {
//                                focusManager.clearFocus()
                            },
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ),
                    color = Color(0xFF595959)
                )
                Spacer(modifier = Modifier.height(12.dp))

                PhoneNumberTextField(
                    phoneNumber = state.phoneNumber,
                    countryCode = state.selectedCountryData.code,
                    countryFlagRes = state.selectedCountryData.imageUrl,
                    onEvent = viewModel::onEvent,
                    errorMessage = errorMessage,
                    onShowSheet = {
                        viewModel.onEvent(CheckPhoneScreenEvent.ToggleCountrySheet)
                    }
                )

                Spacer(Modifier.height(32.dp))
                GradientButton(
                    text = stringResource(id = L10nR.string.check_phone_access_button),
                    gradient = Brush.horizontalGradient(
                        listOf(Color(0xFF24A85D), Color(0xFF24A85D))
                    ),
                    onClick = {
                        if (state.phoneNumber.isBlank()) {
                            errorMessage =
                                context.getString(L10nR.string.check_phone_error_empty)
                            focusManager.clearFocus()
                        } else if (!checkPhoneValid(
                                state.phoneNumber,
                                state.selectedCountryData.regionCode
                            )
                        ) {
                            errorMessage =
                                context.getString(L10nR.string.authScreen_errorMessage_invalidPhoneNumber)
                            focusManager.clearFocus()
                        } else {
                            focusManager.clearFocus()
                            viewModel.onEvent(CheckPhoneScreenEvent.ContinueClicked)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Spacer(modifier = Modifier.weight(1f))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(
                            id = L10nR.string.check_phone_version,
                            appVersion
                        ),
                        style = MaterialTheme.typography.labelMedium.copy(
                            lineHeight = 19.2.sp,
                            color = Color(0xFF595959),
                            textAlign = TextAlign.Center
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    TermsAndPolicyText(
                        onTermsClick = { navController.navigate(Destination.TermsOfService.path) },
                        onPrivacyClick = { navController.navigate(Destination.PrivacyPolicy.path) },
                        onEmailClick = {
                            val intent =
                                android.content.Intent(android.content.Intent.ACTION_SENDTO)
                                    .apply {
                                        data =
                                            "mailto:support@vlocorp.com".toUri()
                                    }
                            context.startActivity(intent)
                        }
                    )
                }

                Spacer(modifier = Modifier.height(DeviceUtils.navigationBarHeight()))
            }
        }

        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = Color.Green,
                    modifier = Modifier.size(48.dp)
                )
            }
        }
    }

    if (state.isDeviceRooted) {
        RootDetectionDialog(
            onCloseApp = {
                (context as? Activity)?.finishAffinity()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneNumberTextField(
    phoneNumber: String,
    countryCode: String,
    countryFlagRes: String,
    errorMessage: String,
    onEvent: (CheckPhoneScreenEvent) -> Unit,
    onShowSheet: () -> Unit,
) {
    val showError = errorMessage.isNotEmpty()
    var isFocused by remember { mutableStateOf(false) }
    val borderColor = when {
        showError -> Color(0xFFE82B2E)
        isFocused -> Color(0xFF24A85D)
        else -> Color(0x0D000000)
    }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x40ADA4A4), RoundedCornerShape(24.dp))
                .border(
                    1.dp,
                    borderColor,
                    RoundedCornerShape(24.dp)
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.clickable {
                    onShowSheet()
                },
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(countryFlagRes)
                        .crossfade(true)
                        .build(),
                    contentDescription = "",
                    modifier = Modifier
                        .size(width = 22.dp, height = 16.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(Modifier.width(10.dp))
                Text(
                    countryCode,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Icon(
                    Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = Color(0xff333333)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Divider(
                    modifier = Modifier
                        .padding(0.dp)
                        .width(1.dp)
                        .height(24.dp)
                        .background(color = Color(0x33333333))
                )
            }

            Spacer(Modifier.width(10.dp))

            BasicTextField(
                value = phoneNumber,
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Phone
                ),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = Color(0xFF333333)
                ),
                onValueChange = { newValue ->
                    if (newValue.length <= 14) {
                        onEvent(CheckPhoneScreenEvent.PhoneNumberChanged(newValue))
                    }
                },
                maxLines = 1,
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { focusState -> isFocused = focusState.isFocused },
                decorationBox = { innerTextField ->
                    Box {
                        if (phoneNumber.isEmpty()) {
                            Text(
                                text = stringResource(id = L10nR.string.check_phone_placeholder),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = Color(0xFFA1A1A1)
                                ),
                            )
                        }
                        innerTextField()

                        if (phoneNumber.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .size(20.dp)
                                    .background(Color(0xFFE0E0E0), shape = CircleShape)
                                    .clickable(
                                        onClick = {
                                            onEvent(CheckPhoneScreenEvent.PhoneNumberChanged(""))
                                        },
                                        indication = null,
                                        interactionSource = remember { MutableInteractionSource() }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Xóa",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            )
        }

        if (showError) {
            Spacer(Modifier.height(12.dp))
            Text(
                errorMessage,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFFE82B2E),
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountrySheetContent(
    selectedCountry: CountryData,
    countrySearchQuery: String,
//    onSearchQueryChanged: (String) -> Unit,
    onSearchQueryChanged: (CheckPhoneScreenEvent) -> Unit,
    countrySearch: List<CountryData>,
    suggested: List<CountryData>,
    filtered: List<CountryData>,
    onEvent: (CheckPhoneScreenEvent) -> Unit,
    onCountrySelected: (CountryData) -> Unit,
    onClose: () -> Unit,
    sheetHeight: Dp,
    modifier: Modifier = Modifier,
    imageLoader: ImageLoader,
) {

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(sheetHeight)
            .padding(horizontal = 20.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = "Đóng",
            colorFilter = ColorFilter.tint(Color.Black),
            modifier = Modifier
                .size(12.dp)
                .align(Alignment.End)
                .clickable { onClose() }
        )

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = countrySearchQuery,
            onValueChange = {
                onSearchQueryChanged(CheckPhoneScreenEvent.CountrySearchChanged(it))
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            placeholder = {
                Text(
                    stringResource(id = L10nR.string.check_phone_search_placeholder),
                    color = Color(0xFF8E8E93)
                )
            },
            trailingIcon = {
                if (countrySearchQuery.isNotEmpty()) {
                    IconButton(onClick = { onEvent(CheckPhoneScreenEvent.CountrySearchChanged("")) }) {
                        Icon(Icons.Default.Close, contentDescription = "Xóa")
                    }
                }
            },

            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF595959))
            },
            singleLine = true,
            shape = RoundedCornerShape(100.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                cursorColor = Color.Black,
                focusedTextColor = Color.Black,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent
            )
        )

        Spacer(Modifier.height(24.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (countrySearch.isNotEmpty()) {
                itemsIndexed(countrySearch) { index, c ->
                    val isFirst = index == 0
                    val isLast = index == countrySearch.lastIndex
                    val cornerRadius = when {
                        countrySearch.size == 1 -> RoundedCornerShape(20.dp)
                        isFirst -> RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                        isLast -> RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
                        else -> RoundedCornerShape(0.dp)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cornerRadius)
                            .background(Color.White)
                    ) {
                        CountryOption(
                            imageUrl = c.imageUrl,
                            countryName = "${c.name} (${c.code})",
                            isSelected = c.code == selectedCountry.code,
                            onClick = {
                                onCountrySelected(c)
                            },
                            imageLoader = imageLoader
                        )
                    }
                }
            } else {
                if (suggested.isNotEmpty()) {
                    item {
                        Text(
                            stringResource(id = L10nR.string.check_phone_suggested_countries),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color(0xFF595959)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        Spacer(Modifier.height(8.dp))
                    }

                    itemsIndexed(suggested) { index, c ->
                        val isFirst = index == 0
                        val isLast = index == suggested.lastIndex
                        val cornerRadius = when {
                            suggested.size == 1 -> RoundedCornerShape(20.dp)
                            isFirst -> RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                            isLast -> RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
                            else -> RoundedCornerShape(0.dp)
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(cornerRadius)
                                .background(Color.White)
                        ) {
                            CountryOption(
                                imageUrl = c.imageUrl,
                                countryName = "${c.name} (${c.code})",
                                isSelected = c.code == selectedCountry.code,
                                onClick = {
                                    onCountrySelected(c)
                                },
                                imageLoader = imageLoader
                            )
                        }
                    }

                    item {
                        Spacer(Modifier.height(24.dp))
                    }
                }

                item {
                    Text(
                        stringResource(id = L10nR.string.check_phone_all_countries),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF595959)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Spacer(Modifier.height(8.dp))
                }

                itemsIndexed(filtered) { index, c ->
                    val isFirst = index == 0
                    val isLast = index == filtered.lastIndex
                    val cornerRadius = when {
                        filtered.size == 1 -> RoundedCornerShape(20.dp)
                        isFirst -> RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                        isLast -> RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
                        else -> RoundedCornerShape(0.dp)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cornerRadius)
                            .background(Color.White)
                    ) {
                        CountryOption(
                            imageUrl = c.imageUrl,
                            countryName = "${c.name} (${c.code})",
                            isSelected = c.code == selectedCountry.code,
                            onClick = {
                                onCountrySelected(c)
                            },
                            imageLoader = imageLoader
                        )
                    }
                }

                item {
                    Spacer(Modifier.height(48.dp))
                }
            }
        }
    }
}


@Composable
fun CountryOption(
    imageUrl: String,
    countryName: String,
    onClick: () -> Unit,
    isSelected: Boolean,
    imageLoader: ImageLoader,
) {

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 16.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(imageUrl)
                    .crossfade(true)
                    .build(),
                imageLoader = imageLoader,
                contentDescription = "Cờ của $countryName",
                modifier = Modifier
                    .size(width = 28.dp, height = 20.dp)
                    .clip(RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(12.dp))

            Text(
                text = countryName,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = Color(0xFF131313),
                    textAlign = TextAlign.Start
                ),
                modifier = Modifier.weight(1f)
            )

            if (isSelected) {
                Icon(
                    painter = painterResource(id = R.drawable.check),
                    contentDescription = "Đã chọn",
                    modifier = Modifier.size(20.dp),
                    tint = Color(0xFF24A85D)
                )
            }
        }
    }
}


@Composable
private fun TermsAndPolicyText(
    onTermsClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    onEmailClick: () -> Unit,
) {
    val termsOfServiceString = stringResource(id = L10nR.string.all_terms_of_service)
    val privacyPolicyString = stringResource(id = L10nR.string.all_privacy_policy)
    val baseString = stringResource(
        id = L10nR.string.check_phone_terms_text,
        termsOfServiceString,
        privacyPolicyString
    )

    val firstIndexOfTerms =
        remember(baseString, termsOfServiceString) { baseString.indexOf(termsOfServiceString) }
    val lastIndexOfTerms = remember(
        firstIndexOfTerms,
        termsOfServiceString
    ) { firstIndexOfTerms + termsOfServiceString.length }

    val firstIndexOfPrivacy =
        remember(baseString, privacyPolicyString) { baseString.indexOf(privacyPolicyString) }
    val lastIndexOfPrivacy = remember(
        firstIndexOfPrivacy,
        privacyPolicyString
    ) { firstIndexOfPrivacy + privacyPolicyString.length }

    val emailText = "support@vlocorp.com"
    val firstIndexOfEmail = remember(baseString, emailText) { baseString.indexOf(emailText) }
    val lastIndexOfEmail =
        remember(firstIndexOfEmail, emailText) { firstIndexOfEmail + emailText.length }

    Text(
        text = buildAnnotatedString {
            append(baseString)

            // Terms of Service link
            addLink(
                LinkAnnotation.Clickable(
                    tag = "TERMS",
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            fontWeight = FontWeight.Bold
                        )
                    ),
                ) { onTermsClick() },
                start = firstIndexOfTerms,
                end = lastIndexOfTerms
            )

            // Privacy Policy link
            addLink(
                LinkAnnotation.Clickable(
                    tag = "PRIVACY",
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            fontWeight = FontWeight.Bold
                        )
                    )
                ) { onPrivacyClick() },
                start = firstIndexOfPrivacy,
                end = lastIndexOfPrivacy
            )

            addLink(
                LinkAnnotation.Clickable(
                    tag = "EMAIL",
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            color = Color(0xFF24A85D),
                        )
                    )
                ) { onEmailClick() },
                start = firstIndexOfEmail,
                end = lastIndexOfEmail
            )
        },
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Normal,
            color = Color(0xFF969696),
            textAlign = TextAlign.Center
        )
    )
}

data class CountryData(
    val imageUrl: String,
    val name: String,
    val code: String,
    val regionCode: String,
)