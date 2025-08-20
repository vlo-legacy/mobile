package com.f19.phone.ui.viewmodel

import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicBoolean
import com.f19.local.repository.ProfileLocalRepository
import com.f19.local.model.ProfileEntity

/**
 * Helper class để quản lý stream API calls cho profile loading
 * Đảm nhận việc call API tuần tự và cập nhật loading state
 */
class PhoneScreenProfileHelper(
    private val coroutineScope: CoroutineScope,
    private val profileRepository: ProfileLocalRepository,
    private val actualApiCall: suspend (String) -> ProfileEntity? = { null } // Inject actual API call function
) {
    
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
     * Start stream để xử lý API calls tuần tự
     */
    private fun startStreamIfNeeded() {
        if (isStreamRunning.compareAndSet(false, true)) {
            streamJob = coroutineScope.launch {
                Log.d("ProfileHelper", "Starting API processing stream")
                
                while (isStreamRunning.get()) {
                    val phoneNumber = phoneNumberQueue.poll()
                    
                    if (phoneNumber != null) {
                        Log.d("ProfileHelper", "Processing API for phone: $phoneNumber")
                        processApiCall(phoneNumber)
                    } else {
                        // Queue rỗng, dừng stream
                        Log.d("ProfileHelper", "Queue is empty, stopping stream")
                        isStreamRunning.set(false)
                        break
                    }
                    
                    // Delay nhỏ giữa các API calls để tránh spam
                    delay(100)
                }
                
                Log.d("ProfileHelper", "API processing stream stopped")
            }
        }
    }
    
    /**
     * Xử lý API call cho một phone number
     */
    private suspend fun processApiCall(phoneNumber: String) {
        try {
            Log.d("ProfileHelper", "Starting API call for: $phoneNumber")
            
            // Gọi actual API call với timeout
            val profileData = withTimeoutOrNull(API_TIMEOUT) {
                actualApiCall(phoneNumber)
            }
            
            synchronized(processingPhoneNumbers) {
                processingPhoneNumbers.remove(phoneNumber)
            }
            
            if (profileData != null) {
                Log.d("ProfileHelper", "API call successful for: $phoneNumber")
                
                // Lưu data vào database
                try {
                    profileRepository.insertProfile(profileData)
                    Log.d("ProfileHelper", "Profile saved to DB for: $phoneNumber")
                } catch (dbError: Exception) {
                    Log.e("ProfileHelper", "Error saving to DB for: $phoneNumber", dbError)
                }
                
                // Emit success với data từ API
                _apiResultFlow.emit(ApiResult.Success(phoneNumber, profileData))
            } else {
                Log.w("ProfileHelper", "API call timeout for: $phoneNumber")
                _apiResultFlow.emit(ApiResult.Timeout(phoneNumber))
            }
            
        } catch (e: Exception) {
            Log.e("ProfileHelper", "API call error for: $phoneNumber", e)
            
            synchronized(processingPhoneNumbers) {
                processingPhoneNumbers.remove(phoneNumber)
            }
            
            _apiResultFlow.emit(ApiResult.Error(phoneNumber, e.message ?: "Unknown error"))
        }
    }
    /**
     * Kiểm tra xem profile đã tồn tại trong database hay chưa
     */
    suspend fun isProfileExistsInDB(phoneNumber: String): Boolean {
        return try {
            profileRepository.getProfileByPhoneNumber(phoneNumber) != null
        } catch (e: Exception) {
            Log.e("ProfileHelper", "Error checking profile in DB for: $phoneNumber", e)
            false
        }
    }
    
    /**
     * Kiểm tra xem phone number có đang được xử lý không
     */
    fun isPhoneNumberProcessing(phoneNumber: String): Boolean {
        return synchronized(processingPhoneNumbers) {
            processingPhoneNumbers.contains(phoneNumber)
        }
    }
    
    /**
     * Clear queue và reset state
     */
    fun clearQueue() {
        phoneNumberQueue.clear()
        synchronized(processingPhoneNumbers) {
            processingPhoneNumbers.clear()
        }
        isStreamRunning.set(false)
        streamJob?.cancel()
        Log.d("ProfileHelper", "Queue cleared and stream stopped")
    }
    
    /**
     * Get số lượng phone numbers đang trong queue
     */
    fun getQueueSize(): Int {
        return phoneNumberQueue.size
    }
    
    /**
     * Get số lượng phone numbers đang được xử lý
     */
    fun getProcessingCount(): Int {
        return synchronized(processingPhoneNumbers) {
            processingPhoneNumbers.size
        }
    }
}
