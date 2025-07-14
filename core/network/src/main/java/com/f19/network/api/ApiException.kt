package com.f19.network.api


data class ApiException(
    val statusCode: Int,
    val errorMessage: String?,
    override val cause: Throwable? = null
) : Exception(errorMessage, cause)