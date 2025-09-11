package com.f19.remote.user

import androidx.paging.PagingData
import com.f19.model.common.Resource
import com.f19.model.request.CheckPhoneRequest
import com.f19.model.request.CreateNameRequest
import com.f19.model.request.LoginRequest
import com.f19.model.request.SubmitLoginRequest
import com.f19.model.request.UpdateBlockSettingRequest
import com.f19.model.request.UpdateProfileRequest
import com.f19.model.request.UpdateRegistrationFlowRequest
import com.f19.model.response.AddItemListBankEntity
import com.f19.model.response.AddItemListBankParam
import com.f19.model.response.BlackListDomainEntity
import com.f19.model.response.CheckPhoneDomainEntity
import com.f19.model.response.CheckTokenParam
import com.f19.model.response.CreateFlowDomainEntity
import com.f19.model.response.CreateNameDomainEntity
import com.f19.model.response.DeleteAccountParam
import com.f19.model.response.EditItemListBankParam
import com.f19.model.response.FCMParam
import com.f19.model.response.GetCountryDomainEntity
import com.f19.model.response.GetListBankDomainEntity
import com.f19.model.response.InputAbout
import com.f19.model.response.NotificationDomainEntity
import com.f19.model.response.SendOtpDomainEntity
import com.f19.model.response.SettingBlockEntity
import com.f19.model.response.SocialMediaDomainEntity
import com.f19.model.response.SubmitLoginDomainEntity
import com.f19.model.response.UpdateAvatarDomainEntity
import com.f19.model.response.UserProfileDomainEntity
import com.f19.model.response.UserProfileResponse
import com.f19.model.response.VerifyOtpResponse
import com.f19.model.response.Viewer
import com.f19.model.response.ViewerItemDomainEntity
import kotlinx.coroutines.flow.Flow
import java.io.File

interface UserRepository {
    //    suspend fun register(request: RegisterRequest): RegisterResponse
    suspend fun login(request: LoginRequest): VerifyOtpResponse
    suspend fun register(request: LoginRequest): VerifyOtpResponse
    suspend fun resendOtp(request: LoginRequest): VerifyOtpResponse
    suspend fun checkPhone(request: CheckPhoneRequest): Resource<CheckPhoneDomainEntity>

    suspend fun createName(request: CreateNameRequest): Resource<CreateNameDomainEntity>

    suspend fun getCountry(): Resource<GetCountryDomainEntity>
    suspend fun createLoginFlow(): Resource<CreateFlowDomainEntity>
    suspend fun createRegistrationFlow(): Resource<CreateFlowDomainEntity>
    suspend fun submitLoginFlow(request: SubmitLoginRequest): Resource<SubmitLoginDomainEntity>

    suspend fun updateRegistrationFlow(request: UpdateRegistrationFlowRequest): SendOtpDomainEntity
    suspend fun getBlockSetting(): Resource<SettingBlockEntity>
    suspend fun updateBlockSetting(request: UpdateBlockSettingRequest): Resource<SettingBlockEntity>
    suspend fun getProfile(): Resource<UserProfileDomainEntity>
    suspend fun updateProfile(request: UpdateProfileRequest): Resource<UserProfileDomainEntity>

    suspend fun getSocialMedia(): Resource<SocialMediaDomainEntity>
    suspend fun updateAvatar(imageFile: File): Resource<UpdateAvatarDomainEntity>
    suspend fun updateUpdatePrivateMode(private: Boolean): Resource<Unit>
    fun getViewedUserPaginated(): Flow<PagingData<ViewerItemDomainEntity>>
    fun getSearchedUserPaginated(): Flow<PagingData<ViewerItemDomainEntity>>
    suspend fun getBlackList(page: Int, size: Int): Resource<BlackListDomainEntity>
    suspend fun deleteItemBlackList(id: String): Resource<Unit>
    suspend fun getListBank(page: Int, size: Int): Resource<GetListBankDomainEntity>
    suspend fun getAddItemListBank(addItemListBankParam: AddItemListBankParam): Resource<AddItemListBankEntity>
    suspend fun editAddItemListBank(editItemListBankParam: EditItemListBankParam): Resource<Unit>
    suspend fun checkToken(checkTokenParam: CheckTokenParam): Resource<Unit>
    suspend fun deleteAccount(deleteAccountParam: DeleteAccountParam): Resource<Unit>
    suspend fun getNotification(fcmParam: FCMParam): Resource<Unit>
    suspend fun getAbout(inputAbout: InputAbout,languageCode: String): Resource<String>
    suspend fun updateNotificationSetting(notificationType: String, status: String): Resource<NotificationDomainEntity>
    suspend fun logout(): Resource<Unit>
}