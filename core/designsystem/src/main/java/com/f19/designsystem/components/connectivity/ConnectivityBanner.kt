package com.f19.designsystem.components.connectivity

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.designsystem.components.MaxWidthRow
import com.f19.designsystem.extensions.consumeTaps
import com.f19.l10n.R as stringR

@Composable
fun ConnectivitySnackbar() {
    val status by rememberNetworkStatus()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(status) {
        when (status) {
            NetworkStatus.Offline -> {
                snackbarHostState.showSnackbar("", duration = SnackbarDuration.Indefinite)
            }

            NetworkStatus.Online -> {
                snackbarHostState.currentSnackbarData?.dismiss()
            }

            else -> { }
        }
    }

    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.statusBarsPadding().consumeTaps()
    ) { snackbarData ->
        MaxWidthRow(
            modifier = Modifier
                .background(color = Color(0xFF4A4A4A))
                .padding(
                    vertical = 4.dp,
                    horizontal = 16.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(stringR.string.lostInternetSnackbar_message),
                fontSize = 14.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )

            Button(
                onClick = {
                    context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF4A4A4A)
                ),
                contentPadding = PaddingValues(
                    vertical = 6.dp,
                    horizontal = 12.dp
                )
            ) {
                Text(
                    text = stringResource(stringR.string.lostInternetSnackbar_action),
                    fontSize = 12.sp,
                )
            }
        }
    }
}
