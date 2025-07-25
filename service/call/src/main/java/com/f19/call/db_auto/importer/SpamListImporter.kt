package com.f19.call.db_auto.importer

import android.content.Context
import android.util.Base64
import android.util.Log
import com.f19.call.extensions.blockContactDB
import com.f19.domain.usecase.call.GetServerPublicKeyUseCase
import com.f19.domain.usecase.call.GetSpamListUseCase
import com.f19.local.model.BlockContactEntity
import com.f19.local.security.DHKeyExchangeUtils
import com.f19.local.security.KeyStoreCrypto
import com.f19.model.BlockContact
import com.f19.model.request.GetServerPublicKeyRequest
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpamListImporter @Inject constructor(
    private val context: Context,
    private val getSpamListUseCase: GetSpamListUseCase,
    private val getServerPublicKeyUseCase: GetServerPublicKeyUseCase
) {

    private val progressTracker = SpamImportProgressTracker(context)

    suspend fun execute() {
        if (progressTracker.isImportCompleted()) {
            Log.d("SpamListImporter", "Import already completed, skipping...")
            return
        }
        
        val aesKey = getOrCreateAESKey()
        
        if (progressTracker.shouldResumeImport()) {
            Log.d("SpamListImporter", "Resuming import from saved progress...")
            resumeImport(aesKey)
        } else {
            Log.d("SpamListImporter", "Starting new import...")
            startNewImport(aesKey)
        }
    }
    
    private suspend fun startNewImport(aesKey: String) {
        val paginationInfo = getPaginationInfoWithRetry(aesKey)
        val (totalCount, pageSize, totalPages) = paginationInfo

        Log.d("SpamListImporter", "Start fetching spam records: total=$totalCount, pages=$totalPages")
        
        progressTracker.startImport(totalPages, totalCount)
        fetchAllPagesInBatches(aesKey, totalPages, pageSize, 0, 0L)
        saveHashKey(aesKey)
        progressTracker.markImportCompleted()
    }
    
    private suspend fun resumeImport(aesKey: String) {
        val savedPaginationInfo = progressTracker.getSavedPaginationInfo()
        if (savedPaginationInfo == null) {
            Log.w("SpamListImporter", "No saved pagination info found, starting new import...")
            startNewImport(aesKey)
            return
        }
        
        val (totalCount, pageSize, totalPages) = savedPaginationInfo
        val startPage = progressTracker.getSavedCurrentPage()
        val startImportedRecords = progressTracker.getSavedImportedRecords()
        
        Log.d("SpamListImporter", "Resuming import from page $startPage with $startImportedRecords records already imported")
        
        fetchAllPagesInBatches(aesKey, totalPages, pageSize, startPage, startImportedRecords)
        saveHashKey(aesKey)
        progressTracker.markImportCompleted()
    }

    private suspend fun getPaginationInfoWithRetry(initialAesKey: String): Triple<Long, Int, Int> {
        var aesKey = initialAesKey
        var retryCount = 0
        val maxRetries = 1

        while (retryCount <= maxRetries) {
            try {
                val paginationInfo = getPaginationInfo(aesKey)
                if (paginationInfo != null) {
                    return paginationInfo
                }
            } catch (e: Exception) {
                Log.w("SpamListImporter", "Failed to get pagination info (attempt ${retryCount + 1})", e)
            }

            retryCount++
            if (retryCount <= maxRetries) {
                Log.d("SpamListImporter", "Retrying with new AES key... (attempt ${retryCount + 1})")
                aesKey = generateNewAESKey()
            }
        }

        throw Exception("Failed to get pagination info after $maxRetries retries")
    }

    private suspend fun getPaginationInfo(aesKey: String): Triple<Long, Int, Int>? {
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

    private suspend fun getOrCreateAESKey(): String {
        return try {
            val aesKeyByte = KeyStoreCrypto.unwrapDH_AESKey(context)
            val aesKeyBase64 = Base64.encodeToString(aesKeyByte, Base64.NO_WRAP)
            Log.d("SpamListImporter", "AES key retrieved from KeyStore successfully")
            aesKeyBase64
        } catch (e: Exception) {
            Log.w("SpamListImporter", "No AES key found in KeyStore, generating new key...", e)
            generateNewAESKey()
        }
    }

    private suspend fun generateNewAESKey(): String {
        try {
            Log.d("SpamListImporter", "Generating new AES key from server...")

            val keyLocalGen = DHKeyExchangeUtils.generateKeyPair()

            val request = GetServerPublicKeyRequest(
                appVersion = "1.0.0",
                platform = "ANDROID",
                clientPublicKey = keyLocalGen.publicKeyBase64.toString()
            )

            val result = getServerPublicKeyUseCase.execute(request)

            return result.fold(
                onSuccess = { response ->
                    try {
                        val serverPublicKey = DHKeyExchangeUtils.base64ToBigInteger(response.data.serverPublicKey)
                        val sharedSecretBytes = DHKeyExchangeUtils.computeSharedSecret(
                            keyLocalGen.privateKey, serverPublicKey
                        )

                        val aesKey = DHKeyExchangeUtils.generateAESKeyFromSharedSecret(sharedSecretBytes)
                        val aesKeyBytes = Base64.decode(aesKey, Base64.DEFAULT)

                        KeyStoreCrypto.wrapAndStoreDH_AESKey(context, aesKeyBytes)

                        Log.d("SpamListImporter", "Successfully generated and stored new AES key")

                        Base64.encodeToString(aesKeyBytes, Base64.NO_WRAP)
                    } catch (e: Exception) {
                        Log.e("SpamListImporter", "Error processing server response", e)
                        throw Exception("Failed to process server response: ${e.message}")
                    }
                },
                onFailure = { exception ->
                    Log.e("SpamListImporter", "Failed to get server public key", exception)
                    throw Exception("Failed to get server public key: ${exception.message}")
                }
            )
        } catch (e: Exception) {
            Log.e("SpamListImporter", "Error generating new AES key", e)
            throw Exception("Failed to generate new AES key: ${e.message}")
        }
    }

    private suspend fun fetchAllPagesInBatches(aesKey: String, totalPages: Int, pageSize: Int, startPage: Int, startImportedRecords: Long) {
        val batchSize = 100
        val totalBatches = (totalPages + batchSize - 1) / batchSize
        var totalImportedRecords = startImportedRecords
        
        Log.d("SpamListImporter", "Processing $totalPages pages in $totalBatches batches (starting from page $startPage)")
        
        for (batchIndex in 0 until totalBatches) {
            val currentPage = startPage + batchIndex * batchSize
            val endPage = minOf(currentPage + batchSize, totalPages)
            
            Log.d("SpamListImporter", "Processing batch ${batchIndex + 1}/$totalBatches (pages $currentPage-$endPage)")
            
            for (page in currentPage until endPage) {
                try {
                    val result = getSpamListUseCase.execute(
                        version = "1.0",
                        appVersion = "1.0.0",
                        page = page,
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
                                
                                val completedPages = page + 1
                                progressTracker.updateProgress(completedPages, totalImportedRecords)
                                
                                Log.d("SpamListImporter", "Successfully processed page $page, imported $importedCount records (total: $totalImportedRecords)")
                            } else {
                                val completedPages = page + 1
                                progressTracker.updateProgress(completedPages, totalImportedRecords)
                                Log.d("SpamListImporter", "Page $page is empty, no records imported")
                            }
                            delay(50)
                        },
                        onFailure = {
                            Log.e("SpamListImporter", "Failed to fetch page $page", it)
                            throw it
                        }
                    )
                } catch (e: Exception) {
                    Log.e("SpamListImporter", "Exception on page $page", e)
                    throw e
                }
            }
            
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