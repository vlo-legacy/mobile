package com.f19.message.presentation.pinLock.unlock

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.f19.common.extensions.safeCollectFlow
import com.f19.common.utils.BiometricUtil
import com.f19.designsystem.components.MaxSizeColumn
import com.f19.designsystem.extensions.outsideClickHideKeyboard
import com.f19.message.presentation.pinLock.BasePINLockScreen
import com.f19.resource.R
import com.f19.l10n.R as stringR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun UnlockMessagePinScreen(
    onAuthenticated: () -> Unit,
    onCancelAuthenticate: () -> Unit,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val viewModel = hiltViewModel<UnlockMessagePinViewModel>()
    val enteredPIN = viewModel.pinEntered.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.resetPinEntered()
        lifecycleOwner.safeCollectFlow(viewModel.validatePinState) {
            if (it) {
                onAuthenticated()
            }
        }
    }

    BackHandler {
        onCancelAuthenticate()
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
                    text = stringResource(stringR.string.unlockMessagePIN_topBarTitle),
                    color = Color(0xFF131313),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                )
            },
            navigationIcon = {
                IconButton(onClick = onCancelAuthenticate) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = "Back",
                        tint = Color.Black
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )
        HorizontalDivider(color = Color(0x0A000000))

        BasePINLockScreen(
            title = stringResource(stringR.string.unlockMessagePIN_subtitle),
            enteredPIN = enteredPIN.value,
            isEnableBiometric = viewModel.isEnableBiometric,
            onDigitPressed = viewModel::onDigitPressed,
            onDeletePress = viewModel::onDelete,
            onBiometricPress = {
                BiometricUtil.showBiometricPrompt(
                    activity = activity as FragmentActivity,
                    title = context.getString(stringR.string.unlockMessagePIN_biometricTitle),
                    subtitle = "",
                    description = context.getString(stringR.string.unlockMessagePIN_biometricDescription),
                    negativeButton = context.getString(stringR.string.postCallDialog_cancel),
                    onSuccess = {
                        onAuthenticated()
                    },
                    onError = {}
                )
            }
        )
    }
}