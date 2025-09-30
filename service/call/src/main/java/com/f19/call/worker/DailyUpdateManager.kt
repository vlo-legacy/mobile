package com.f19.call.worker

import android.content.Context
import android.util.Base64
import android.util.Log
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
    }

    private val updateMutex = Mutex()

    suspend fun updateAllDatabases(context: Context) {
        updateMutex.withLock {
            try {
                Log.d(TAG, "Starting daily update for all databases...")

                val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val lastUpdateDate = prefs.getString(KEY_LAST_UPDATE_DATE, "")

                // Kiểm tra xem đã cập nhật hôm nay chưa
//                if (lastUpdateDate == today) {
//                    Log.d(TAG, "Already updated today ($today), skipping...")
//                    return
//                }

                // Danh sách các bảng cần cập nhật
//                val databaseTables = listOf(
//                    context.blockContactOffDB,
//                    context.blockContactBasicDB,
//                    context.blockContactMaxDB,
//                )

                var totalUpdatedRecords = 0L
                val protectionLevels = listOf(ProtectionLevel.OFF, ProtectionLevel.BASIC, ProtectionLevel.MAXIMUM)
                val updateResults = mutableMapOf<String, Boolean>()
                val recordCounts = mutableMapOf<String, Long>()
                
                for (protectionLevel in protectionLevels) {
                    try {
                        val updatedCount = updateDatabaseTable(context, protectionLevel.value)
                        totalUpdatedRecords += updatedCount
                        updateResults[protectionLevel.value] = true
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

                // Chỉ lưu ngày cập nhật cuối cùng khi CẢ 3 BẢNG đều được cập nhật thành công
                val allThreeTablesUpdated = updateResults.values.all { it } && updateResults.size == 3
                
                if (allThreeTablesUpdated && totalUpdatedRecords > 0) {
                    prefs.edit()
                        .putString(KEY_LAST_UPDATE_DATE, today)
                        .apply()
                    Log.d(TAG, "Daily update completed successfully. All 3 tables updated. Total records: $totalUpdatedRecords")
                    Log.d(TAG, "Update details: OFF=${recordCounts[ProtectionLevel.OFF.value]}, BASIC=${recordCounts[ProtectionLevel.BASIC.value]}, MAXIMUM=${recordCounts[ProtectionLevel.MAXIMUM.value]}")
                } else {
                    val failedTables = updateResults.filter { !it.value }.keys
                    Log.w(TAG, "Daily update failed for tables: $failedTables. Total records: $totalUpdatedRecords")
                    Log.w(TAG, "Will retry tomorrow. Not updating last update date.")
                }

            } catch (e: Exception) {
                Log.e(TAG, "Error during daily update", e)
                throw e
            }
        }
    }

    private suspend fun updateDatabaseTable(context: Context, protectionLevel: String): Long {
        return try {
            // Tạo AES key mới cho mỗi bảng
            val aesKey = generateNewAESKey(context)

            // Lấy thông tin pagination
            val paginationInfo = getPaginationInfo(context, aesKey,protectionLevel)
            if (paginationInfo == null) {
                return 0L
            }

            val (totalCount, pageSize, totalPages) = paginationInfo

            var totalImportedRecords = 0L

            // Import từng batch
            val totalBatches = (totalPages + BATCH_SIZE - 1) / BATCH_SIZE

            for (batchIndex in 0 until totalBatches) {
                val startPage = batchIndex * BATCH_SIZE
                val endPage = minOf(startPage + BATCH_SIZE, totalPages)


                for (page in startPage until endPage) {
                    try {
                        val result = getSpamListUseCase.execute(
                            version = "1.0", // Luôn lấy version mới nhất
                            appVersion = "1.0.0",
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
                                    val importedCount = parseAndSaveSpamList(context, decryptedJson)
                                    totalImportedRecords += importedCount

                                } catch (decryptException: Exception) {

                                    // Thử tạo lại key và retry
                                    if (decryptException is BadPaddingException) {
                                        try {
                                            val newAesKey = generateNewAESKey(context)
                                            val retryDecryptedJson = DHKeyExchangeUtils.decryptWithUserKey(
                                                response.data[0].encryptedData, newAesKey
                                            )
                                            val importedCount = parseAndSaveSpamList(context, retryDecryptedJson)
                                            totalImportedRecords += importedCount

                                        } catch (retryException: Exception) {
                                        }
                                    }
                                }
                            } else {
                            }
                            delay(50) // Rate limiting
                        }.onError { exception ->
                        }

                    } catch (e: Exception) {
                    }
                }

                delay(1000) // Delay between batches
            }
            totalImportedRecords

        } catch (e: Exception) {
            0L
        }
    }

    private suspend fun generateNewAESKey(context: Context): String {
        try {
            Log.d(TAG, "Generating new AES key from server...")

            // Clear old keys if they exist
            try {
                val prefs = context.getSharedPreferences("secure_prefs", Context.MODE_PRIVATE)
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
                appVersion = "1.0.0",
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

    private suspend fun getPaginationInfo(context: Context, aesKey: String, protectionLevel: String): Triple<Long, Int, Int>? {
        return try {
            val result = getSpamListUseCase.execute(
                version = "1.0",
                appVersion = "1.0.0",
                protectionLevel = protectionLevel,
                page = 0,
                size = PAGE_SIZE
            )

            var paginationResult: Triple<Long, Int, Int>? = null

            result.onSuccess { response ->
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
            }.onError {
                Log.e(TAG, "Failed to get pagination info for $protectionLevel", it)
                paginationResult = null
            }

            paginationResult
        } catch (e: Exception) {
            Log.e(TAG, "Exception getting pagination info for $protectionLevel", e)
            null
        }
    }

    private suspend fun parseAndSaveSpamList(context: Context, decrypted: String,): Int {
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
                saveToDatabase(context, blockContactEntities)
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

    private suspend fun saveToDatabase(context: Context, entities: List<BlockContactEntity>,) {
//        try {
////            Log.d(TAG, "Saving ${entities.size} entities to ${table.name} database")
//
//            // TODO: Implement database saving logic based on table type
//            // Cần inject các DAO tương ứng với từng database
//            // Ví dụ:
//            // when (table) {
//            //     DatabaseTable.SPAM_BASIC -> {
//            //         val basicDB = context.blockContactBasicDB
//            //         basicDB.blockContactDAO().insertAll(entities)
//            //     }
//            //     DatabaseTable.SPAM_MAXIMUM -> {
//            //         val maxDB = context.blockContactMaxDB
//            //         maxDB.blockContactDAO().insertAll(entities)
//            //     }
//            //     DatabaseTable.SPAM_OFF -> {
//            //         val offDB = context.blockContactOffDB
//            //         offDB.blockContactDAO().insertAll(entities)
//            //     }
//            // }
//
//            // Placeholder - cần implement thực tế với database injection
//            Log.d(TAG, "Successfully saved ${entities.size} entities to ${table.name} database")
//        } catch (e: Exception) {
//            Log.e(TAG, "Error saving to ${table.name} database", e)
//            throw e
//        }
    }

//    enum class DatabaseTable(val name: String, val protectionLevel: String) {
//        SPAM_BASIC("spam_basic", ProtectionLevel.BASIC.toString()),
//        SPAM_MAXIMUM("spam_maximum", ProtectionLevel.MAXIMUM.toString()),
//        SPAM_OFF("spam_off", ProtectionLevel.OFF.toString())
//    }
}