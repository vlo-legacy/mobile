package com.f19.message.presentation.pinLock

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.designsystem.components.MaxSizeColumn

@Composable
internal fun BasePINLockScreen(
    title: String,
    enteredPIN: String,
    isEnableBiometric: Boolean,
    onDigitPressed: (String) -> Unit,
    onDeletePress: () -> Unit,
    onBiometricPress: () -> Unit = {},
) {
    LaunchedEffect(Unit) {
        if (isEnableBiometric)
            onBiometricPress()
    }

    MaxSizeColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(46.dp))

        Text(
            text = title,
            fontSize = 16.sp,
            color = Color(0xFF1C1C1E),
        )

        Spacer(Modifier.height(24.dp))

        PINDigits(pinEntered = enteredPIN)

        Spacer(Modifier.weight(1f))

        KeyPad(
            enableBiometric = isEnableBiometric,
            onDigitPressed = onDigitPressed,
            onDeletePress = onDeletePress,
            onBiometricPress = onBiometricPress
        )
    }
}