package com.f19.call.worker

import android.content.Context
import android.util.Base64
import android.util.Log
import com.f19.call.extensions.blockContactBasicDB
import com.f19.call.extensions.blockContactMaxDB
import com.f19.call.extensions.blockContactOffDB
import com.f19.call.extensions.getAppVersion
import com.f19.call.model.ProtectionLevel
import com.f19.domain.usecase.call.GetSpamListUseCase
import com.f19.domain.usecase.call.impl.GetServerPublicKeyUseCase
import com.f19.local.model.BlockContactEntity
import com.f19.local.security.DHKeyExchangeUtils
import com.f19.local.security.KeyStoreCrypto
import com.f19.model.BlockContact
import com.f19.model.common.Resource
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.request.GetServerPublicKeyRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.crypto.BadPaddingException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DailyUpdateManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getSpamListUseCase: GetSpamListUseCase,
    private val getServerPublicKeyUseCase: GetServerPublicKeyUseCase
) {

    companion object {
        private const val TAG = "DailyUpdateManager"
        private const val PAGE_SIZE = 10000
        private const val BATCH_SIZE = 100
        private const val PREFS_NAME = "daily_update_prefs"
        private const val KEY_LAST_UPDATE_DATE = "last_update_date"
        private const val KEY_IMPORTED_VERSION = "imported_version"
        
        // Keys để lưu tiến trình import cho từng protection level
        private const val KEY_IMPORT_PROGRESS_OFF = "import_progress_off"
        private const val KEY_IMPORT_PROGRESS_BASIC = "import_progress_basic"
        private const val KEY_IMPORT_PROGRESS_MAXIMUM = "import_progress_maximum"
    }

    private val updateMutex = Mutex()
    private val prefs = context.getSharedPreferences("secure_prefs", Context.MODE_PRIVATE)

    suspend fun updateAllDatabases(context: Context) {
        updateMutex.withLock {
            try {
                Log.d(TAG, "Starting daily update for all databases...")

                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val lastUpdateDate = prefs.getString(KEY_LAST_UPDATE_DATE, "")
                val importedVersion = prefs.getString(KEY_IMPORTED_VERSION, "1.0")
                
                // Kiểm tra xem đã cập nhật hôm nay chưa
                if (lastUpdateDate == today) {
                    Log.d(TAG, "Already updated today ($today), version($importedVersion), skipping...")
                    return
                }
                
                // Nếu có lastUpdateDate (không phải lần đầu), clear tất cả tiến trình import
//                if (lastUpdateDate?.isNotEmpty()==true) {
//                    Log.d(TAG, "New day detected ($today), clearing all import progress...")
//                    clearAllImportProgress()
//                }

                var totalUpdatedRecords = 0L
                val protectionLevels = listOf(ProtectionLevel.OFF, ProtectionLevel.BASIC, ProtectionLevel.MAXIMUM)
                val updateResults = mutableMapOf<String, Boolean>()
                val recordCounts = mutableMapOf<String, Long>()
                // Tạo AES key mới cho mỗi bảng
                val aesKey = try {
                    generateNewAESKey(context)
                } catch (e: Exception) {
                    return
                }
                
                for (protectionLevel in protectionLevels) {
                    try {
                        val updatedCount = updateDatabaseTable(context, protectionLevel.value,aesKey,importedVersion?:"1.0")
                        totalUpdatedRecords += updatedCount
                        updateResults[protectionLevel.value] = true&&updatedCount!=0L
                        recordCounts[protectionLevel.value] = updatedCount
                        Log.d(TAG, "Successfully updated $protectionLevel: $updatedCount records")
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to update $protectionLevel", e)
                        updateResults[protectionLevel.value] = false
                        recordCounts[protectionLevel.value] = 0L
                        // Tiếp tục với protection level tiếp theo thay vì dừng hoàn toàn
                    }

                    // Delay giữa các bảng để tránh quá tải
                    delay(2000)
                }
                
                // Kiểm tra kết quả cập nhật
                val allThreeTablesUpdated = updateResults.values.all { it } && updateResults.size == 3
                val successfulUpdates = updateResults.values.count { it }
                
                if (allThreeTablesUpdated && totalUpdatedRecords > 0) {
                    updateVersionImport(context, aesKey,"OFF",importedVersion?:"1.0")
                    // Lưu ngày cập nhật sau khi clear progress (để tránh clear progress lần sau)
                    prefs.edit()
                        .putString(KEY_LAST_UPDATE_DATE, today)
                        .apply()
                    clearAllImportProgress()
                }

            } catch (e: Exception) {
                Log.e(TAG, "Error during daily update", e)
                throw e
            }
        }
    }

    /**
     * Clear tất cả tiến trình import khi sang ngày mới
     */
    private fun clearAllImportProgress() {
        prefs.edit()
            .remove(KEY_IMPORT_PROGRESS_OFF)
            .remove(KEY_IMPORT_PROGRESS_BASIC)
            .remove(KEY_IMPORT_PROGRESS_MAXIMUM)
            .apply()
        Log.d(TAG, "Cleared all import progress for new day")
    }
    
    /**
     * Lấy page bắt đầu cho protection level cụ thể
     */
    private fun getStartPageForProtectionLevel(protectionLevel: String): Int {
        val key = when (protectionLevel) {
            ProtectionLevel.OFF.value -> KEY_IMPORT_PROGRESS_OFF
            ProtectionLevel.BASIC.value -> KEY_IMPORT_PROGRESS_BASIC
            ProtectionLevel.MAXIMUM.value -> KEY_IMPORT_PROGRESS_MAXIMUM
            else -> return 0
        }
        return prefs.getInt(key, 0)
    }
    
    /**
     * Lưu tiến trình import cho protection level cụ thể
     */
    private fun saveImportProgress(protectionLevel: String, lastCompletedPage: Int) {
        val key = when (protectionLevel) {
            ProtectionLevel.OFF.value -> KEY_IMPORT_PROGRESS_OFF
            ProtectionLevel.BASIC.value -> KEY_IMPORT_PROGRESS_BASIC
            ProtectionLevel.MAXIMUM.value -> KEY_IMPORT_PROGRESS_MAXIMUM
            else -> return
        }
        prefs.edit()
            .putInt(key, lastCompletedPage + 1) // Lưu page tiếp theo để import
            .apply()
        Log.d(TAG, "Saved import progress for $protectionLevel: next page to import = ${lastCompletedPage + 1}")
    }
    
    /**
     * Clear tiến trình import cho protection level cụ thể (khi hoàn thành)
     */
    private fun clearImportProgress(protectionLevel: String) {
        val key = when (protectionLevel) {
            ProtectionLevel.OFF.value -> KEY_IMPORT_PROGRESS_OFF
            ProtectionLevel.BASIC.value -> KEY_IMPORT_PROGRESS_BASIC
            ProtectionLevel.MAXIMUM.value -> KEY_IMPORT_PROGRESS_MAXIMUM
            else -> return
        }
        prefs.edit()
            .remove(key)
            .apply()
        Log.d(TAG, "Cleared import progress for $protectionLevel (completed)")
    }

    private suspend fun updateDatabaseTable(context: Context, protectionLevel: String,aesKey: String,importedVersion: String): Long {
        return try {

            // Lấy thông tin pagination
            val paginationInfo = getPaginationInfo(context, aesKey,protectionLevel,importedVersion)
            if (paginationInfo == null) {
                return 0L
            }

            val (totalCount, pageSize, totalPages) = paginationInfo
            
            // Lấy page bắt đầu từ tiến trình đã lưu
            val startPageFromProgress = getStartPageForProtectionLevel(protectionLevel)
            Log.d(TAG, "Starting import for $protectionLevel from page $startPageFromProgress (total pages: $totalPages)")

            var totalImportedRecords = 0L
            var hasFailedPages = false

            // Import từng batch, bắt đầu từ page đã lưu
            val totalBatches = (totalPages + BATCH_SIZE - 1) / BATCH_SIZE
            for (batchIndex in 0 until totalBatches) {
                val batchStartPage = batchIndex * BATCH_SIZE
                val batchEndPage = minOf(batchStartPage + BATCH_SIZE, totalPages)
                
                // Chỉ import batch này nếu nó chứa page cần import
                if (batchEndPage < startPageFromProgress) {
                    continue
                }
                
                val startPage = maxOf(batchStartPage, startPageFromProgress)
                val endPage = batchEndPage

//                val result = getSpamListUseCase.execute(
//                    version = importedVersion,
//                    appVersion = context.getAppVersion(),
//                    protectionLevel = protectionLevel,
//                    page = 1,
//                    size = PAGE_SIZE
//                )
//
//                result.onSuccess { response ->
//                    if (response.data.isNotEmpty()) {
//                        try {
//                            val decryptedJson = DHKeyExchangeUtils.decryptWithUserKey(
//                                response.data[0].encryptedData, aesKey
//                            )
//                            val importedCount = parseAndSaveSpamList(context, decryptedJson,protectionLevel)
//                            totalImportedRecords += importedCount
//
//                        } catch (decryptException: Exception) {
//
//                            // Thử tạo lại key và retry
//                            if (decryptException is BadPaddingException) {
//                                try {
//                                    val newAesKey = generateNewAESKey(context)
//                                    val retryDecryptedJson = DHKeyExchangeUtils.decryptWithUserKey(
//                                        response.data[0].encryptedData, newAesKey
//                                    )
//                                    val importedCount = parseAndSaveSpamList(context, retryDecryptedJson,protectionLevel)
//                                    totalImportedRecords += importedCount
//
//                                } catch (retryException: Exception) {
//                                }
//                            }
//                        }
//                    } else {
//                    }
//                    delay(50) // Rate limiting
//                }.onError { exception ->
//                }



                //source chính
                for (page in startPage until endPage) {
                    try {
                        val result = getSpamListUseCase.execute(
                            version = importedVersion,
                            appVersion = context.getAppVersion(),
                            protectionLevel = protectionLevel,
                            page = page,
                            size = PAGE_SIZE
                        )

                        result.onSuccess { response ->
                            if (response.data.isNotEmpty()) {
                                try {
                                    val decryptedJson = DHKeyExchangeUtils.decryptWithUserKey(
                                        response.data[0].encryptedData, aesKey
                                    )
                                    val importedCount = parseAndSaveSpamList(context, decryptedJson,protectionLevel)
                                    totalImportedRecords += importedCount

                                    // Lưu tiến trình sau khi import page thành công
                                    saveImportProgress(protectionLevel, page)
                                    Log.d(TAG, "Successfully imported page $page for $protectionLevel, saved progress")

                                } catch (decryptException: Exception) {

                                    try {
                                        val newAesKey = generateNewAESKey(context)
                                        val retryDecryptedJson = DHKeyExchangeUtils.decryptWithUserKey(
                                            response.data[0].encryptedData, newAesKey
                                        )
                                        val importedCount = parseAndSaveSpamList(context, retryDecryptedJson,protectionLevel)
                                        totalImportedRecords += importedCount

                                        // Lưu tiến trình sau khi retry thành công
                                        saveImportProgress(protectionLevel, page)
                                        Log.d(TAG, "Successfully imported page $page for $protectionLevel after retry, saved progress")

                                    } catch (retryException: Exception) {
                                        Log.e(TAG, "Failed to import page $page for $protectionLevel after retry", retryException)
                                        hasFailedPages = true
                                        // Không lưu tiến trình nếu fail, để lần sau retry lại từ page này
                                    }
                                }
                            } else {
                                // Page rỗng, vẫn lưu tiến trình để không import lại
                                saveImportProgress(protectionLevel, page)
                                Log.d(TAG, "Empty page $page for $protectionLevel, saved progress")
                            }
                            delay(50) // Rate limiting
                        }.onError { exception ->
                            Log.e(TAG, "Failed to import page $page for $protectionLevel", exception)
                            hasFailedPages = true
                            // Không lưu tiến trình nếu fail, để lần sau retry lại từ page này
                        }

                    } catch (e: Exception) {
                        Log.e(TAG, "Exception importing page $page for $protectionLevel", e)
                        hasFailedPages = true
                        // Không lưu tiến trình nếu fail, để lần sau retry lại từ page này
                    }
                }

                delay(1000) // Delay between batches
            }
            
            // Nếu có fail pages, return 0L để báo hiệu không thành công
            if (hasFailedPages) {
                Log.w(TAG, "Import failed for $protectionLevel due to failed pages, returning 0L")
                return 0L
            }
            
            // Nếu đã import hết tất cả pages, clear tiến trình
            val currentProgress = getStartPageForProtectionLevel(protectionLevel)
            if (currentProgress > totalPages) {
                clearImportProgress(protectionLevel)
                Log.d(TAG, "Completed all pages for $protectionLevel, cleared progress")
            }
            
            totalImportedRecords

        } catch (e: Exception) {
            Log.e(TAG, "Exception in updateDatabaseTable for $protectionLevel", e)
            0L
        }
    }

    private suspend fun generateNewAESKey(context: Context): String {
        try {
            Log.d(TAG, "Generating new AES key from server...")

            // Clear old keys if they exist
            try {
                prefs.edit()
                    .remove("session_encrypted_dh_aes_key")
                    .remove("session_encrypted_hash_key")
                    .apply()
                Log.d(TAG, "Cleared old keys from SharedPreferences")
            } catch (e: Exception) {
                Log.d(TAG, "No old keys to clear or error clearing: ${e.message}")
            }

            val keyLocalGen = DHKeyExchangeUtils.generateKeyPair()

            val request = GetServerPublicKeyRequest(
                appVersion = context.getAppVersion(),
                platform = "ANDROID",
                clientPublicKey = keyLocalGen.publicKeyBase64.toString()
            )

            val result = getServerPublicKeyUseCase(request)

            return if (result is Resource.Success) {
                try {
                    val serverPublicKey = DHKeyExchangeUtils.base64ToBigInteger(result.data.serverPublicKey)
                    val sharedSecretBytes = DHKeyExchangeUtils.computeSharedSecret(
                        keyLocalGen.privateKey, serverPublicKey
                    )

                    val aesKey = DHKeyExchangeUtils.generateAESKeyFromSharedSecret(sharedSecretBytes)
                    val aesKeyBytes = Base64.decode(aesKey, Base64.DEFAULT)

                    KeyStoreCrypto.wrapAndStoreDH_AESKey(context, aesKeyBytes)

                    Log.d(TAG, "Successfully generated and stored new AES key")

                    Base64.encodeToString(aesKeyBytes, Base64.NO_WRAP)
                } catch (e: Exception) {
                    Log.e(TAG, "Error processing server response", e)
                    throw Exception("Failed to process server response: ${e.message}")
                }
            } else {
                val error = if (result is Resource.Error) result.error.message else "Unknown error"
                throw Exception("Failed to get server public key: $error")
            }

        } catch (e: Exception) {
            Log.e(TAG, "Error generating new AES key", e)
            throw Exception("Failed to generate new AES key: ${e.message}")
        }
    }

    private suspend fun getPaginationInfo(context: Context, aesKey: String, protectionLevel: String,importedVersion: String): Triple<Long, Int, Int>? {

        return try {
            val result = getSpamListUseCase.execute(
                version = importedVersion,
                appVersion = context.getAppVersion(),
                protectionLevel = protectionLevel,
                page = 0,
                size = PAGE_SIZE
            )

            var paginationResult: Triple<Long, Int, Int>? = null

            result.onSuccess { response ->
                try {
                    val totalCount = response.totalCount
                    val pageSize = response.size.toInt()
                    val totalPages = response.totalPages.toInt()

                    if (response.data.size > 1) {
                        val decryptedHashKey = DHKeyExchangeUtils.decryptWithUserKey(
                            response.data[1].encryptedData, aesKey
                        )
                        KeyStoreCrypto.wrapAndStoreHashKey(context, decryptedHashKey)
                        Log.d(TAG, "Successfully stored hash key in keystore for $protectionLevel")
                    }
                    paginationResult = Triple(totalCount, pageSize, totalPages)
                } catch (e: Exception) {
                    Log.e(TAG, "Error processing pagination response for $protectionLevel", e)
                    paginationResult = null
                }
            }.onError { exception ->
                Log.e(TAG, "Failed to get pagination info for $protectionLevel", exception)
                paginationResult = null
            }

            paginationResult
        } catch (e: Exception) {
            Log.e(TAG, "Exception getting pagination info for $protectionLevel", e)
            null
        }
    }

    private suspend fun updateVersionImport(context: Context, aesKey: String, protectionLevel: String,importedVersion: String) {

        try {
            val result = getSpamListUseCase.execute(
                version = importedVersion,
                appVersion = context.getAppVersion(),
                protectionLevel = protectionLevel,
                page = 0,
                size = PAGE_SIZE
            )

            var paginationResult: Triple<Long, Int, Int>? = null

            result.onSuccess { response ->

                if (response.data.size > 1) {
                    val decryptedHashKey = DHKeyExchangeUtils.decryptWithUserKey(
                        response.data[1].encryptedData, aesKey
                    )
                    KeyStoreCrypto.wrapAndStoreHashKey(context, decryptedHashKey)
                    Log.d(TAG, "Successfully stored hash key in keystore for $protectionLevel")
                }
                prefs.edit()
                    .putString(KEY_IMPORTED_VERSION, response.version?:"1.0")
                    .apply()
            }.onError {
                Log.e(TAG, "Failed to get pagination info for $protectionLevel", it)
            }

            paginationResult
        } catch (e: Exception) {
            Log.e(TAG, "Exception getting pagination info for $protectionLevel", e)
            null
        }
    }

    private suspend fun parseAndSaveSpamList(context: Context, decrypted: String,protectionLevel: String,): Int {
        return try {
            withContext(Dispatchers.IO) {

                // Validate spam string first
                if (!validateSpamString(decrypted)) {
                    throw IllegalArgumentException("Invalid spam string format")
                }

                // Parse string format: phone|name|spamType|countryCode|score;phone|name|spamType|countryCode|score;...
                val blockContactList = parseSpamStringToList(decrypted)

                if (blockContactList.isEmpty()) {
                    return@withContext 0
                }

                val blockContactEntities = blockContactList.map {
                    BlockContactEntity(
                        phone = it.phone,
                        name = it.name,
                        spamType = it.spamType,
                        countryCode = it.countryCode,
                        type = it.type,
                        score = it.score
                    )
                }

                // Lưu vào database tương ứng với table
                saveToDatabase(context, blockContactEntities,protectionLevel)
                blockContactEntities.size
            }
        } catch (e: Exception) {
            throw e
        }
    }

    private fun validateSpamString(spamString: String): Boolean {
        return try {
            if (spamString.isBlank()) {
                Log.w(TAG, "Spam string is blank")
                return false
            }

            if (!spamString.contains("|") || !spamString.contains(";")) {
                Log.w(TAG, "Spam string missing required delimiters (| or ;)")
                return false
            }

            if (spamString.length < 10) {
                Log.w(TAG, "Spam string too short: ${spamString.length}")
                return false
            }

            val firstRecord = spamString.split(";").firstOrNull()
            if (firstRecord != null) {
                val fields = firstRecord.split("|")
                if (fields.size < 5) {
                    Log.w(TAG, "First record has insufficient fields: ${fields.size}")
                    return false
                }

                if (fields[0].trim().isEmpty()) {
                    Log.w(TAG, "First record has empty phone field")
                    return false
                }
            }

            Log.d(TAG, "Spam string validation passed")
            true

        } catch (e: Exception) {
            Log.e(TAG, "Error validating spam string", e)
            false
        }
    }

    private fun parseSpamStringToList(spamString: String): List<BlockContact> {
        val blockContacts = mutableListOf<BlockContact>()

        try {
            Log.d(TAG, "Starting to parse spam string with length: ${spamString.length}")

            val records = spamString.split(";")
            Log.d(TAG, "Found ${records.size} records to parse")

            var validRecords = 0
            var invalidRecords = 0

            for ((index, record) in records.withIndex()) {
                if (record.isBlank()) {
                    invalidRecords++
                    continue
                }

                val fields = record.split("|")

                if (fields.size >= 5) {
                    val phone = fields[0].trim()
                    val name = fields[1].trim()
                    val spamType = fields[2].trim().toIntOrNull() ?: 0
                    val countryCode = fields[3].trim()
                    val score = fields[4].trim().toDoubleOrNull() ?: 0.0

                    val finalName = if (name == "null") null else name

                    blockContacts.add(
                        BlockContact(
                            phone = phone,
                            name = finalName,
                            spamType = spamType.toString(),
                            countryCode = countryCode,
                            score = score,
                            type = "",
                            userId = null,
                            avatar = ""
                        )
                    )
                    validRecords++

                    if (validRecords <= 3) {
                        Log.d(
                            TAG,
                            "Parsed record $validRecords: phone=$phone, name=$finalName, type=$spamType, country=$countryCode, score=$score"
                        )
                    }
                } else {
                    invalidRecords++
                    if (invalidRecords <= 3) {
                        Log.w(TAG, "Invalid record format (${fields.size} fields): $record")
                    }
                }

                if ((index + 1) % 1000 == 0) {
                    Log.d(TAG, "Processed ${index + 1}/${records.size} records...")
                }
            }

            Log.d(TAG, "Parsing completed: $validRecords valid records, $invalidRecords invalid records")

        } catch (e: Exception) {
            Log.e(TAG, "Error parsing spam string", e)
        }

        return blockContacts
    }

    private suspend fun saveToDatabase(context: Context, entities: List<BlockContactEntity>, protectionLevel: String) {
        val importedVersion = prefs.getString(KEY_IMPORTED_VERSION, "1.0")
        val needToDelete=importedVersion!="1.0"
        val phoneNumbers: List<String> = entities.map { it.phone }

        when(protectionLevel){
            "OFF"->{
                if(needToDelete){
                    context.blockContactBasicDB.deleteByPhones(phoneNumbers)
                    context.blockContactMaxDB.deleteByPhones(phoneNumbers)
                }
                context.blockContactOffDB.insertAll(entities)
            }
            "BASIC"->{
                if(needToDelete){
                    context.blockContactOffDB.deleteByPhones(phoneNumbers)
                    context.blockContactMaxDB.deleteByPhones(phoneNumbers)
                }
                context.blockContactBasicDB.insertAll(entities)
            }
            "MAXIMUM"->{
                if(needToDelete){
                    context.blockContactBasicDB.deleteByPhones(phoneNumbers)
                    context.blockContactOffDB.deleteByPhones(phoneNumbers)
                }
                context.blockContactMaxDB.insertAll(entities)
            }
        }
    }

//    enum class DatabaseTable(val name: String, val protectionLevel: String) {
//        SPAM_BASIC("spam_basic", ProtectionLevel.BASIC.toString()),
//        SPAM_MAXIMUM("spam_maximum", ProtectionLevel.MAXIMUM.toString()),
//        SPAM_OFF("spam_off", ProtectionLevel.OFF.toString())
//    }
}