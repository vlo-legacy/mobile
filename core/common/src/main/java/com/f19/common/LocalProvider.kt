package com.f19.common

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf

val LocalBottomNavigationVisibility = compositionLocalOf { mutableStateOf(true) }
