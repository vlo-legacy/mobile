package com.f19.message.presentation.pinLock.setting

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.common.utils.BiometricUtil
import com.f19.designsystem.components.MaxSizeColumn
import com.f19.designsystem.components.MaxWidthColumn
import com.f19.designsystem.components.MaxWidthRow
import com.f19.designsystem.components.rememberState
import com.f19.designsystem.components.switch.CustomIOSSwitch
import com.f19.designsystem.extensions.outsideClickHideKeyboard
import com.f19.resource.R
import com.f19.l10n.R as stringR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingMessageLockScreen(
    onBack: () -> Unit,
    navigateToSetupPIN: () -> Unit,
) {
    LocalBottomNavigationVisibility.current.value = false

    val context = LocalContext.current
    val activity = LocalActivity.current

    val isBiometricAvailable = remember { BiometricUtil.canAuthenticate(context) }

    val viewModel = hiltViewModel<SettingMessagePINViewModel>()
    val isEnabledPIN = viewModel.isEnabledPIN.collectAsStateWithLifecycle()
    val isEnabledBiometric = viewModel.isEnabledBiometric.collectAsStateWithLifecycle()


    val (isShowConfirmDeleteDialog, setShowConfirmDeleteDialog) = rememberState { false }

    if (isShowConfirmDeleteDialog)
        ConfirmDisablePIN(
            onDismiss = { setShowConfirmDeleteDialog(false) },
            onConfirm = {
                setShowConfirmDeleteDialog(false)
                viewModel.togglePINLock(false)
                onBack()
            }
        )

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
                    text = stringResource(stringR.string.settingMessagePIN_topBarTitle),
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

        Spacer(Modifier.height(4.dp))

        MaxSizeColumn(
            modifier = Modifier.padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SettingItem(
                title = stringResource(stringR.string.settingMessagePIN_enablePIN_title),
                subtitle = stringResource(stringR.string.settingMessagePIN_enablePIN_subtitle),
                isChecked = isEnabledPIN.value,
                onToggle = { enabled ->
                    if (enabled) navigateToSetupPIN()
                    else setShowConfirmDeleteDialog(true)
                }
            )

            Spacer(Modifier.height(19.dp))

            if (isBiometricAvailable) {
                SettingItem(
                    title = stringResource(stringR.string.settingMessagePIN_biometric_title),
                    subtitle = stringResource(stringR.string.settingMessagePIN_biometric_subtitle),
                    isChecked = isEnabledBiometric.value,
                    onToggle = { enabled ->
                        if (enabled) {
                            BiometricUtil.showBiometricPrompt(
                                activity = activity as FragmentActivity,
                                title = context.getString(stringR.string.confirmMessagePIN_enableBiometricBottomSheet_biometricTitle),
                                subtitle = "",
                                description = context.getString(stringR.string.confirmMessagePIN_enableBiometricBottomSheet_biometricDescription),
                                negativeButton = context.getString(stringR.string.postCallDialog_cancel),
                                onSuccess = {
                                    viewModel.toggleBiometricAuthentication(true)
                                },
                                onError = {}
                            )
                        } else {
                            viewModel.toggleBiometricAuthentication(false)
                        }
                    }
                )
            }

            Spacer(Modifier.height(15.dp))

            if (isEnabledPIN.value) {
                Button(
                    onClick = navigateToSetupPIN,
                    shape = RoundedCornerShape(100.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD0FECF),
                        contentColor = Color(0xFF15603E)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_change_password),
                        contentDescription = null,
                    )

                    Spacer(Modifier.width(12.dp))

                    Text(
                        text = stringResource(stringR.string.settingMessagePIN_changePIN),
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingItem(
    title: String,
    subtitle: String,
    isChecked: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    MaxWidthRow {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF333333),
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = Color(0xFF595959),
            )
        }

        CustomIOSSwitch(
            checked = isChecked,
            onCheckedChange = onToggle
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ConfirmDisablePIN(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ),
        modifier = Modifier
            .padding(horizontal = 6.dp)
    ) {
        MaxWidthColumn(
            modifier = Modifier
                .background(
                    Color.White,
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(
                    vertical = 10.dp,
                    horizontal = 20.dp
                )
        ) {
            Text(
                text = stringResource(id = stringR.string.settingMessagePIN_confirmDisablePINDialog_title),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF333333)
                )
            )

            Spacer(Modifier.height(5.dp))

            MaxWidthRow(
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(100.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = Color(0x1A000000)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color(0xB2333333),
                    ),
                    contentPadding = PaddingValues(
                        vertical = 7.dp,
                        horizontal = 15.dp
                    )
                ) {
                    Text(
                        text = stringResource(id = stringR.string.settingMessagePIN_confirmDisablePINDialog_negativeButton),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    )
                }

                Spacer(Modifier.width(6.dp))

                Button(
                    onClick = onConfirm,
                    shape = RoundedCornerShape(100.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0x33E23744),
                        contentColor = Color(0xFFE23744)
                    ),
                    contentPadding = PaddingValues(
                        vertical = 7.dp,
                        horizontal = 15.dp
                    )
                ) {
                    Text(
                        text = stringResource(id = stringR.string.settingMessagePIN_confirmDisablePINDialog_positiveButton),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    )
                }
            }
        }
    }
}
