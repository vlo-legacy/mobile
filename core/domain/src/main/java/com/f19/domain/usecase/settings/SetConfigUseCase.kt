package com.f19.domain.usecase.settings

import kotlinx.coroutines.flow.Flow

interface SetConfigUseCase {
    suspend fun toggleTheme()
    suspend fun updateLanguage(language: String)
    suspend fun toggleCardStyle()
    suspend fun clearCache()
    suspend fun toggleShowPermission(status: Boolean)

//    suspend fun isShowPermission(): Flow<Boolean>
}