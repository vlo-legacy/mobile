package com.f19.common.base_activity

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.appcompat.app.AppCompatDelegate
import com.f19.common.locale_helper.LocaleHelper

abstract class BaseActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrapContext(newBase))
    }

    override fun onResume() {
        super.onResume()
        // ép lại locale mỗi lần task trở về foreground
        val locales = AppCompatDelegate.getApplicationLocales()
        if (!locales.isEmpty) {
            AppCompatDelegate.setApplicationLocales(locales)
        }
    }
}
