package com.f19.common.utils

import android.content.Context
import android.content.Intent

fun shareInfoPlus(context: Context, text: String,title: String) {
    val shareIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(
            Intent.EXTRA_TEXT,
            text
        )
        type = "text/plain"
    }
    context.startActivity(Intent.createChooser(shareIntent, title))
}