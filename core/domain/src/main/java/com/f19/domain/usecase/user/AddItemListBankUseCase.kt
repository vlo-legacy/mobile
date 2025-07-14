package com.f19.domain.usecase.user

import com.f19.model.response.AddItemListBankParam
import com.f19.model.response.AddItemListBankResponse
import com.f19.model.response.BlackListResponse
import com.f19.model.response.GetListBankResponse
import com.f19.model.response.UpdateAvatarResponse
import com.f19.model.response.ViewerResponse

interface AddItemListBankUseCase {
    suspend fun execute(addItemListBankParam: AddItemListBankParam): Result<AddItemListBankResponse>
}