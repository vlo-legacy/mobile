package com.f19.domain.usecase.user.impl

import com.f19.model.response.EditItemListBankParam
import com.f19.remote.user.UserRepository
import javax.inject.Inject

class EditItemListBankUseCase @Inject constructor(
    private val repo: UserRepository
) {
     suspend fun execute(editItemListBankParam: EditItemListBankParam) = repo.editAddItemListBank(editItemListBankParam)
}