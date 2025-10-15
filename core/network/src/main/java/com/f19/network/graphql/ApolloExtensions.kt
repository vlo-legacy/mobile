package com.f19.network.graphql

import com.apollographql.apollo.ApolloCall
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Operation
import com.apollographql.apollo.exception.ApolloException
import com.f19.model.common.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/**
 * Execute an Apollo query or mutation and wrap the result in a Resource
 *
 * This extension function provides a convenient way to execute GraphQL operations
 * and automatically wrap the response in the existing Resource<T> wrapper used
 * throughout the app.
 *
 * Example usage:
 * ```kotlin
 * val result = apolloClient
 *     .query(GetUserProfileQuery())
 *     .executeAsResource()
 * ```
 *
 * @return Resource<D> wrapping the GraphQL operation result
 *         - Resource.Success if the operation succeeded and data is present
 *         - Resource.Error if the operation failed or returned GraphQL errors
 */
suspend fun <D : Operation.Data> ApolloCall<D>.executeAsResource(): Resource<D> {
    return try {
        val response = execute()
        response.toResource()
    } catch (e: ApolloException) {
        Resource.error(e.toCustomException())
    } catch (e: Exception) {
        Resource.error(
            com.f19.model.common.UnknownException(
                error = createErrorFromMessage(e.message ?: "Unknown error"),
                message = e.message ?: "Unknown error occurred",
                requestUrl = "GraphQL"
            )
        )
    }
}

/**
 * Convert an ApolloResponse to a Resource
 *
 * Handles three scenarios:
 * 1. GraphQL errors present -> Resource.Error with NetworkException
 * 2. Data present and no errors -> Resource.Success
 * 3. No data and no errors -> Resource.Error with UnknownException
 *
 * Note: GraphQL can return partial data with errors. In this case,
 * we prioritize the error over the partial data.
 *
 * @return Resource<D> representing the response state
 */
fun <D : Operation.Data> ApolloResponse<D>.toResource(): Resource<D> {
    return when {
        // Check for GraphQL errors first
        hasErrors() -> {
            val firstError = errors?.firstOrNull()
            val errorEntity = createGraphQLError(
                code = firstError?.extensions?.get("code")?.toString(),
                message = firstError?.message ?: "GraphQL operation failed",
                extensions = firstError?.extensions
            )
            Resource.error(
                com.f19.model.common.NetworkException(
                    error = errorEntity,
                    message = errorEntity.errorMsg,
                    requestUrl = "GraphQL"
                )
            )
        }
        // If no errors and data is present, return success
        data != null -> Resource.success(data!!)
        // If no errors and no data, something is wrong
        else -> Resource.error(
            com.f19.model.common.UnknownException(
                error = createErrorFromMessage("No data received"),
                message = "No data received from server",
                requestUrl = "GraphQL"
            )
        )
    }
}

/**
 * Convert an Apollo Flow to a Resource Flow
 *
 * This is useful for subscriptions or when watching queries with normalized cache.
 * Maps each ApolloResponse in the flow to a Resource and handles exceptions.
 *
 * Example usage:
 * ```kotlin
 * apolloClient
 *     .query(GetUserProfileQuery())
 *     .toFlow()
 *     .toResourceFlow()
 *     .collect { resource ->
 *         // Handle resource updates
 *     }
 * ```
 *
 * @return Flow<Resource<D>> that emits Resource-wrapped responses
 */
fun <D : Operation.Data> Flow<ApolloResponse<D>>.toResourceFlow(): Flow<Resource<D>> {
    return this
        .map { response -> response.toResource() }
        .catch { error ->
            val exception = if (error is ApolloException) {
                error.toCustomException()
            } else {
                com.f19.model.common.UnknownException(
                    error = createErrorFromMessage(error.message ?: "Unknown error"),
                    message = error.message ?: "Unknown error in flow",
                    requestUrl = "GraphQL"
                )
            }
            emit(Resource.error(exception))
        }
}