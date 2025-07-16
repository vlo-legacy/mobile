package com.f19.domain.usecase.user

import com.f19.model.response.AddItemListBankResponse
import com.f19.model.response.EditItemListBankParam

interface EditItemListBankUseCase {
    suspend fun execute(editItemListBankParam: EditItemListBankParam): Result<AddItemListBankResponse>
}