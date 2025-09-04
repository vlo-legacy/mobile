package com.f19.network.mapping

import com.f19.model.common.BaseErrorResponseDomainEntity
import com.f19.network.BaseErrorResponse

fun BaseErrorResponse.toDomainEntity(): BaseErrorResponseDomainEntity {
    return BaseErrorResponseDomainEntity(
        statusCode = this.statusCode ?: 0,
        errorMsg = this.message ?: this.error ?: ""
    )
}