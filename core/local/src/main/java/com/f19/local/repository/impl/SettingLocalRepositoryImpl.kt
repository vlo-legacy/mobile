package com.f19.local.repository.impl

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.f19.local.constants.PreferencesKeys
import com.f19.local.constants.PreferencesKeys.DATA_STORE_NAME
import com.f19.local.repository.SettingLocalRepository
import com.f19.model.AppConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SettingLocalRepositoryImpl @Inject constructor(private val context: Context) :
    SettingLocalRepository {

    private val Context.datastore by preferencesDataStore(name = DATA_STORE_NAME)

    override suspend fun toggleThemeMode() {
        context.datastore.edit { preferences ->
            preferences[PreferencesKeys.IS_DARK_MODE] =
                !(preferences[PreferencesKeys.IS_DARK_MODE] ?: false)
        }
    }

    override fun isDarkMode(): Flow<Boolean> {
        return context.datastore.data.map { preferences ->
            preferences[PreferencesKeys.IS_DARK_MODE] ?: false
        }
    }

    override suspend fun toggleQuoteStyle() {
        context.datastore.edit { preferences ->
            preferences[PreferencesKeys.IS_CARD_STYLE] =
                !(preferences[PreferencesKeys.IS_CARD_STYLE] ?: false)
        }
    }

    override fun isCardStyle(): Flow<Boolean> {
        return context.datastore.data.map { preferences ->
            preferences[PreferencesKeys.IS_CARD_STYLE] ?: false
        }
    }

    override suspend fun updateLanguage(language: String) {
        context.datastore.edit { preferences ->
            preferences[PreferencesKeys.LANGUAGE] = language
        }
    }

    override fun getLanguage(): Flow<String> {
        return context.datastore.data.map { preferences ->
            preferences[PreferencesKeys.LANGUAGE] ?: ""
        }
    }

    override fun getAppConfig(): Flow<AppConfig> {
        return context.datastore.data.map { preferences ->
            val currentLanguage = preferences[PreferencesKeys.LANGUAGE] ?: "vi"
            Log.d("GetConfigUseCase", "Current language: $currentLanguage")
            AppConfig(
                isDarkMode = preferences[PreferencesKeys.IS_DARK_MODE] ?: false,
                isCardStyle = preferences[PreferencesKeys.IS_CARD_STYLE] ?: true,
                language = preferences[PreferencesKeys.LANGUAGE] ?: "vi",
                isShowPermission = preferences[PreferencesKeys.IS_SHOW_PERMISSION] ?: true
            )
        }
    }

    override suspend fun toggleShowPermission(status: Boolean) {
//        context.datastore.edit { preferences ->
//            preferences[PreferencesKeys.IS_SHOW_PERMISSION] =
//                !(preferences[PreferencesKeys.IS_SHOW_PERMISSION] ?: true)
//        }
        context.datastore.edit { preferences ->
            preferences[PreferencesKeys.IS_SHOW_PERMISSION] = status
        }
    }

    override fun isShowPermission(): Flow<Boolean> {
        return context.datastore.data.map { preferences ->
            preferences[PreferencesKeys.IS_SHOW_PERMISSION] ?: true
        }
    }

    override suspend fun clearCache() {
        context.datastore.edit { preferences ->
            // Clear all preferences - without Language
            preferences[PreferencesKeys.IS_CARD_STYLE] = true
            preferences[PreferencesKeys.IS_DARK_MODE] = true
            preferences[PreferencesKeys.IS_SHOW_PERMISSION] = true

            // Clear all preferences
            // preferences.clear()
        }
    }
}