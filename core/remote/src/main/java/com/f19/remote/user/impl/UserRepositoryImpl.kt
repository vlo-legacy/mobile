package com.f19.remote.user.impl

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.f19.model.request.CheckPhoneRequest
import com.f19.model.request.CreateNameRequest
import com.f19.model.request.LoginRequest
import com.f19.model.request.SubmitLoginRequest
import com.f19.model.request.UpdateBlockSettingRequest
import com.f19.model.request.UpdateProfileRequest
import com.f19.model.request.UpdateRegistrationFlowRequest
import com.f19.model.request.toBody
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
import com.f19.model.response.ViewerResponse
import com.f19.network.api.UserApi
import com.f19.remote.user.UserRepository
import com.f19.remote.user.UserViewedMePagingSource
import kotlinx.coroutines.flow.Flow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val userApi: UserApi,
    @JvmSuppressWildcards private val baseUrl: String,
) : UserRepository {
//    override suspend fun register(request: RegisterRequest): RegisterResponse =
//        userApi.registerUser(request)

    override suspend fun login(request: LoginRequest): VerifyOtpResponse =
        userApi.login(request)

    override suspend fun register(request: LoginRequest): VerifyOtpResponse =
        userApi.register(request)

    override suspend fun resendOtp(request: LoginRequest): VerifyOtpResponse =
        userApi.resendOtp(request)


    override suspend fun checkPhone(request: CheckPhoneRequest): CheckPhoneResponse =
        userApi.checkPhone(request.identifier)

    override suspend fun createName(request: CreateNameRequest): CreateNameResponse {
        return userApi.createName(
            idCreate = request.idCreate,
            body = request
        )
    }

    override suspend fun getCountry(): GetCountryResponse =
        userApi.getCountry()

    override suspend fun createLoginFlow(): CreateFlowResponse =
        userApi.createLoginFlow()

    override suspend fun createRegistrationFlow(): CreateFlowResponse =
        userApi.createRegistration()

    override suspend fun submitLoginFlow(request: SubmitLoginRequest): SubmitLoginResponse {
        val body = request.toBody()
        return userApi.submitLogin(
            body = body,
            identifier = request.flow
        )
    }

    override suspend fun updateRegistrationFlow(request: UpdateRegistrationFlowRequest): SendOtpResponse {
        val body = request.toBody()
        return userApi.updateRegistrationFlow(
            body = body,
            identifier = request.flow
        )
    }

    override suspend fun getBlockSetting(): SettingBlockResponse =
        userApi.getBlockSetting()

    override suspend fun updateBlockSetting(request: UpdateBlockSettingRequest): SettingBlockResponse =
        userApi.updateBlockSetting(request)

    override suspend fun getProfile(): UserProfileResponse =
        userApi.getProfile()

    override suspend fun updateProfile(request: UpdateProfileRequest): UserProfileResponse =
        userApi.updateProfile(request)

    override suspend fun getSocialMedia(): SocialMediaResponse =
        userApi.getSocialMedia()

    override suspend fun updateAvatar(imageFile: File): UpdateAvatarResponse {
        if (!imageFile.exists()) {
            throw Exception("File does not exist")
        }

        val requestFile = imageFile.asRequestBody("image/*".toMediaTypeOrNull())
        val imagePart = MultipartBody.Part.createFormData("image", imageFile.name, requestFile)

        return userApi.changeAvatar(imagePart)
    }

    override suspend fun updateUpdatePrivateMode(private: Boolean): UpdateAvatarResponse =
        userApi.updatePrivateMode(private.toString().uppercase())

    override fun getViewedUserPaginated(): Flow<PagingData<Viewer>> = Pager(
        config = PagingConfig(
            pageSize = 20,
            prefetchDistance = 10,
            initialLoadSize = 20,
        ),
        pagingSourceFactory = {
            UserViewedMePagingSource(remoteDataSource = userApi)
        }
    ).flow

    override fun getSearchedUserPaginated(): Flow<PagingData<Viewer>> = Pager(
        config = PagingConfig(
            pageSize = 20,
            prefetchDistance = 10,
            initialLoadSize = 20,
        ),
        pagingSourceFactory = {
            UserViewedMePagingSource(
                remoteDataSource = userApi,
                type = UserViewedMePagingSource.Type.SEARCHED_ME
            )
        }
    ).flow

    override suspend fun getBlackList(
        page: Int,
        size: Int,
    ): BlackListResponse =
        userApi.getBlackList(page, size)

    override suspend fun deleteItemBlackList(id: String): UpdateAvatarResponse =
        userApi.deleteItemBlackList(id)

    override suspend fun getListBank(
        page: Int,
        size: Int,
    ): GetListBankResponse =
        userApi.getListBank(page, size)

    override suspend fun getAddItemListBank(addItemListBankParam: AddItemListBankParam): AddItemListBankResponse =
        userApi.addItemToBankList(addItemListBankParam)

    override suspend fun editAddItemListBank(request: EditItemListBankParam): AddItemListBankResponse {
        val param = request.toBody()
        return userApi.editItemToBankList(
            param = param,
            id = request.id
        )
    }

    override suspend fun checkToken(checkTokenParam: CheckTokenParam): CheckTokenResponse =
        userApi.checkToken(checkTokenParam)

    override suspend fun deleteAccount(deleteAccountParam: DeleteAccountParam): DeleteTokenResponse =
        userApi.deleteAccount(deleteAccountParam.userId)

    override suspend fun getNotification(fcmParam: FCMParam): FCMResponse =
        userApi.notification(fcmParam)

    override suspend fun getAbout(inputAbout: InputAbout): String {
        val section = when (inputAbout) {
            InputAbout.PRIVACY_POLICY -> "cms/v1/policy/webview/PRIVACY_POLICY"
            InputAbout.TOF -> "cms/v1/policy/webview/TERMS_OF_SERVICE"
            InputAbout.USER_GUIDE -> "cms/v1/policy/webview/TERMS_OF_USE"
        }
        // Sử dụng base URL từ dependency injection
        val fullUrl = "$baseUrl$section"
        return userApi.getAbout(fullUrl)
    }

    override suspend fun notificationViewMe(notification: Boolean): BaseResponse =
        userApi.notificationViewMe(if (notification) "ON" else "OFF")
}