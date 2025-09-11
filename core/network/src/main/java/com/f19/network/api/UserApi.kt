package com.f19.network.api

import com.f19.model.common.Resource
import com.f19.model.request.CreateNameRequest
import com.f19.model.request.LoginRequest
import com.f19.model.request.RegisterRequest
import com.f19.model.request.SubmitLoginBody
import com.f19.model.request.UpdateBlockSettingRequest
import com.f19.model.request.UpdateProfileRequest
import com.f19.model.request.UpdateRegistrationBody
import com.f19.model.response.AddItemListBankParam
import com.f19.model.response.AddItemListBankResponse
import com.f19.model.response.BaseResponse
import com.f19.model.response.BlackListResponse
import com.f19.model.response.CheckPhoneResponse
import com.f19.model.response.CheckTokenParam
import com.f19.model.response.CreateFlowResponse
import com.f19.model.response.CreateNameResponse
import com.f19.model.response.EditItemListBankRequest
import com.f19.model.response.FCMParam
import com.f19.model.response.FCMResponse
import com.f19.model.response.GetCountryResponse
import com.f19.model.response.GetListBankResponse
import com.f19.model.response.RegisterResponse
import com.f19.model.response.SendOtpResponse
import com.f19.model.response.SettingBlockResponse
import com.f19.model.response.SocialMediaResponse
import com.f19.model.response.SubmitLoginResponse
import com.f19.model.response.UpdateAvatarResponse
import com.f19.model.response.UserProfileResponse
import com.f19.model.response.NotificationResponse
import com.f19.model.response.VerifyOtpResponse
import com.f19.model.response.ViewerResponse
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

interface UserApi {
    @Headers(
        "Content-Type: application/json" // Chỉ giữ Content-Type từ curl
    )

    @POST("v1/users/register")
    suspend fun registerUser(
        @Body body: RegisterRequest
    ): RegisterResponse

    @POST("v1/auth/login")
    suspend fun login(
        @Body body: LoginRequest
    ): VerifyOtpResponse

    @POST("v1/users/register")
    suspend fun register(
        @Body body: LoginRequest
    ): VerifyOtpResponse

    @POST("v1/users/resend-otp")
    suspend fun resendOtp(
        @Body body: LoginRequest
    ): VerifyOtpResponse

    @GET("api/identities:checkExistence")
    suspend fun checkPhone(
        @Query("identifier") identifier: String
    ): Resource<CheckPhoneResponse>

    @PUT("api/identities/{id}")
    suspend fun createName(
        @Path("id") idCreate: String,
        @Body body: CreateNameRequest
    ): Resource<CreateNameResponse>

    @GET("v1/countries?page=0&size=200")
    suspend fun getCountry(
    ): Resource<GetCountryResponse>

    @GET("self-service/login/api")
    suspend fun createLoginFlow(
    ): Resource<CreateFlowResponse>

    @GET("self-service/registration/api")
    suspend fun createRegistration(
    ): Resource<CreateFlowResponse>

    @POST("self-service/login")
    @Headers("Content-Type: application/json")
    suspend fun submitLogin(
        @Body body: SubmitLoginBody,
        @Query("flow") identifier: String
    ): Resource<SubmitLoginResponse>

    @POST("self-service/registration")
    @Headers("Content-Type: application/json")
    suspend fun updateRegistrationFlow(
        @Body body: UpdateRegistrationBody,
        @Query("flow") identifier: String
    ): SendOtpResponse

    @GET("v1/block-settings/current")
    suspend fun getBlockSetting(
    ): Resource<SettingBlockResponse>

    @PUT("v1/block-settings/current")
    suspend fun updateBlockSetting(
        @Body body: UpdateBlockSettingRequest
    ): Resource<SettingBlockResponse>

    @GET("v1/profiles/me")
    suspend fun getProfile(
    ): Resource<UserProfileResponse>

    @PUT("v1/profiles/me/personal-info")
    suspend fun updateProfile(
        @Body body: UpdateProfileRequest,
    ): Resource<UserProfileResponse>

    @GET("v1/social-media-links?page=0&size=20")
    suspend fun getSocialMedia(
    ): Resource<SocialMediaResponse>

    @Multipart
    @POST("v1/file/avatar")
    suspend fun changeAvatar(
        @Part image: MultipartBody.Part
    ): Resource<UpdateAvatarResponse>

    @POST("v1/profiles/me/private-mode/{private}")
    suspend fun updatePrivateMode(
        @Path("private") private: String,
    ): Resource<Unit>

    @GET("v1/view-histories/view-me")
    suspend fun getViewedUser(
        @Query("page") page: Int,
        @Query("size") size: Int
    ): ViewerResponse

    @GET("v1/user-searches/searchers")
    suspend fun getSearchedUser(
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int
    ): ViewerResponse

    @GET("v1/bank-account-blacklist")
    suspend fun getBlackList(
        @Query("page") page: Int,
        @Query("size") size: Int
    ): Resource<BlackListResponse>

    @DELETE("v1/bank-account-blacklist/{id}")
    suspend fun deleteItemBlackList(
        @Path("id") id: String
    ): Resource<Unit>

    @GET("v1/banks")
    suspend fun getListBank(
        @Query("page") page: Int,
        @Query("size") size: Int
    ): Resource<GetListBankResponse>

    @POST("v1/bank-account-blacklist")
    suspend fun addItemToBankList(
        @Body param: AddItemListBankParam
    ): Resource<AddItemListBankResponse>

    @PUT("v1/bank-account-blacklist/{id}")
    suspend fun editItemToBankList(
        @Path("id") id: String,
        @Body param: EditItemListBankRequest
    ): Resource<Unit>

    @POST("analysis/v1/actions")
    suspend fun checkToken(
        @Body body: CheckTokenParam,
    ): Resource<Unit>

    @DELETE("api/identities/{userId}")
    suspend fun deleteAccount(
        @Path("userId") userId: String,
    ): Resource<Unit>

    @POST("v1/notifications/subscribe")
    suspend fun notification(
        @Body body: FCMParam
    ): Resource<Unit>

    @GET
    suspend fun getAbout(@Url url: String): Resource<String>

    @PUT("v1/notifications/{notificationType}/{status}")
    suspend fun updateNotificationSetting(
        @Path("notificationType") notificationType: String,
        @Path("status") status: String,
    ): Resource<NotificationResponse>

    @DELETE("self-service/logout/api")
    @Headers("accept: */*")
    suspend fun logout(): Resource<Unit>
}