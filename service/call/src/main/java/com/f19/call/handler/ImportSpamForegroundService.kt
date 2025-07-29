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
//        const val KEY_IMPORT_DONE = "import_done"
        const val PAGE_SIZE = 10000
        const val BATCH_SIZE = 100 // Số page mỗi batch
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    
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
        startForeground(NOTIF_ID, buildNotification(0, 0, 0))
        serviceScope.launch { doImportSpamData() }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        Log.d("ImportSpamForegroundService", "Service destroyed, cleanup completed")
    }

    private suspend fun doImportSpamData() {
        try {
            Log.d("ImportSpamForegroundService", "Starting spam data import...")
            
            val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            val lastPage = prefs.getInt(KEY_LAST_PAGE, 0)
            val totalPages = prefs.getInt(KEY_TOTAL_PAGES, 0)
            val totalRecords = prefs.getLong(KEY_TOTAL_RECORDS, 0)
            val importedRecords = prefs.getLong(KEY_IMPORTED_RECORDS, 0)

            val aesKey=generateNewAESKey()

            // --- 1. Lấy thông tin pagination từ API ---
            val paginationInfo = getPaginationInfo(aesKey)
            if (paginationInfo == null) {
                Log.e("ImportSpamForegroundService", "Failed to get pagination info")
                return
            }

            val (totalCount, pageSize, totalPagesFromApi) = paginationInfo
            
            // Lưu thông tin pagination nếu chưa có
            if (totalPages == 0) {
                prefs.edit()
                    .putInt(KEY_TOTAL_PAGES, totalPagesFromApi)
                    .putLong(KEY_TOTAL_RECORDS, totalCount)
                    .apply()
            }

            val finalTotalPages = if (totalPages > 0) totalPages else totalPagesFromApi
            val finalTotalRecords = if (totalRecords > 0) totalRecords else totalCount
            var currentImportedRecords = importedRecords

            Log.d("ImportSpamForegroundService", "Total pages: $finalTotalPages, Total records: $finalTotalRecords")
            Log.d("ImportSpamForegroundService", "Resuming from page: $lastPage, Imported records: $currentImportedRecords")

            // --- 2. Import từng batch ---
            val totalBatches = (finalTotalPages + BATCH_SIZE - 1) / BATCH_SIZE
            
            for (batchIndex in 0 until totalBatches) {
                val startPage = lastPage + batchIndex * BATCH_SIZE
                val endPage = minOf(startPage + BATCH_SIZE, finalTotalPages)
                
                Log.d("ImportSpamForegroundService", "Processing batch ${batchIndex + 1}/$totalBatches (pages $startPage-$endPage)")
                
                for (page in startPage until endPage) {
                    try {
                        val result = getSpamListUseCase.execute(
                            version = "1.0",
                            appVersion = "1.0.0",
                            page = page,
                            size = PAGE_SIZE
                        )

                        result.fold(
                            onSuccess = { response ->
                                if (response.data.data.isNotEmpty()) {
                                    val decryptedJson = DHKeyExchangeUtils.decryptWithUserKey(
                                        response.data.data[0].encryptedData, aesKey
                                    )
                                    val importedCount = parseAndSaveSpamList(decryptedJson)
                                    currentImportedRecords += importedCount
                                    
                                    // Update progress
                                    prefs.edit()
                                        .putInt(KEY_LAST_PAGE, page + 1)
                                        .putLong(KEY_IMPORTED_RECORDS, currentImportedRecords)
                                        .apply()
                                    
                                    // Update notification
                                    val notif = buildNotification(page + 1, finalTotalPages, currentImportedRecords)
                                    (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify(NOTIF_ID, notif)
                                    
                                    Log.d("ImportSpamForegroundService", "Page $page: imported $importedCount records (total: $currentImportedRecords)")
                                } else {
                                    Log.d("ImportSpamForegroundService", "Page $page: no data")
                                }
                                delay(50) // Rate limiting
                            },
                            onFailure = { exception ->
                                Log.e("ImportSpamForegroundService", "Failed to fetch page $page", exception)
                                throw exception
                            }
                        )
                    } catch (e: Exception) {
                        Log.e("ImportSpamForegroundService", "Exception on page $page", e)
                        throw e
                    }
                }
                
                delay(1000) // Delay between batches
                Log.d("ImportSpamForegroundService", "Completed batch ${batchIndex + 1}/$totalBatches")
            }

            // --- 3. Hoàn thành import ---
            Log.d("ImportSpamForegroundService", "Import completed! Total imported: $currentImportedRecords")
            
            // Clear checkpoint
            prefs.edit()
                .remove(KEY_LAST_PAGE)
                .remove(KEY_TOTAL_PAGES)
                .remove(KEY_TOTAL_RECORDS)
                .remove(KEY_IMPORTED_RECORDS)
                .apply()
            
            // Update final notification
            val finalNotif = buildNotification(finalTotalPages, finalTotalPages, currentImportedRecords)
            (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify(NOTIF_ID, finalNotif)
            
            // Stop service after completion
            delay(3000) // Show completion notification for 3 seconds
            stopForeground(true)
            stopSelf()
            baseConfig.isImportDone=true
            
        } catch (e: Exception) {
            Log.e("ImportSpamForegroundService", "Error during spam import", e)
            // Keep checkpoint for resume later
            stopForeground(true)
            stopSelf()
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

    private suspend fun getPaginationInfo(aesKey:String): Triple<Long, Int, Int>? {
        return try {
            val result = getSpamListUseCase.execute(
                version = "1.0",
                appVersion = "1.0.0",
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
                        Log.d("HashKey", "Successfully stored hash key in keystore")
                    }
                    Triple(totalCount, pageSize, totalPages)
                },
                onFailure = {
                    Log.e("ImportSpamForegroundService", "Failed to get pagination info", it)
                    null
                }
            )
        } catch (e: Exception) {
            Log.e("ImportSpamForegroundService", "Exception getting pagination info", e)
            null
        }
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
                        countryCode = it.countryCode,
                        score = it.score
                    )
                }
                blockContactDB.insertAll(blockContactEntities)
                Log.d("SpamListImporter", "Saved ${blockContactEntities.size} spam records to database")
                Log.d("SpamListImporter", "Saved ${decrypted} spam records to database")
                blockContactEntities.size
            }
        } catch (e: Exception) {
            Log.e("SpamListImporter", "Error parsing spam list", e)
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

    private fun buildNotification(currentPage: Int, totalPages: Int, importedRecords: Long): Notification {
        val percent = if (totalPages > 0) (currentPage * 100 / totalPages) else 0
        val progressText = if (totalPages > 0) {
            "Đã import $currentPage/$totalPages trang ($percent%) - $importedRecords records"
        } else {
            "Đang khởi tạo import..."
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