package com.f19.phone.ui.viewmodel

import android.content.Context
import android.util.Log
import com.f19.call.helpers.getPhoneTypeStringV2
import com.f19.common.utils.formatPhoneToE164
import com.f19.domain.usecase.search.impl.GetProfilesBasicInfoUseCase
import com.f19.local.model.ApiPhoneCacheEntity
import com.f19.local.model.ProfileEntity
import com.f19.local.repository.ApiPhoneCacheLocalRepository
import com.f19.local.repository.ProfileLocalRepository
import com.f19.model.common.Resource
import com.f19.model.common.onError
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Helper class để quản lý stream API calls cho profile loading
 * Đảm nhận việc call API tuần tự và cập nhật loading state
 */
class PhoneScreenProfileHelper(
    private val context: Context,
    private val coroutineScope: CoroutineScope,
    private val profileRepository: ProfileLocalRepository,
    private val apiPhoneCacheLocalRepository: ApiPhoneCacheLocalRepository,
    private val getProfilesBasicInfoUseCase: GetProfilesBasicInfoUseCase?
) {

    companion object {
        private const val BATCH_SIZE = 5
    }

    // Queue chứa các phone number cần call API
    private val phoneNumberQueue = ConcurrentLinkedQueue<String>()

    // Set chứa các phone number đang được xử lý để tránh duplicate
    private val processingPhoneNumbers = mutableSetOf<String>()

    // Flow để emit các kết quả API
    private val _apiResultFlow = MutableSharedFlow<ApiResult>()
    val apiResultFlow: SharedFlow<ApiResult> = _apiResultFlow.asSharedFlow()

    // Flag để kiểm tra xem stream có đang chạy không
    private val isStreamRunning = AtomicBoolean(false)

    // Job để quản lý stream
    private var streamJob: Job? = null

    // Timeout cho mỗi API call (5 giây)
    private val API_TIMEOUT = 5000L

    /**
     * Sealed class để định nghĩa các loại kết quả API
     */
    sealed class ApiResult(val phoneNumber: String) {
        class Loading(phoneNumber: String) : ApiResult(phoneNumber)
        class Success(phoneNumber: String, val data: Any?) : ApiResult(phoneNumber)
        class Error(phoneNumber: String, val error: String) : ApiResult(phoneNumber)
        class Timeout(phoneNumber: String) : ApiResult(phoneNumber)
    }

    /**
     * Thêm phone number vào queue để xử lý API
     * Kiểm tra database trước khi thêm vào queue
     */
    fun addPhoneNumberToQueue(phoneNumber: String) {
        coroutineScope.launch {
            // Kiểm tra xem đã đang được xử lý chưa (không cần suspend)
            val isAlreadyProcessing = synchronized(processingPhoneNumbers) {
                processingPhoneNumbers.contains(phoneNumber)
            }

            if (isAlreadyProcessing) {
                Log.d("ProfileHelper", "Phone number already in processing: $phoneNumber")
                return@launch
            }

            // Kiểm tra database trước (bên ngoài synchronized block)
            val existingProfile = profileRepository.getProfileByPhoneNumber(phoneNumber)

            if (existingProfile != null) {
                Log.d("ProfileHelper", "Profile already exists in DB for: $phoneNumber, skipping API call")
                // Emit success với data từ database (bên ngoài synchronized block)
                _apiResultFlow.emit(ApiResult.Success(phoneNumber, existingProfile))
                return@launch
            }

            // Thêm vào queue để call API
            val shouldStartStream = synchronized(processingPhoneNumbers) {
                // Double-check để tránh race condition
                if (!processingPhoneNumbers.contains(phoneNumber)) {
                    phoneNumberQueue.offer(phoneNumber)
                    processingPhoneNumbers.add(phoneNumber)
                    Log.d("ProfileHelper", "Added phone to queue: $phoneNumber, queue size: ${phoneNumberQueue.size}")
                    true
                } else {
                    Log.d("ProfileHelper", "Phone number already added to processing during check: $phoneNumber")
                    false
                }
            }

            if (shouldStartStream) {
                // Emit loading state (bên ngoài synchronized block)
                _apiResultFlow.emit(ApiResult.Loading(phoneNumber))

                // Start stream nếu chưa chạy
                startStreamIfNeeded()
            }
        }
    }

    /**
     * Start stream để xử lý API calls với batch processing
     */
    private fun startStreamIfNeeded() {
        if (isStreamRunning.compareAndSet(false, true)) {
            streamJob = coroutineScope.launch {
                Log.d("ProfileHelper", "Starting API processing stream")

                while (isStreamRunning.get()) {
                    // Lấy tối đa BATCH_SIZE phone numbers từ queue
                    val phoneNumbers = mutableListOf<String>()
                    repeat(BATCH_SIZE) {
                        val phoneNumber = phoneNumberQueue.poll()
                        if (phoneNumber != null) {
                            phoneNumbers.add(phoneNumber)
                        }
                    }

                    if (phoneNumbers.isNotEmpty()) {
                        Log.d("ProfileHelper", "Processing API batch for phones: $phoneNumbers")
                        processBatchApiCall(phoneNumbers)
                    } else {
                        // Queue rỗng, dừng stream
                        Log.d("ProfileHelper", "Queue is empty, stopping stream")
                        isStreamRunning.set(false)
                        break
                    }

                    // Delay nhỏ giữa các batch API calls
                    delay(200)
                }

                Log.d("ProfileHelper", "API processing stream stopped")
            }
        }
    }

    /**
     * Xử lý batch API call cho nhiều phone numbers
     */
    private suspend fun processBatchApiCall(phoneNumbers: List<String>) {
        try {
            Log.d("ProfileHelper", "Starting batch API call for: $phoneNumbers")

            if (getProfilesBasicInfoUseCase == null) {
                Log.e("ProfileHelper", "GetProfilesBasicInfoUseCase is null")
                phoneNumbers.forEach { phoneNumber ->
                    synchronized(processingPhoneNumbers) {
                        processingPhoneNumbers.remove(phoneNumber)
                    }
                    _apiResultFlow.emit(ApiResult.Error(phoneNumber, "UseCase not available"))
                }
                return
            }

            // Gọi batch API với timeout
            val result = withTimeoutOrNull(API_TIMEOUT) {
                getProfilesBasicInfoUseCase(phoneNumbers)
            }

            if (result != null && result is Resource.Success) {
                val response = result.data
                if (response.success) {
                    val processedPhones = mutableSetOf<String>()
                    
                    response.data.forEach { profileBasicInfo ->
                        try {
                            // Convert ProfileBasicInfo to ProfileEntity
                            val profileEntity = ProfileEntity(
                                phoneNumber = context.formatPhoneToE164(profileBasicInfo.phoneNumber),
                                id = profileBasicInfo.id,
                                userId = profileBasicInfo.userId,
                                name = profileBasicInfo.name,
                                verified = profileBasicInfo.verified,
                                type = profileBasicInfo.type,
                                classification = profileBasicInfo.classification,
                                description = profileBasicInfo.description,
                                address = profileBasicInfo.address,
                                birthDate = profileBasicInfo.birthDate,
                                website = profileBasicInfo.website,
                                email = profileBasicInfo.email,
                                companyName = profileBasicInfo.companyName,
                                avatarUrl = profileBasicInfo.avatarUrl,
                                position = profileBasicInfo.position,
                                companyAddress = profileBasicInfo.companyAddress,
                                companyWebsite = profileBasicInfo.companyWebsite,
                                createdAt = System.currentTimeMillis(),
                                updatedAt = System.currentTimeMillis(),
                                givenName = profileBasicInfo.givenName
                            )

                            // Lưu vào database
                            if(profileBasicInfo.name?.isNotEmpty() ?: "".isNotEmpty()||profileBasicInfo.userId?.isNotEmpty() ?: "".isNotEmpty()){
                                profileRepository.insertProfile(profileEntity)
                            }

                            val cacheEntity = ApiPhoneCacheEntity(
                                number = context.formatPhoneToE164(profileBasicInfo.phoneNumber),
                                classification = profileBasicInfo.classification,
                                name = profileBasicInfo.name?:"",
                                phone_id = profileBasicInfo.id?:"",
                                phone_type = getPhoneTypeStringV2(profileBasicInfo.type),
                                type = 0,
                                user_id = profileBasicInfo.userId?:"",
                                spam_score = 0.0,
                                created_at = System.currentTimeMillis(),
                                updated_at = System.currentTimeMillis(),
                                avatar = profileBasicInfo.avatarUrl?:"",
                            )
                            apiPhoneCacheLocalRepository.insertPhoneCache(cacheEntity)
                            Log.d("ProfileHelper", "Profile saved to DB for: ${profileBasicInfo.phoneNumber}")

                            // Emit success
                            _apiResultFlow.emit(ApiResult.Success(profileBasicInfo.phoneNumber, profileEntity))
                            processedPhones.add(profileBasicInfo.phoneNumber)

                        } catch (e: Exception) {
                            Log.e("ProfileHelper", "Error processing profile for: ${profileBasicInfo.phoneNumber}", e)
                            _apiResultFlow.emit(ApiResult.Error(profileBasicInfo.phoneNumber, e.message ?: "Processing error"))
                            processedPhones.add(profileBasicInfo.phoneNumber)
                        }
                    }

                    // Xử lý các phone numbers không có trong response
                    phoneNumbers.forEach { phoneNumber ->
                        if (!processedPhones.contains(phoneNumber)) {
                            Log.w("ProfileHelper", "No profile data returned for: $phoneNumber")
                            _apiResultFlow.emit(ApiResult.Error(phoneNumber, "No data available"))
                        }
                    }
                } else {
                    Log.e("ProfileHelper", "API response indicates failure: ${response?.message}")
                    phoneNumbers.forEach { phoneNumber ->
                        _apiResultFlow.emit(ApiResult.Error(phoneNumber, response?.message ?: "API response failed"))
                    }
                }
            } else {
                if (result == null) {
                    Log.w("ProfileHelper", "Batch API call timeout for: $phoneNumbers")
                    phoneNumbers.forEach { phoneNumber ->
                        _apiResultFlow.emit(ApiResult.Timeout(phoneNumber))
                    }
                } else {
                    result.onError { error ->
                        phoneNumbers.forEach { phoneNumber ->
                            _apiResultFlow.emit(ApiResult.Error(phoneNumber, error.message ?: "API call failed"))
                        }
                    }
                }
            }

        } catch (e: Exception) {
            Log.e("ProfileHelper", "Batch API call error for: $phoneNumbers", e)
            phoneNumbers.forEach { phoneNumber ->
                _apiResultFlow.emit(ApiResult.Error(phoneNumber, e.message ?: "Unknown error"))
            }
        } finally {
            // Remove tất cả phone numbers khỏi processing set
            synchronized(processingPhoneNumbers) {
                phoneNumbers.forEach { phoneNumber ->
                    processingPhoneNumbers.remove(phoneNumber)
                }
            }
        }
    }
}
