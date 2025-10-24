package com.f19.remote.user.impl

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.f19.model.common.Resource
import com.f19.model.common.UnknownException
import com.f19.model.common.map
import com.f19.model.request.CheckPhoneRequest
import com.f19.model.request.CreateNameRequest
import com.f19.model.request.LoginRequest
import com.f19.model.request.SubmitLoginRequest
import com.f19.model.request.UpdateBlockSettingRequest
import com.f19.model.request.UpdateProfileRequest
import com.f19.model.request.UpdateRegistrationFlowRequest
import com.f19.model.request.toBody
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
import com.f19.network.graphql.api.NotificationGraphQLApi
import com.f19.model.response.SettingBlockEntity
import com.f19.model.response.SocialMediaDomainEntity
import com.f19.model.response.UpdateAvatarDomainEntity
import com.f19.model.response.UserProfileDomainEntity
import com.f19.model.response.VerifyOtpResponse
import com.f19.model.response.ViewerItemDomainEntity
import com.f19.model.response.toDomainEntity
import com.f19.network.api.UserApi
import com.f19.network.graphql.api.FileGraphQLApi
import com.f19.network.graphql.api.InfoGraphQLApi
import com.f19.network.graphql.api.SearchGraphQLApi
import com.f19.network.graphql.api.UserGraphQLApi
import com.f19.remote.user.UserRepository
import com.f19.remote.user.UserViewedMePagingSource
import kotlinx.coroutines.flow.Flow
import java.io.File
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val userApi: UserApi,
    private val userGraphQlApi: UserGraphQLApi,
    private val searchGraphQLApi: SearchGraphQLApi,
    private val notificationGraphQLApi: NotificationGraphQLApi,
    private val infoGraphQLApi: InfoGraphQLApi,
    private val fileGraphQLApi: FileGraphQLApi,
) : UserRepository {

    override suspend fun login(request: LoginRequest): VerifyOtpResponse =
        userApi.login(request)

    override suspend fun register(request: LoginRequest): VerifyOtpResponse =
        userApi.register(request)

    override suspend fun resendOtp(request: LoginRequest): VerifyOtpResponse =
        userApi.resendOtp(request)


    override suspend fun checkPhone(request: CheckPhoneRequest): Resource<CheckPhoneDomainEntity> =
        userApi.checkPhone(request.identifier).map { it.toDomainEntity() }

    override suspend fun createName(request: CreateNameRequest): Resource<CreateNameDomainEntity>{
        return userApi.createName(
            idCreate = request.idCreate,
            body = request
        ).map { it.toDomainEntity() }
    }

    override suspend fun getCountry(): Resource<GetCountryDomainEntity> =
        infoGraphQLApi.getCountries()

    override suspend fun createLoginFlow(): Resource<CreateFlowDomainEntity> =
        userApi.createLoginFlow().map { it.toDomainEntity() }

    override suspend fun createRegistrationFlow(): Resource<CreateFlowDomainEntity> =
        userApi.createRegistration().map { it.toDomainEntity() }

    override suspend fun submitLoginFlow(request: SubmitLoginRequest): SendOtpDomainEntity{
        val body = request.toBody()
        return userApi.submitLogin(
            body = body,
            identifier = request.flow
        ).toDomainEntity()
    }

    override suspend fun updateRegistrationFlow(request: UpdateRegistrationFlowRequest): SendOtpDomainEntity {
        val body = request.toBody()
        return userApi.updateRegistrationFlow(
            body = body,
            identifier = request.flow
        ).toDomainEntity()
    }

    override suspend fun getBlockSetting(): Resource<SettingBlockEntity> =
        userGraphQlApi.getMyBlockSettings().map { it.toDomainEntity() }

    override suspend fun updateBlockSetting(request: UpdateBlockSettingRequest): Resource<SettingBlockEntity> =
        userGraphQlApi.updateMyBlockSettings(request).map { it.toDomainEntity() }

    override suspend fun getProfile(): Resource<UserProfileDomainEntity> =
        userGraphQlApi.getMyProfile()

    override suspend fun updateProfile(request: UpdateProfileRequest): Resource<UserProfileDomainEntity> =
        userGraphQlApi.updateMyProfile(request)

    override suspend fun getSocialMedia(): Resource<SocialMediaDomainEntity> =
        userGraphQlApi.getSocialMediaLinks()

    override suspend fun updateAvatar(
        imageFile: File,
        name: String,
        phoneNumber: String
    ): Resource<UpdateAvatarDomainEntity> {
        if (!imageFile.exists()) {
            throw Exception("File does not exist")
        }

        return when (val uploadResult = fileGraphQLApi.uploadAvatar(imageFile)) {
            is Resource.Success -> {
                val uploadResponse = uploadResult.data

                val fileUrl = uploadResponse.file?.url
                if (!uploadResponse.success || fileUrl == null) {
                    Resource.Error(
                        UnknownException(
                            error = null,
                            message = uploadResponse.error ?: "Upload failed: No URL returned",
                            requestUrl = "file/graphql"
                        )
                    )
                } else {
                    val updateRequest = UpdateProfileRequest(
                        name = name,
                        phoneNumber = phoneNumber,
                        avatarURL = fileUrl
                    )

                    userGraphQlApi.updateMyProfile(updateRequest).map {
                        UpdateAvatarDomainEntity(
                            code = 200,
                            message = "Avatar updated successfully",
                            success = true,
                            data = fileUrl
                        )
                    }
                }
            }
            is Resource.Error -> Resource.Error(uploadResult.error)
            else -> Resource.Error(
                UnknownException(
                    error = null,
                    message = "Unexpected state when uploading avatar",
                    requestUrl = "file/graphql"
                )
            )
        }
    }

    override suspend fun updateUpdatePrivateMode(private: Boolean): Resource<Unit> =
        userGraphQlApi.updatePrivateMode(private.toString()).map { }

    override fun getViewedUserPaginated(): Flow<PagingData<ViewerItemDomainEntity>> = Pager(
        config = PagingConfig(
            pageSize = 20,
            prefetchDistance = 10,
            initialLoadSize = 20,
        ),
        pagingSourceFactory = {
            UserViewedMePagingSource(
                userGraphQLApi = userGraphQlApi,
                searchGraphQLApi = searchGraphQLApi,
                type = UserViewedMePagingSource.Type.VIEWED_ME
            )
        }
    ).flow

    override fun getSearchedUserPaginated(): Flow<PagingData<ViewerItemDomainEntity>> = Pager(
        config = PagingConfig(
            pageSize = 20,
            prefetchDistance = 10,
            initialLoadSize = 20,
        ),
        pagingSourceFactory = {
            UserViewedMePagingSource(
                userGraphQLApi = userGraphQlApi,
                searchGraphQLApi = searchGraphQLApi,
                type = UserViewedMePagingSource.Type.SEARCHED_ME
            )
        }
    ).flow

    override suspend fun getBlackList(
        page: Int,
        size: Int,
    ): Resource<BlackListDomainEntity> =
        userApi.getBlackList(page, size).map { it.toDomainEntity() }

    override suspend fun deleteItemBlackList(id: String): Resource<Unit> =
        userApi.deleteItemBlackList(id)

    override suspend fun getListBank(
        page: Int,
        size: Int,
    ): Resource<GetListBankDomainEntity> =
        infoGraphQLApi.getBanks(page = page, limit = size)

    override suspend fun getAddItemListBank(addItemListBankParam: AddItemListBankParam): Resource<AddItemListBankEntity> =
        userApi.addItemToBankList(addItemListBankParam).map { it.toDomainEntity() }

    override suspend fun editAddItemListBank(editItemListBankParam: EditItemListBankParam): Resource<Unit> {
        val param = editItemListBankParam.toBody()
        return userApi.editItemToBankList(
            param = param,
            id = editItemListBankParam.id
        )
    }

    override suspend fun checkToken(checkTokenParam: CheckTokenParam): Resource<Unit> =
        userApi.checkToken(checkTokenParam)

    override suspend fun deleteAccount(deleteAccountParam: DeleteAccountParam): Resource<Unit> =
        userApi.deleteAccount(deleteAccountParam.userId)

    override suspend fun getNotification(fcmParam: FCMParam): Resource<Unit> =
        notificationGraphQLApi.subscribeDevice(fcmParam)

    override suspend fun getAbout(inputAbout: InputAbout,languageCode: String): Resource<String> {
        val section = when (inputAbout) {
            InputAbout.PRIVACY_POLICY -> "cms/v1/policy/webview/PRIVACY_POLICY?languageCode=$languageCode"
            InputAbout.TOF -> "cms/v1/policy/webview/TERMS_OF_SERVICE?languageCode=$languageCode"
            InputAbout.USER_GUIDE -> "cms/v1/policy/webview/TERMS_OF_USE?languageCode=$languageCode"
        }
//        val fullUrl = "$baseUrl$section"
        return userApi.getAbout(section)
    }

    override suspend fun updateNotificationSetting(notificationType: String, status: String): Resource<NotificationDomainEntity> {
        val isEnabled = status == "ON"
        return when (notificationType) {
            "VIEW_ME" -> notificationGraphQLApi.updateNotificationPreferences(
                viewMeNotifications = isEnabled,
                searchMeNotifications = null
            )
            "SEARCH_ME" -> notificationGraphQLApi.updateNotificationPreferences(
                viewMeNotifications = null,
                searchMeNotifications = isEnabled
            )
            else -> notificationGraphQLApi.updateNotificationPreferences(
                viewMeNotifications = null,
                searchMeNotifications = null
            )
        }
    }

    override suspend fun logout(): Resource<Unit> =
        userApi.logout()
}