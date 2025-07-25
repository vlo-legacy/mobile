package com.f19.call.db_auto.importer

import android.content.Context
import android.util.Base64
import android.util.Log
import com.f19.call.extensions.blockContactDB
import com.f19.domain.usecase.call.GetSpamListUseCase
import com.f19.local.model.BlockContactEntity
import com.f19.local.security.DHKeyExchangeUtils
import com.f19.local.security.KeyStoreCrypto
import com.f19.model.BlockContact
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SpamListImporter @Inject constructor(
    private val context: Context,
    private val getSpamListUseCase: GetSpamListUseCase
) {

    private val progressTracker = SpamImportProgressTracker(context)

    suspend fun execute(aesKey: String) {
        val paginationInfo = getPaginationInfo() ?: throw Exception("Cannot get pagination info")
        val (totalCount, pageSize, totalPages) = paginationInfo

        Log.d("SpamListImporter", "Start fetching 10M spam records: total=$totalCount, pages=$totalPages")
        
        // Bắt đầu tracking progress
        progressTracker.startImport(totalPages, totalCount)
        
        // Sử dụng batch processing để tránh memory overflow
        fetchAllPagesInBatches(aesKey, totalPages, pageSize)
        saveHashKey(aesKey)
        
        // Hoàn thành import
        progressTracker.completeImport()
    }

    private suspend fun getPaginationInfo(): Triple<Long, Int, Int>? {
        return try {
            val result = getSpamListUseCase.execute(
                version = "1.0",
                appVersion = "1.0.0",
                page = 0,
                size = 10000
            )

            result.fold(
                onSuccess = { response ->
                    val totalCount = response.data.totalCount
                    val pageSize = response.data.size.toInt()
                    val totalPages = response.data.totalPages.toInt()
                    Triple(totalCount, pageSize, totalPages)
                },
                onFailure = {
                    Log.e("SpamListImporter", "Failed to get pagination info", it)
                    null
                }
            )
        } catch (e: Exception) {
            Log.e("SpamListImporter", "Exception getting pagination info", e)
            null
        }
    }

    private suspend fun fetchAllPagesInBatches(aesKey: String, totalPages: Int, pageSize: Int) {
        val batchSize = 100 // Process 100 pages at a time
        val totalBatches = (totalPages + batchSize - 1) / batchSize
        var totalImportedRecords = 0L
        
        Log.d("SpamListImporter", "Processing $totalPages pages in $totalBatches batches")
        
        for (batchIndex in 0 until totalBatches) {
            val startPage = batchIndex * batchSize
            val endPage = minOf(startPage + batchSize, totalPages)
            
            Log.d("SpamListImporter", "Processing batch ${batchIndex + 1}/$totalBatches (pages $startPage-$endPage)")
            
            // Process batch
            for (currentPage in startPage until endPage) {
                try {
                    val result = getSpamListUseCase.execute(
                        version = "1.0",
                        appVersion = "1.0.0",
                        page = currentPage,
                        size = pageSize
                    )

                    result.fold(
                        onSuccess = { response ->
                            if (response.data.data.isNotEmpty()) {
                                val decryptedJson = DHKeyExchangeUtils.decryptWithUserKey(
                                    response.data.data[0].encryptedData, aesKey
                                )
                                val importedCount = parseAndSaveSpamList(decryptedJson)
                                totalImportedRecords += importedCount
                                
                                // Cập nhật progress
                                progressTracker.updateProgress(currentPage + 1, totalImportedRecords)
                                
                                Log.d("SpamListImporter", "Successfully processed page $currentPage, imported $importedCount records")
                            }
                            delay(50) // Rate limiting để tránh overwhelm server
                        },
                        onFailure = {
                            Log.e("SpamListImporter", "Failed to fetch page $currentPage", it)
                            throw it
                        }
                    )
                } catch (e: Exception) {
                    Log.e("SpamListImporter", "Exception on page $currentPage", e)
                    throw e
                }
            }
            
            // Delay between batches để tránh overwhelming system
            delay(1000)
            Log.d("SpamListImporter", "Completed batch ${batchIndex + 1}/$totalBatches")
        }
        
        Log.d("SpamListImporter", "All batches completed successfully. Total imported: $totalImportedRecords")
    }

    private suspend fun parseAndSaveSpamList(decrypted: String): Int {
        return try {
            val gson = Gson()
            val listType = object : TypeToken<List<BlockContact>>() {}.type
            val blockContactList: List<BlockContact> = gson.fromJson(decrypted, listType)

            withContext(Dispatchers.IO) {
                val blockContactEntities = blockContactList.map {
                    BlockContactEntity(
                        phone = it.phone,
                        name = it.name,
                        spamType = it.spamType,
                        countryCode = it.countryCode
                    )
                }
                context.blockContactDB.insertAll(blockContactEntities)
                Log.d("SpamListImporter", "Saved ${blockContactEntities.size} spam records to database")
                blockContactEntities.size
            }
        } catch (e: Exception) {
            Log.e("SpamListImporter", "Error parsing spam list", e)
            throw e
        }
    }

    private suspend fun saveHashKey(aesKey: String) {
        try {
            val result = getSpamListUseCase.execute(
                version = "1.0",
                appVersion = "1.0.0",
                page = 0,
                size = 1
            )

            result.fold(
                onSuccess = { response ->
                    if (response.data.data.size > 1) {
                        val decryptedHashKey = DHKeyExchangeUtils.decryptWithUserKey(
                            response.data.data[1].encryptedData, aesKey
                        )
                        KeyStoreCrypto.wrapAndStoreHashKey(context, decryptedHashKey)
                        Log.d("HashKey", "Successfully stored hash key in keystore")
                    }
                },
                onFailure = {
                    Log.e("SpamListImporter", "Failed to get hash key", it)
                }
            )
        } catch (e: Exception) {
            Log.e("SpamListImporter", "Error saving hash key", e)
        }
    }
    
    fun getProgressTracker(): SpamImportProgressTracker {
        return progressTracker
    }
}