package com.f19.call.handler

import android.annotation.SuppressLint
import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Base64
import android.util.Log
import androidx.core.app.NotificationCompat
import com.f19.call.extensions.baseConfig
import com.f19.resource.R
import com.f19.call.extensions.blockContactDB
import com.f19.call.model.ProtectionLevel
import com.f19.domain.usecase.call.GetServerPublicKeyUseCase
import com.f19.domain.usecase.call.GetSpamListUseCase
import com.f19.local.model.BlockContactEntity
import com.f19.local.security.DHKeyExchangeUtils
import com.f19.local.security.KeyStoreCrypto
import com.f19.model.BlockContact
import com.f19.model.request.GetServerPublicKeyRequest
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ImportSpamForegroundService : Service() {

    companion object {
        const val CHANNEL_ID = "import_spam_channel"
        const val NOTIF_ID = 1
        const val PREFS_NAME = "import_spam_prefs"
        const val KEY_LAST_PAGE = "last_imported_page"
        const val KEY_TOTAL_PAGES = "total_pages"
        const val KEY_TOTAL_RECORDS = "total_records"
        const val KEY_IMPORTED_RECORDS = "imported_records"
        const val KEY_CURRENT_PROTECTION_LEVEL = "current_protection_level"
        const val KEY_IMPORTED_PROTECTION_LEVELS = "imported_protection_levels"
//        const val KEY_IMPORT_DONE = "import_done"
        const val PAGE_SIZE = 10000
        const val BATCH_SIZE = 100 // Số page mỗi batch
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var isImporting = false
    private val importMutex = Mutex()
    
    @Inject
    lateinit var getSpamListUseCase: GetSpamListUseCase

    @Inject
    lateinit var getServerPublicKeyUseCase: GetServerPublicKeyUseCase

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
//        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
//        val isImportDone = prefs.getBoolean(KEY_IMPORT_DONE, false)
//
//        if (isImportDone) {
//            Log.i("ImportSpamForegroundService", "Import has already completed previously. Skipping...")
//            stopSelf()
//            return START_NOT_STICKY
//        }
        
        // Kiểm tra xem đã có import đang chạy chưa
        if (isImporting) {
            Log.d("ImportSpamForegroundService", "Import already in progress, skipping...")
            return START_STICKY
        }
        
        startForeground(NOTIF_ID, buildNotification(0, 0, 0, "OFF"))
        serviceScope.launch { doImportSpamData() }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        Log.d("ImportSpamForegroundService", "Service destroyed, cleanup completed")
    }

    private suspend fun doImportSpamData() {
        importMutex.withLock {
            if (isImporting) {
                Log.d("ImportSpamForegroundService", "Import already in progress, skipping...")
                return
            }
            
            isImporting = true
        }
        
        try {
            Log.d("ImportSpamForegroundService", "Starting spam data import for all protection levels...")
            
            val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            val importedProtectionLevels = prefs.getStringSet(KEY_IMPORTED_PROTECTION_LEVELS, setOf())?.toMutableSet() ?: mutableSetOf()
            
            // Lấy thông tin resume từ checkpoint
            val currentProtectionLevel = prefs.getString(KEY_CURRENT_PROTECTION_LEVEL, "OFF")
            val lastPage = prefs.getInt(KEY_LAST_PAGE, 0)
            val totalPages = prefs.getInt(KEY_TOTAL_PAGES, 0)
            val totalRecords = prefs.getLong(KEY_TOTAL_RECORDS, 0)
            val importedRecords = prefs.getLong(KEY_IMPORTED_RECORDS, 0)
            
            // Danh sách các protection level cần import
            val protectionLevels = listOf(ProtectionLevel.OFF, ProtectionLevel.BASIC, ProtectionLevel.MAXIMUM)
            
            var totalImportedRecords = importedRecords
            
            // Tìm vị trí bắt đầu từ protection level hiện tại
            val startIndex = protectionLevels.indexOfFirst { it.toString() == currentProtectionLevel }
            val protectionLevelsToProcess = if (startIndex >= 0) {
                protectionLevels.subList(startIndex, protectionLevels.size)
            } else {
                protectionLevels
            }
            
            for (protectionLevel in protectionLevelsToProcess) {
                val protectionLevelStr = protectionLevel.toString()
                
                // Kiểm tra xem protection level này đã được import chưa
                if (importedProtectionLevels.contains(protectionLevelStr)) {
                    Log.d("ImportSpamForegroundService", "Protection level $protectionLevelStr already imported, skipping...")
                    continue
                }
                
                Log.d("ImportSpamForegroundService", "Starting import for protection level: $protectionLevelStr")
                
                // Lưu protection level hiện tại
                prefs.edit()
                    .putString(KEY_CURRENT_PROTECTION_LEVEL, protectionLevelStr)
                    .apply()
                
                // Cập nhật notification với protection level hiện tại
                val notif = buildNotification(0, 0, totalImportedRecords, protectionLevelStr)
                (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify(NOTIF_ID, notif)
                
                // --- 1. Tạo hoặc lấy AES key ---
                val aesKey = try {
                    // Kiểm tra xem key hiện tại có hợp lệ không
                    if (!isKeyValid()) {
                        Log.w("ImportSpamForegroundService", "Existing keys are invalid, generating new ones for $protectionLevelStr")
                        generateNewAESKey()
                    } else {
                        Log.d("ImportSpamForegroundService", "Using existing valid keys for $protectionLevelStr")
                        val aesKeyBytes = KeyStoreCrypto.unwrapDH_AESKey(this)
                        Base64.encodeToString(aesKeyBytes, Base64.NO_WRAP)
                    }
                } catch (e: Exception) {
                    Log.e("ImportSpamForegroundService", "Failed to get/generate AES key for $protectionLevelStr", e)
                    continue
                }

                // --- 2. Lấy thông tin pagination từ API cho protection level hiện tại ---
                val paginationInfo = getPaginationInfo(aesKey, protectionLevelStr)
                if (paginationInfo == null) {
                    Log.e("ImportSpamForegroundService", "Failed to get pagination info for $protectionLevelStr")
                    continue
                }

                val (totalCount, pageSize, totalPagesFromApi) = paginationInfo
                
                // Lưu thông tin pagination nếu chưa có hoặc đang ở protection level đầu tiên
                if (totalPages == 0 || protectionLevelStr == currentProtectionLevel) {
                    prefs.edit()
                        .putInt(KEY_TOTAL_PAGES, totalPagesFromApi)
                        .putLong(KEY_TOTAL_RECORDS, totalCount)
                        .apply()
                }
                
                val finalTotalPages = if (totalPages > 0 && protectionLevelStr == currentProtectionLevel) totalPages else totalPagesFromApi
                
                Log.d("ImportSpamForegroundService", "Protection level $protectionLevelStr: Total pages: $finalTotalPages, Total records: $totalCount")
                Log.d("ImportSpamForegroundService", "Resuming from page: $lastPage for $protectionLevelStr")

                // --- 2. Import từng batch cho protection level hiện tại ---
                val totalBatches = (finalTotalPages + BATCH_SIZE - 1) / BATCH_SIZE
                var currentImportedRecords = 0L
                
                for (batchIndex in 0 until totalBatches) {
                    val startPage = if (protectionLevelStr == currentProtectionLevel) lastPage + batchIndex * BATCH_SIZE else batchIndex * BATCH_SIZE
                    val endPage = minOf(startPage + BATCH_SIZE, finalTotalPages)
                    
                    Log.d("ImportSpamForegroundService", "Processing batch ${batchIndex + 1}/$totalBatches for $protectionLevelStr (pages $startPage-$endPage)")
                    
                    for (page in startPage until endPage) {
                        // Đảm bảo chỉ có 1 thread xử lý tại một thời điểm
                        importMutex.withLock {
                            try {
                                val result = getSpamListUseCase.execute(
                                    version = "1.0",
                                    appVersion = "1.0.0",
                                    protectionLevel = protectionLevelStr,
                                    page = page,
                                    size = PAGE_SIZE
                                )

                                result.fold(
                                    onSuccess = { response ->
                                        if (response.data.data.isNotEmpty()) {
                                            try {
                                                val decryptedJson = DHKeyExchangeUtils.decryptWithUserKey(
                                                    response.data.data[0].encryptedData, aesKey
                                                )
                                                val importedCount = parseAndSaveSpamList(decryptedJson, protectionLevelStr)
                                                currentImportedRecords += importedCount
                                                totalImportedRecords += importedCount
                                                
                                                // Update progress checkpoint
                                                prefs.edit()
                                                    .putInt(KEY_LAST_PAGE, page + 1)
                                                    .putLong(KEY_IMPORTED_RECORDS, totalImportedRecords)
                                                    .apply()
                                                
                                                // Update notification
                                                val notif = buildNotification(page + 1, finalTotalPages, totalImportedRecords, protectionLevelStr)
                                                (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify(NOTIF_ID, notif)
                                                
                                                Log.d("ImportSpamForegroundService", "$protectionLevelStr - Page $page: imported $importedCount records (total for this level: $currentImportedRecords)")
                                            } catch (decryptException: Exception) {
                                                Log.e("ImportSpamForegroundService", "Decrypt failed for page $page in $protectionLevelStr", decryptException)
                                                
                                                // Nếu lỗi decrypt, thử tạo lại key và retry
                                                if (decryptException is javax.crypto.BadPaddingException) {
                                                    Log.w("ImportSpamForegroundService", "BadPaddingException detected, attempting to regenerate keys and retry...")
                                                    try {
                                                        // Tạo lại AES key
                                                        val newAesKey = generateNewAESKey()
                                                        
                                                        // Thử decrypt lại với key mới
                                                        val retryDecryptedJson = DHKeyExchangeUtils.decryptWithUserKey(
                                                            response.data.data[0].encryptedData, newAesKey
                                                        )
                                                        val importedCount = parseAndSaveSpamList(retryDecryptedJson, protectionLevelStr)
                                                        currentImportedRecords += importedCount
                                                        totalImportedRecords += importedCount
                                                        
                                                        // Update progress checkpoint
                                                        prefs.edit()
                                                            .putInt(KEY_LAST_PAGE, page + 1)
                                                            .putLong(KEY_IMPORTED_RECORDS, totalImportedRecords)
                                                            .apply()
                                                        
                                                        // Update notification
                                                        val notif = buildNotification(page + 1, finalTotalPages, totalImportedRecords, protectionLevelStr)
                                                        (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify(NOTIF_ID, notif)
                                                        
                                                        Log.d("ImportSpamForegroundService", "$protectionLevelStr - Page $page: retry successful, imported $importedCount records")
                                                    } catch (retryException: Exception) {
                                                        Log.e("ImportSpamForegroundService", "Retry failed for page $page in $protectionLevelStr", retryException)
                                                        // Bỏ qua page này và tiếp tục với page tiếp theo
                                                        Log.w("ImportSpamForegroundService", "Skipping page $page in $protectionLevelStr due to decrypt failure")
                                                    }
                                                } else {
                                                    // Bỏ qua page này và tiếp tục với page tiếp theo
                                                    Log.w("ImportSpamForegroundService", "Skipping page $page in $protectionLevelStr due to decrypt failure")
                                                }
                                            }
                                        } else {
                                            Log.d("ImportSpamForegroundService", "$protectionLevelStr - Page $page: no data")
                                        }
                                        delay(50) // Rate limiting
                                    },
                                    onFailure = { exception ->
                                        Log.e("ImportSpamForegroundService", "Failed to fetch page $page for $protectionLevelStr", exception)
                                        // Không throw exception nữa, chỉ log và tiếp tục
                                        Log.w("ImportSpamForegroundService", "Continuing with next page after fetch failure")
                                    }
                                )
                            } catch (e: Exception) {
                                Log.e("ImportSpamForegroundService", "Exception on page $page for $protectionLevelStr", e)
                                throw e
                            }
                        }
                    }
                    
                    delay(1000) // Delay between batches
                    Log.d("ImportSpamForegroundService", "Completed batch ${batchIndex + 1}/$totalBatches for $protectionLevelStr")
                }
                
                // Đánh dấu protection level này đã được import xong
                importedProtectionLevels.add(protectionLevelStr)
                prefs.edit()
                    .putStringSet(KEY_IMPORTED_PROTECTION_LEVELS, importedProtectionLevels)
                    .putInt(KEY_LAST_PAGE, 0) // Reset lastPage cho protection level tiếp theo
                    .apply()
                
                Log.d("ImportSpamForegroundService", "Completed import for protection level $protectionLevelStr. Total imported: $currentImportedRecords")
                
                // Delay giữa các protection level
                delay(2000)
            }

            // --- 3. Hoàn thành import tất cả protection levels ---
            Log.d("ImportSpamForegroundService", "All protection levels import completed! Total imported: $totalImportedRecords")
            
            // Clear checkpoint
            prefs.edit()
                .remove(KEY_LAST_PAGE)
                .remove(KEY_TOTAL_PAGES)
                .remove(KEY_TOTAL_RECORDS)
                .remove(KEY_IMPORTED_RECORDS)
                .remove(KEY_CURRENT_PROTECTION_LEVEL)
                .remove(KEY_IMPORTED_PROTECTION_LEVELS)
                .apply()
            
            // Update final notification
            val finalNotif = buildNotification(1, 1, totalImportedRecords, "COMPLETED")
            (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify(NOTIF_ID, finalNotif)
            
            // Stop service after completion
            delay(3000) // Show completion notification for 3 seconds
            stopForeground(true)
            stopSelf()
            baseConfig.isImportDone = true
            
        } catch (e: Exception) {
            Log.e("ImportSpamForegroundService", "Error during spam import", e)
            // Keep checkpoint for resume later, but don't stop service immediately
            // Only stop if it's a critical error that prevents continuation
            if (e.message?.contains("Job was cancelled") == true || e.cause?.message?.contains("Job was cancelled") == true) {
                Log.d("ImportSpamForegroundService", "Service was cancelled, stopping gracefully")
                stopForeground(true)
                stopSelf()
            } else {
                Log.w("ImportSpamForegroundService", "Non-critical error, continuing with next protection level")
                // Continue with next protection level instead of stopping
            }
        } finally {
            importMutex.withLock {
                isImporting = false
            }
        }
    }

//    private suspend fun getOrCreateAESKey(): String {
//        return try {
//            val aesKeyByte = KeyStoreCrypto.unwrapDH_AESKey(this)
//            val aesKeyBase64 = Base64.encodeToString(aesKeyByte, Base64.NO_WRAP)
//            Log.d("SpamListImporter", "AES key retrieved from KeyStore successfully")
//            aesKeyBase64
//        } catch (e: Exception) {
//            Log.w("SpamListImporter", "No AES key found in KeyStore, generating new key...", e)
//            generateNewAESKey()
//        }
//    }

    private suspend fun generateNewAESKey(): String {
        try {
            Log.d("SpamListImporter", "Generating new AES key from server...")

            // Clear old keys if they exist to avoid conflicts
            try {
                val prefs = getSharedPreferences("secure_prefs", MODE_PRIVATE)
                prefs.edit()
                    .remove("session_encrypted_dh_aes_key")
                    .remove("session_encrypted_hash_key")
                    .apply()
                Log.d("SpamListImporter", "Cleared old keys from SharedPreferences")
            } catch (e: Exception) {
                Log.d("SpamListImporter", "No old keys to clear or error clearing: ${e.message}")
            }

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

                        KeyStoreCrypto.wrapAndStoreDH_AESKey(this, aesKeyBytes)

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

    private fun isKeyValid(): Boolean {
        return try {
            KeyStoreCrypto.unwrapDH_AESKey(this)
            KeyStoreCrypto.unwrapHashKey(this)
            true
        } catch (e: Exception) {
            Log.d("SpamListImporter", "Key validation failed: ${e.message}")
            false
        }
    }

    private suspend fun getPaginationInfo(aesKey: String, protectionLevel: String): Triple<Long, Int, Int>? {
        return try {
            val result = getSpamListUseCase.execute(
                version = "1.0",
                appVersion = "1.0.0",
                protectionLevel = protectionLevel,
                page = 0,
                size = PAGE_SIZE
            )

            result.fold(
                onSuccess = { response ->
                    val totalCount = response.data.totalCount
                    val pageSize = response.data.size.toInt()
                    val totalPages = response.data.totalPages.toInt()
                    if (response.data.data.size > 1) {
                        val decryptedHashKey = DHKeyExchangeUtils.decryptWithUserKey(
                            response.data.data[1].encryptedData, aesKey
                        )
                        KeyStoreCrypto.wrapAndStoreHashKey(this, decryptedHashKey)
                        Log.d("HashKey", "Successfully stored hash key in keystore for $protectionLevel")
                    }
                    Triple(totalCount, pageSize, totalPages)
                },
                onFailure = {
                    Log.e("ImportSpamForegroundService", "Failed to get pagination info for $protectionLevel", it)
                    null
                }
            )
        } catch (e: Exception) {
            Log.e("ImportSpamForegroundService", "Exception getting pagination info for $protectionLevel", e)
            null
        }
    }

    private suspend fun parseAndSaveSpamList(decrypted: String, protectionLevel: String): Int {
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
                        countryCode = it.countryCode,
                        score = it.score
                    )
                }
                
                // Sử dụng database tương ứng với protection level
                val database = com.f19.local.dao.BlockContactDatabase.getInstance(this@ImportSpamForegroundService, protectionLevel)
                val dao = database.BlockContactDAO()
                dao.insertAll(blockContactEntities)
                
                Log.d("SpamListImporter", "Saved ${blockContactEntities.size} spam records to database for $protectionLevel")
                blockContactEntities.size
            }
        } catch (e: Exception) {
            Log.e("SpamListImporter", "Error parsing spam list for $protectionLevel", e)
            throw e
        }
    }

//    private suspend fun saveSpamListToDatabase(spamList: List<BlockContact>): Int {
//        return try {
//            withContext(Dispatchers.IO) {
//                val blockContactEntities = spamList.map {
//                    BlockContactEntity(
//                        phone = it.phone,
//                        name = it.name,
//                        spamType = it.spamType,
//                        countryCode = it.countryCode
//                    )
//                }
//                blockContactDB.insertAll(blockContactEntities)
//                Log.d("ImportSpamForegroundService", "Saved ${blockContactEntities.size} spam records to database")
//                blockContactEntities.size
//            }
//        } catch (e: Exception) {
//            Log.e("ImportSpamForegroundService", "Error saving spam list to database", e)
//            0
//        }
//    }

    private fun buildNotification(currentPage: Int, totalPages: Int, importedRecords: Long, protectionLevel: String): Notification {
        val percent = if (totalPages > 0) (currentPage * 100 / totalPages) else 0
        val progressText = when (protectionLevel) {
            "COMPLETED" -> "Hoàn thành import tất cả protection levels - $importedRecords records"
            else -> {
                if (totalPages > 0) {
                    "Đang import $protectionLevel: $currentPage/$totalPages trang ($percent%) - $importedRecords records"
                } else {
                    "Đang khởi tạo import cho $protectionLevel..."
                }
            }
        }
        
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_app_logo)
            .setContentTitle("Đang import spam data...")
            .setContentText(progressText)
            .setProgress(totalPages, currentPage, totalPages == 0)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
        
        // Thêm PendingIntent với FLAG_IMMUTABLE cho Android 12+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(this, ImportSpamForegroundService::class.java)
            val pendingIntent = PendingIntent.getService(
                this, 
                0, 
                intent, 
                PendingIntent.FLAG_IMMUTABLE
            )
            builder.setContentIntent(pendingIntent)
        }
        
        return builder.build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, 
                "Import Spam Data", 
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                enableLights(false)
                setShowBadge(false)
                enableVibration(false)
                setSound(null, null)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}