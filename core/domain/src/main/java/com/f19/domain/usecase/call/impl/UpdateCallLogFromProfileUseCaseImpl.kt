package com.f19.domain.usecase.call.impl

import com.f19.domain.usecase.call.UpdateCallLogFromProfileUseCase
import com.f19.local.mapper.CallLogProfileMapper
import com.f19.local.model.ProfileEntity
import com.f19.local.repository.CallLogLocalRepository
import javax.inject.Inject

class UpdateCallLogFromProfileUseCaseImpl @Inject constructor(
    private val callLogLocalRepository: CallLogLocalRepository
) : UpdateCallLogFromProfileUseCase {
    
    override suspend fun execute(phoneNumber: String, profileEntity: ProfileEntity) {
        try {
            // Lấy tất cả call logs của số điện thoại này
            callLogLocalRepository.getCallLogsByPhoneNumber(phoneNumber).collect { logs ->
                val updatedLogs = logs.mapNotNull { callLog ->
                    // Chỉ update nếu có sự khác biệt
                    if (CallLogProfileMapper.shouldUpdateCallLog(callLog, profileEntity)) {
                        CallLogProfileMapper.updateCallLogWithProfile(callLog, profileEntity)
                    } else {
                        null // Không cần update
                    }
                }
                
                // Update CallLogs nếu có thay đổi
                callLogLocalRepository.updateCallLogs(updatedLogs)
            }
        } catch (e: Exception) {
            println("Failed to update call logs from profile: ${e.message}")
        }
    }
}
