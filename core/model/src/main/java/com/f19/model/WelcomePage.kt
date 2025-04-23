package com.f19.model

import androidx.annotation.DrawableRes

data class WelcomePage(
    @DrawableRes val imageRes: Int,
    val title: String,
    val subtitle: String
)
