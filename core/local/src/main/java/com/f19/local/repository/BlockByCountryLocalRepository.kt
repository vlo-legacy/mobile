package com.f19.local.repository

import com.f19.local.dao.BlockByCountryDAO
import com.f19.local.model.BlockByCountryEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface BlockByCountryLocalRepository {
    fun getAllCountries(): Flow<List<BlockByCountryEntity>?>
    suspend fun getCountryById(id: String): BlockByCountryEntity?
    suspend fun getCountryByPhoneCode(phoneCode: String): BlockByCountryEntity?
    suspend fun isPhoneCodeExists(phoneCode: String): Boolean
    suspend fun insertCountry(country: BlockByCountryEntity)
    suspend fun insertAllCountries(countries: List<BlockByCountryEntity>)
    suspend fun updateCountry(country: BlockByCountryEntity)
    suspend fun deleteCountry(country: BlockByCountryEntity)
    suspend fun deleteCountryById(id: String)
    suspend fun deleteCountryByPhoneCode(phoneCode: String)
    suspend fun deleteAllCountries()
    suspend fun getCountriesCount(): Int
}
