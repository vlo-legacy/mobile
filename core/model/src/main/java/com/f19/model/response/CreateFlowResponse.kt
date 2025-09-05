package com.f19.model.response

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

data class CreateFlowResponse(
    @SerializedName("id")
    val id: String?
)

data class CreateFlowDomainEntity(
    val flow: String = ""
)

fun CreateFlowResponse.toDomainEntity(): CreateFlowDomainEntity{
    return CreateFlowDomainEntity(
        flow = this.id ?: ""
    )
}