package com.f19.domain.usecase.user

import com.f19.model.response.AddItemListBankParam
import com.f19.model.response.AddItemListBankResponse
import com.f19.model.response.BaseResponse
import com.f19.model.response.BlackListResponse
import com.f19.model.response.CheckTokenParam
import com.f19.model.response.CheckTokenResponse
import com.f19.model.response.DeleteAccountParam
import com.f19.model.response.DeleteTokenResponse
import com.f19.model.response.FCMParam
import com.f19.model.response.FCMResponse
import com.f19.model.response.GetListBankResponse
import com.f19.model.response.InputAbout
import com.f19.model.response.UpdateAvatarResponse
import com.f19.model.response.ViewerResponse

interface NotificationViewMeUseCase {
    suspend fun execute(notification: Boolean): Result<BaseResponse>
}