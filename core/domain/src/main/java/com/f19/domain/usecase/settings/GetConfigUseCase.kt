package com.f19.domain.usecase.settings

import com.f19.model.AppConfig
import kotlinx.coroutines.flow.Flow

interface GetConfigUseCase {
    fun getAppConfig(): Flow<AppConfig>
}