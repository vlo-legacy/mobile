package com.f19.message.presentation.pinLock.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.common.extensions.safeCollectFlow
import com.f19.designsystem.components.MaxSizeColumn
import com.f19.designsystem.extensions.outsideClickHideKeyboard
import com.f19.message.presentation.pinLock.BasePINLockScreen
import com.f19.resource.R
import com.f19.l10n.R as stringR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SetupMessagePinScreen(
    navigateToConfirmPin: (String) -> Unit,
    onBack: () -> Unit,
) {
    LocalBottomNavigationVisibility.current.value = false

    val lifecycleOwner = LocalLifecycleOwner.current

    val viewModel = viewModel<SetupMessagePINViewModel>()
    val enteredPIN = viewModel.pinEntered.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.resetPinEntered()
        lifecycleOwner.safeCollectFlow(viewModel.isFinishInputPin) {
            navigateToConfirmPin(it)
        }
    }

    MaxSizeColumn(
        modifier = Modifier
            .outsideClickHideKeyboard()
            .background(Color.White)
            .padding(bottom = 16.dp)
            .safeDrawingPadding(),
    ) {
        TopAppBar(
            title = {
                Text(
                    text = stringResource(stringR.string.setupMessagePIN_topBarTitle),
                    color = Color(0xFF131313),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.arrow_back),
                        contentDescription = "Back",
                        tint = Color.Black
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )
        HorizontalDivider(color = Color(0x0A000000))

        BasePINLockScreen(
            title = stringResource(stringR.string.setupMessagePIN_subtitle),
            enteredPIN = enteredPIN.value,
            isEnableBiometric = false,
            onDigitPressed = viewModel::onDigitPressed,
            onDeletePress = viewModel::onDelete,
        )
    }
}