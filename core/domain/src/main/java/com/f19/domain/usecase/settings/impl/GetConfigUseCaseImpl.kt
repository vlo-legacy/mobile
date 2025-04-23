package com.f19.domain.usecase.settings.impl

import com.f19.domain.usecase.settings.GetConfigUseCase
import com.f19.local.repository.SettingLocalRepository
import com.f19.model.AppConfig
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetConfigUseCaseImpl @Inject constructor(
    private val settingLocalRepository: SettingLocalRepository
) : GetConfigUseCase {
    override fun getAppConfig(): Flow<AppConfig> = settingLocalRepository.getAppConfig()

}