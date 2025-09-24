package com.f19.domain.usecase.call.impl

import com.f19.local.model.BlockByCountryEntity
import com.f19.local.repository.BlockByCountryLocalRepository
import com.f19.model.response.BlockedCountryItemDomainEntity
import com.f19.remote.call.CallRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetBlockedCountriesUseCase @Inject constructor(
    private val repo: CallRepository,
    private val localRepository: BlockByCountryLocalRepository
) {
    suspend operator fun invoke(page: Int, size: Int) = repo.getBlockedCountries(page, size)
    
    /**
     * Lấy Flow để lắng nghe thay đổi blocked countries từ local database
     */
    fun getBlockedCountriesFlow(): Flow<List<BlockedCountryItemDomainEntity>?> {
        return localRepository.getAllCountries().map { entities ->
            entities?.map { entity ->
                entity.toDomainEntity()
            }
        }
    }
}

/**
 * Extension function để chuyển đổi BlockByCountryEntity sang BlockedCountryItemDomainEntity
 */
private fun BlockByCountryEntity.toDomainEntity(): BlockedCountryItemDomainEntity {
    return BlockedCountryItemDomainEntity(
        id = this.id.toString(),
        countryCode = this.countryCode,
        phoneCode = this.phoneCode,
        countryName = this.countryName,
        createdAt = this.createdAt.toString(),
        updatedAt = this.createdAt.toString()
    )
}
