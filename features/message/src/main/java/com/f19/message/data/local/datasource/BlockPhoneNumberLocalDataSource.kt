package com.f19.message.data.local.datasource

import android.content.ContentValues
import android.content.Context
import android.provider.BlockedNumberContract
import android.provider.Telephony
import com.f19.model.common.Resource
import com.f19.model.common.UnknownException
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class BlockPhoneNumberLocalDataSource @Inject constructor(@ApplicationContext private val context: Context) {
    suspend fun getBlockedPhoneNumbers(): Set<String> = withContext(Dispatchers.IO) {
        try {
            val blockedNumbers = mutableSetOf<String>()
            val projection = arrayOf(BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER)

            context.contentResolver.query(
                BlockedNumberContract.BlockedNumbers.CONTENT_URI,
                projection,
                null,
                null,
                null
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    val number = cursor.getString(0)
                    if (number != null) {
                        blockedNumbers.add(number)
                    }
                }
            }
            blockedNumbers
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emptySet()
        }
    }

    suspend fun blockNumber(phoneNumber: String): Resource<Unit> = withContext(Dispatchers.IO) {
        try {
            val values = ContentValues().apply {
                put(BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER, phoneNumber)
            }
            val uri = context.contentResolver.insert(
                BlockedNumberContract.BlockedNumbers.CONTENT_URI,
                values
            )
            if (uri != null) {
                Resource.success(Unit)
            } else {
                Resource.error(
                    UnknownException(
                        error = null,
                        message = "Failed to block the number",
                        requestUrl = ""
                    )
                )
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Resource.error(
                UnknownException(
                    error = null,
                    message = e.message ?: "Unknown error occurred",
                    requestUrl = ""
                )
            )
        }
    }

    suspend fun unblockNumber(phoneNumber: String): Resource<Unit> = withContext(Dispatchers.IO) {
        try {
            val uri = BlockedNumberContract.BlockedNumbers.CONTENT_URI

            val selection = "${BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER} = ?"
            val selectionArgs = arrayOf(phoneNumber)

            context.contentResolver.delete(uri, selection, selectionArgs)
            Resource.success(Unit)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Resource.error(
                UnknownException(
                    error = null,
                    message = e.message ?: "Unknown error occurred",
                    requestUrl = ""
                )
            )
        }
    }

    suspend fun unblockListNumber(phoneNumbers: Set<String>): Resource<Unit> = withContext(Dispatchers.IO) {
        try {
            val uri = BlockedNumberContract.BlockedNumbers.CONTENT_URI
            val inClause = phoneNumbers.joinToString(",") { "?" }
            val selection = "${BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER} IN ($inClause)"
            val selectionArgs = phoneNumbers.toTypedArray()

            context.contentResolver.delete(uri, selection, selectionArgs)
            Resource.success(Unit)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Resource.error(
                UnknownException(
                    error = null,
                    message = e.message ?: "Unknown error occurred",
                    requestUrl = ""
                )
            )
        }
    }

    suspend fun isNumberBlocked(phoneNumber: String): Resource<Boolean> = withContext(Dispatchers.IO) {
        try {
            val isBlocked = BlockedNumberContract.isBlocked(context, phoneNumber)
            Resource.success(isBlocked)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Resource.error(
                UnknownException(
                    error = null,
                    message = e.message ?: "Unknown error occurred",
                    requestUrl = ""
                )
            )
        }
    }

    suspend fun blockListNumber(phoneNumbers: Set<String>): Resource<Unit> = withContext(Dispatchers.IO) {
        try {
            if (phoneNumbers.isEmpty()) {
                return@withContext Resource.success(Unit)
            }

            val valuesArray = phoneNumbers.map { phoneNumber ->
                ContentValues().apply {
                    put(BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER, phoneNumber)
                }
            }.toTypedArray()

            val insertedCount = context.contentResolver.bulkInsert(
                BlockedNumberContract.BlockedNumbers.CONTENT_URI,
                valuesArray
            )

            if (insertedCount == phoneNumbers.size) {
                Resource.success(Unit)
            } else {
                Resource.error(
                    UnknownException(
                        error = null,
                        message = "Successfully blocked $insertedCount out of ${phoneNumbers.size} numbers",
                        requestUrl = ""
                    )
                )
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Resource.error(
                UnknownException(
                    error = null,
                    message = e.message ?: "Unknown error occurred while bulk blocking numbers",
                    requestUrl = ""
                )
            )
        }
    }
}