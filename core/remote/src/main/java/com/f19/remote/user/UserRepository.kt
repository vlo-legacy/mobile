package com.f19.remote.user

import androidx.paging.PagingData
import com.f19.model.request.CheckPhoneRequest
import com.f19.model.request.CreateNameRequest
import com.f19.model.request.LoginRequest
import com.f19.model.request.SubmitLoginRequest
import com.f19.model.request.UpdateBlockSettingRequest
import com.f19.model.request.UpdateProfileRequest
import com.f19.model.request.UpdateRegistrationFlowRequest
import com.f19.model.response.AddItemListBankParam
import com.f19.model.response.AddItemListBankResponse
import com.f19.model.response.BaseResponse
import com.f19.model.response.BlackListResponse
import com.f19.model.response.CheckPhoneResponse
import com.f19.model.response.CheckTokenParam
import com.f19.model.response.CheckTokenResponse
import com.f19.model.response.CreateFlowResponse
import com.f19.model.response.CreateNameResponse
import com.f19.model.response.DeleteAccountParam
import com.f19.model.response.DeleteTokenResponse
import com.f19.model.response.EditItemListBankParam
import com.f19.model.response.FCMParam
import com.f19.model.response.FCMResponse
import com.f19.model.response.GetCountryResponse
import com.f19.model.response.GetListBankResponse
import com.f19.model.response.InputAbout
import com.f19.model.response.SendOtpResponse
import com.f19.model.response.SettingBlockResponse
import com.f19.model.response.SocialMediaResponse
import com.f19.model.response.SubmitLoginResponse
import com.f19.model.response.UpdateAvatarResponse
import com.f19.model.response.UserProfileResponse
import com.f19.model.response.VerifyOtpResponse
import com.f19.model.response.Viewer
import kotlinx.coroutines.flow.Flow
import java.io.File

interface UserRepository {
    //    suspend fun register(request: RegisterRequest): RegisterResponse
    suspend fun login(request: LoginRequest): VerifyOtpResponse
    suspend fun register(request: LoginRequest): VerifyOtpResponse
    suspend fun resendOtp(request: LoginRequest): VerifyOtpResponse
    suspend fun checkPhone(request: CheckPhoneRequest): CheckPhoneResponse

    suspend fun createName(request: CreateNameRequest): CreateNameResponse

    suspend fun getCountry(): GetCountryResponse
    suspend fun createLoginFlow(): CreateFlowResponse
    suspend fun createRegistrationFlow(): CreateFlowResponse
    suspend fun submitLoginFlow(request: SubmitLoginRequest): SubmitLoginResponse

    suspend fun updateRegistrationFlow(request: UpdateRegistrationFlowRequest): SendOtpResponse
    suspend fun getBlockSetting(): SettingBlockResponse
    suspend fun updateBlockSetting(request: UpdateBlockSettingRequest): SettingBlockResponse
    suspend fun getProfile(): UserProfileResponse
    suspend fun updateProfile(request: UpdateProfileRequest): UserProfileResponse

    suspend fun getSocialMedia(): SocialMediaResponse
    suspend fun updateAvatar(imageFile: File): UpdateAvatarResponse
    suspend fun updateUpdatePrivateMode(private: Boolean): UpdateAvatarResponse
    fun getViewedUserPaginated(): Flow<PagingData<Viewer>>
    fun getSearchedUserPaginated(): Flow<PagingData<Viewer>>
    suspend fun getBlackList(page: Int, size: Int): BlackListResponse
    suspend fun deleteItemBlackList(id: String): UpdateAvatarResponse
    suspend fun getListBank(page: Int, size: Int): GetListBankResponse
    suspend fun getAddItemListBank(addItemListBankParam: AddItemListBankParam): AddItemListBankResponse
    suspend fun editAddItemListBank(editItemListBankParam: EditItemListBankParam): AddItemListBankResponse
    suspend fun checkToken(checkTokenParam: CheckTokenParam): CheckTokenResponse
    suspend fun deleteAccount(deleteAccountParam: DeleteAccountParam): DeleteTokenResponse
    suspend fun getNotification(fcmParam: FCMParam): FCMResponse
    suspend fun getAbout(inputAbout: InputAbout): String
    suspend fun notificationViewMe(notification: Boolean): BaseResponse
}