package com.f19.network.graphql

import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.exception.ApolloHttpException
import com.apollographql.apollo.exception.ApolloNetworkException
import com.f19.model.common.BadRequestException
import com.f19.model.common.BaseErrorResponseDomainEntity
import com.f19.model.common.CustomException
import com.f19.model.common.NetworkAuthenticationException
import com.f19.model.common.NetworkException
import com.f19.model.common.NetworkForbiddenException
import com.f19.model.common.NetworkResourceNotFoundException
import com.f19.model.common.NetworkServerException
import com.f19.model.common.NoNetworkException
import com.f19.model.common.RequestTimeoutException
import com.f19.model.common.UnknownException

/**
 * Extension function to convert Apollo exceptions to custom exceptions
 *
 * Maps various Apollo exception types to our existing domain exception hierarchy.
 * This ensures GraphQL errors are handled consistently with REST API errors.
 *
 * Mapping:
 * - ApolloNetworkException -> NoNetworkException (no connectivity)
 * - ApolloHttpException with status codes -> Corresponding HTTP exceptions
 * - Other exceptions -> UnknownException
 *
 * @return Mapped CustomException that can be wrapped in Resource.Error
 */
fun ApolloException.toCustomException(): CustomException {
    val requestUrl = "GraphQL"

    return when (this) {
        is ApolloNetworkException -> {
            NoNetworkException(
                error = null,
                message = "Network error: ${this.message ?: "Unable to connect to server"}",
                requestUrl = requestUrl
            )
        }
        is ApolloHttpException -> {
            when (statusCode) {
                400 -> BadRequestException(
                    error = createErrorFromMessage(this.message),
                    requestUrl = requestUrl
                )
                401 -> NetworkAuthenticationException(
                    error = createErrorFromMessage("Unauthorized: Please log in again"),
                    requestUrl = requestUrl
                )
                403 -> NetworkForbiddenException(
                    error = createErrorFromMessage("Forbidden: You don't have permission"),
                    requestUrl = requestUrl
                )
                404 -> NetworkResourceNotFoundException(
                    error = createErrorFromMessage("Resource not found"),
                    requestUrl = requestUrl
                )
                408 -> RequestTimeoutException(
                    error = createErrorFromMessage("Request timeout"),
                    requestUrl = requestUrl
                )
                429 -> NetworkException(
                    error = createErrorFromMessage("Too many requests: Rate limit exceeded"),
                    message = "HTTP 429: Too many requests",
                    requestUrl = requestUrl
                )
                in 400..499 -> UnknownException(
                    error = createErrorFromMessage("Client error: HTTP $statusCode"),
                    message = "HTTP $statusCode: ${this.message ?: "Client error"}",
                    requestUrl = requestUrl
                )
                500 -> NetworkServerException(
                    error = createErrorFromMessage("Internal server error"),
                    requestUrl = requestUrl
                )
                else -> NetworkException(
                    error = createErrorFromMessage("HTTP $statusCode: ${this.message}"),
                    message = "HTTP $statusCode: ${this.message ?: "Server error"}",
                    requestUrl = requestUrl
                )
            }
        }
        else -> UnknownException(
            error = createErrorFromMessage(this.message ?: "Unknown error"),
            message = this.message ?: "Unknown error occurred",
            requestUrl = requestUrl
        )
    }
}

/**
 * Helper function to create BaseErrorResponseDomainEntity from a message
 *
 * @param message Error message
 * @return BaseErrorResponseDomainEntity with the message
 */
fun createErrorFromMessage(message: String?): BaseErrorResponseDomainEntity {
    return BaseErrorResponseDomainEntity(
        statusCode = 0,
        errorMsg = message ?: "Unknown error"
    )
}

/**
 * Extension function to convert GraphQL errors to BaseErrorResponseDomainEntity
 *
 * GraphQL errors are returned in the response's `errors` field.
 * This function extracts the error information and creates a domain error entity.
 *
 * @param code Optional error code from extensions
 * @param message Error message
 * @param extensions Additional error metadata
 * @return BaseErrorResponseDomainEntity
 */
fun createGraphQLError(
    code: String?,
    message: String,
    extensions: Map<String, Any?>?
): BaseErrorResponseDomainEntity {
    return BaseErrorResponseDomainEntity(
        statusCode = code?.toIntOrNull() ?: 0,
        errorMsg = message
    )
}