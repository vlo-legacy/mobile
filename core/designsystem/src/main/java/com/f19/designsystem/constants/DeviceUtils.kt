package com.f19.designsystem.constants

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object DeviceUtils {

    @Composable
    fun statusBarHeight(): Dp {
        val insets = WindowInsets.Companion.statusBars.asPaddingValues()
        return insets.calculateTopPadding()
    }

    @Composable
    fun navigationBarHeight(): Dp {
        val insets = WindowInsets.Companion.navigationBars.asPaddingValues()
        return insets.calculateBottomPadding()
    }

    @SuppressLint("ConfigurationScreenWidthHeight")
    @Composable
    fun screenHeight(): Dp {
        val configuration = LocalConfiguration.current
        return configuration.screenHeightDp.dp
    }

    @SuppressLint("ConfigurationScreenWidthHeight")
    @Composable
    fun screenWidth(): Dp {
        val configuration = LocalConfiguration.current
        return configuration.screenWidthDp.dp
    }

    @Composable
    fun density(): Density {
        return LocalDensity.current
    }
}