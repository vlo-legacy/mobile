package com.f19.home_container.ui.view.compose

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object NavigationDefaults {
    @Composable
    fun navigationContentColor() = Color(0xff8E8E93)

    @Composable
    fun navigationSelectedItemColor() = Color(0xFF15603E)

    fun navigationSelectedItemTextColor() = Color(0xFF24A85D)

    @Composable
    fun navigationIndicatorColor() = Color(0xFFD0FECF)
}
