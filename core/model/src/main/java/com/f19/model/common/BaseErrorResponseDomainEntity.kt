package com.f19.model.common

data  class BaseErrorResponseDomainEntity (
    val statusCode: Int = 0,
    val errorMsg: String = ""
)