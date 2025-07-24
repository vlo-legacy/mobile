package com.f19.call.db_auto.worker

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.util.Base64
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.f19.call.db_auto.importer.SpamListImporter
import com.f19.domain.usecase.call.GetServerPublicKeyUseCase
import com.f19.domain.usecase.call.GetSpamListUseCase
import com.f19.local.security.DHKeyExchangeUtils
import com.f19.local.security.KeyStoreCrypto
import com.f19.model.request.GetServerPublicKeyRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SpamImportWorker(
    context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {

    companion object {
        private const val PREF_SPAM_LIST_LAST_FETCHED = "spam_list_last_fetched"
        private const val PREF_SPAM_LIST_CACHED = "spam_list_cached"
        private const val CACHE_DURATION_MS = 24 * 60 * 60 * 1000L // 24 giờ
    }

    private val spamPrefs: SharedPreferences by lazy {
        applicationContext.getSharedPreferences("spam_list_cache", Context.MODE_PRIVATE)
    }

    // Dependencies sẽ được inject qua SpamImportWorkerFactory
    private var getSpamListUseCase: GetSpamListUseCase? = null
    private var getServerPublicKeyUseCase: GetServerPublicKeyUseCase? = null
    private var spamListImporter: SpamListImporter? = null

    fun setDependencies(
        getSpamListUseCase: GetSpamListUseCase,
        getServerPublicKeyUseCase: GetServerPublicKeyUseCase,
        spamListImporter: SpamListImporter
    ) {
        this.getSpamListUseCase = getSpamListUseCase
        this.getServerPublicKeyUseCase = getServerPublicKeyUseCase
        this.spamListImporter = spamListImporter
    }

    override suspend fun doWork(): Result {
        return try {
            Log.d("SpamImportWorker", "Starting spam list import for 10M records...")

            // Kiểm tra cache trước
            if (!shouldRefreshSpamList()) {
                Log.d("SpamImportWorker", "Spam list already cached. Skipping fetch.")
                return Result.success()
            }

            // Lấy hoặc tạo AES key
            val aesKeyBase64 = getOrCreateAESKey()
            
            Log.d("SpamImportWorker", "AES key ready: ${aesKeyBase64.take(10)}...")

            // Sử dụng SpamListImporter để import 10M records
            val importer = spamListImporter ?: throw Exception("SpamListImporter not initialized")
            importer.execute(aesKeyBase64)

            markSpamListCached()
            Log.d("SpamImportWorker", "10M spam records import finished successfully.")
            Result.success()

        } catch (e: Exception) {
            Log.e("SpamImportWorker", "Error during spam list import", e)
            // Không retry ngay lập tức, để tránh loop vô hạn
            Result.failure()
        }
    }

    /**
     * Lấy AES key từ KeyStore hoặc tạo mới nếu không có
     */
    private suspend fun getOrCreateAESKey(): String {
        return try {
            // Thử lấy key từ KeyStore
            val aesKeyByte = KeyStoreCrypto.unwrapDH_AESKey(applicationContext)
            val aesKeyBase64 = Base64.encodeToString(aesKeyByte, Base64.NO_WRAP)
            Log.d("SpamImportWorker", "AES key retrieved from KeyStore successfully")
            aesKeyBase64
        } catch (e: Exception) {
            Log.w("SpamImportWorker", "No AES key found in KeyStore, generating new key...", e)
            // Tạo key mới
            generateNewAESKey()
        }.toString()
    }

    /**
     * Tạo AES key mới từ server
     */
    private suspend fun generateNewAESKey(): String? {
        val getServerPublicKeyUseCase = getServerPublicKeyUseCase
            ?: throw Exception("GetServerPublicKeyUseCase not initialized")

        var key: String? = null  // <-- Declare outside try block

        try {
            Log.d("SpamImportWorker", "Generating new AES key from server...")

            // Tạo key pair local
            val keyLocalGen = DHKeyExchangeUtils.generateKeyPair()

            // Tạo request
            val request = GetServerPublicKeyRequest(
                appVersion = "1.0.0",
                platform = "ANDROID",
                clientPublicKey = keyLocalGen.publicKeyBase64.toString()
            )

            // Gọi API lấy server public key
            val result = getServerPublicKeyUseCase.execute(request)

            result.fold(
                onSuccess = { response ->
                    try {
                        // Tính toán shared secret
                        val serverPublicKey = DHKeyExchangeUtils.base64ToBigInteger(response.data.serverPublicKey)
                        val sharedSecretBytes = DHKeyExchangeUtils.computeSharedSecret(
                            keyLocalGen.privateKey, serverPublicKey
                        )

                        // Tạo AES key từ shared secret
                        val aesKey = DHKeyExchangeUtils.generateAESKeyFromSharedSecret(sharedSecretBytes)
                        val aesKeyBytes = Base64.decode(aesKey, Base64.DEFAULT)

                        // Lưu vào KeyStore
                        KeyStoreCrypto.wrapAndStoreDH_AESKey(applicationContext, aesKeyBytes)

                        Log.d("SpamImportWorker", "Successfully generated and stored new AES key")

                        // Trả về key dạng Base64
                        key = Base64.encodeToString(aesKeyBytes, Base64.NO_WRAP)
                    } catch (e: Exception) {
                        Log.e("SpamImportWorker", "Error processing server response", e)
                        throw Exception("Failed to process server response: ${e.message}")
                    }
                },
                onFailure = { exception ->
                    Log.e("SpamImportWorker", "Failed to get server public key", exception)
                    throw Exception("Failed to get server public key: ${exception.message}")
                }
            )
        } catch (e: Exception) {
            Log.e("SpamImportWorker", "Error generating new AES key", e)
            throw Exception("Failed to generate new AES key: ${e.message}")
        }

        return key
    }


    private fun shouldRefreshSpamList(): Boolean {
        val isCached = spamPrefs.getBoolean(PREF_SPAM_LIST_CACHED, false)
        val lastFetched = spamPrefs.getLong(PREF_SPAM_LIST_LAST_FETCHED, 0)
        val currentTime = System.currentTimeMillis()

        return when {
            !isCached -> {
                Log.d("SpamImportWorker", "Spam list not cached yet")
                true
            }
            (currentTime - lastFetched) > CACHE_DURATION_MS -> {
                Log.d("SpamImportWorker", "Spam list cache expired")
                true
            }
            else -> {
                Log.d("SpamImportWorker", "Spam list cache still valid")
                false
            }
        }
    }

    private fun markSpamListCached() {
        spamPrefs.edit()
            .putBoolean(PREF_SPAM_LIST_CACHED, true)
            .putLong(PREF_SPAM_LIST_LAST_FETCHED, System.currentTimeMillis())
            .apply()
        Log.d("SpamImportWorker", "Marked spam list as cached")
    }

    private fun clearSpamListCache() {
        spamPrefs.edit()
            .remove(PREF_SPAM_LIST_CACHED)
            .remove(PREF_SPAM_LIST_LAST_FETCHED)
            .apply()
        Log.d("SpamImportWorker", "Cleared spam list cache")
    }
}
