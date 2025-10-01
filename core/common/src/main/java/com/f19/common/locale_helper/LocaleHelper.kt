package com.f19.common.locale_helper

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

object LocaleHelper {

    /**
     * Đổi ngôn ngữ app và tự recreate Activity để cập nhật UI
     */
    fun setLocale(languageTag: String, activity: Activity? = null) {
        val locales = LocaleListCompat.forLanguageTags(languageTag)
        AppCompatDelegate.setApplicationLocales(locales)

        // Buộc Activity reload để strings được apply
        activity?.recreate()
    }

    /**
     * Lấy locale hiện tại của app
     */
    fun getCurrentLocale(): Locale? {
        val locales = AppCompatDelegate.getApplicationLocales()
        return if (!locales.isEmpty) locales[0] else null
    }

    /**
     * Gắn lại locale khi Activity attachBaseContext
     */
    fun wrapContext(base: Context): Context {
        val appLocale = AppCompatDelegate.getApplicationLocales()
        return if (!appLocale.isEmpty) {
            val config = Configuration(base.resources.configuration)
            config.setLocale(appLocale[0])
            base.createConfigurationContext(config)
        } else {
            base
        }
    }
}