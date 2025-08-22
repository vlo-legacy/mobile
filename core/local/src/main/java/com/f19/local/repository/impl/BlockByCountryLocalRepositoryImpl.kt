package com.f19.local.repository.impl

import com.f19.local.dao.BlockByCountryDAO
import com.f19.local.model.BlockByCountryEntity
import com.f19.local.repository.BlockByCountryLocalRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class BlockByCountryLocalRepositoryImpl @Inject constructor(
    private val blockByCountryDAO: BlockByCountryDAO
) : BlockByCountryLocalRepository {
    
    override fun getAllCountries(): Flow<List<BlockByCountryEntity>?> {
        return blockByCountryDAO.getAll()
    }
    
    override suspend fun getCountryById(id: String): BlockByCountryEntity? {
        return blockByCountryDAO.getById(id)
    }
    
    override suspend fun getCountryByPhoneCode(phoneCode: String): BlockByCountryEntity? {
        return blockByCountryDAO.getByPhoneCode(phoneCode)
    }
    
    override suspend fun isPhoneCodeExists(phoneCode: String): Boolean {
        return blockByCountryDAO.isPhoneCodeExists(phoneCode)
    }
    
    override suspend fun insertCountry(country: BlockByCountryEntity) {
        blockByCountryDAO.insert(country)
    }
    
    override suspend fun insertAllCountries(countries: List<BlockByCountryEntity>) {
        blockByCountryDAO.insertAll(countries)
    }
    
    override suspend fun updateCountry(country: BlockByCountryEntity) {
        blockByCountryDAO.update(country)
    }
    
    override suspend fun deleteCountry(country: BlockByCountryEntity) {
        blockByCountryDAO.delete(country)
    }
    
    override suspend fun deleteCountryById(id: String) {
        blockByCountryDAO.deleteById(id)
    }
    
    override suspend fun deleteCountryByPhoneCode(phoneCode: String) {
        blockByCountryDAO.deleteByPhoneCode(phoneCode)
    }
    
    override suspend fun deleteAllCountries() {
        blockByCountryDAO.deleteAll()
    }
    
    override suspend fun getCountriesCount(): Int {
        return blockByCountryDAO.getCount()
    }
}
