package com.f19.call.helpers

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.provider.CallLog.Calls
import android.telephony.PhoneNumberUtils
import com.f19.call.extensions.getAvailableSIMCardLabels
import com.f19.call.extensions.getBlockedNumbers
import com.f19.call.extensions.getIntValue
import com.f19.call.extensions.getLongValue
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.extensions.getPhoneNumberTypeText
import com.f19.call.extensions.getStringValue
import com.f19.call.extensions.getStringValueOrNull
import com.f19.call.extensions.hasPermission
import com.f19.call.extensions.isNumberBlocked
import com.f19.call.extensions.normalizePhoneNumber
import com.f19.call.model.RecentCall
import com.f19.call.model.SIMAccount
import com.f19.call.model.contacts.Contact
import kotlin.collections.addAll

class RecentsHelper(private val context: Context) {
    companion object {
        private const val COMPARABLE_PHONE_NUMBER_LENGTH = 9
        const val QUERY_LIMIT = 100
    }

    private val contentUri = Calls.CONTENT_URI
    private var queryLimit = QUERY_LIMIT

    fun getRecentCalls(
        previousRecents: List<RecentCall> = ArrayList(),
        queryLimit: Int = QUERY_LIMIT,
        callback: (List<RecentCall>) -> Unit,
    ) {
        val privateCursor =
            context.getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = true)
        if (!context.hasPermission(PERMISSION_READ_CALL_LOG)) {
            callback(ArrayList())
            return
        }

        ContactsHelper(context).getContacts(
            getAll = true,
            showOnlyContactsWithNumbers = true
        ) { contacts ->
            ensureBackgroundThread {
                val privateContacts = MyContactsContentProvider.getContacts(context, privateCursor)
                if (privateContacts.isNotEmpty()) {
                    contacts.addAll(privateContacts)
                }

                this.queryLimit = queryLimit
                val recentCalls = if (previousRecents.isNotEmpty()) {
                    val previousRecentCalls = previousRecents.flatMap {
                        it.groupedCalls ?: listOf(it)
                    }

                    val newerRecents = getRecents(
                        contacts = contacts,
                        selection = "${Calls.DATE} > ?",
                        selectionParams = arrayOf("${previousRecentCalls.first().startTS}")
                    )

                    val olderRecents = getRecents(
                        contacts = contacts,
                        selection = "${Calls.DATE} < ?",
                        selectionParams = arrayOf("${previousRecentCalls.last().startTS}")
                    )

                    newerRecents + previousRecentCalls + olderRecents
                } else {
                    getRecents(contacts)
                }

                callback(recentCalls)
            }
        }
    }

    fun getGroupedRecentCalls(
        previousRecents: List<RecentCall> = ArrayList(),
        queryLimit: Int = QUERY_LIMIT,
        callback: (List<RecentCall>) -> Unit,
    ) {
        getRecentCalls(previousRecents, queryLimit) { recentCalls ->
            callback(
                groupCallsByDay(calls = recentCalls)
            )
        }
    }

    private fun shouldGroupCalls(callA: RecentCall, callB: RecentCall): Boolean {
        if (
            callA.simID != callB.simID
            || (callA.name != callB.name && callA.name != callA.phoneNumber && callB.name != callB.phoneNumber)
            || callA.getDayCode() != callB.getDayCode()
        ) {
            return false
        }

        @Suppress("DEPRECATION")
        return PhoneNumberUtils.compare(callA.phoneNumber, callB.phoneNumber)
    }

    private fun groupSubsequentCalls(calls: List<RecentCall>): List<RecentCall> {
        val result = mutableListOf<RecentCall>()
        if (calls.isEmpty()) return result

        var currentCall = calls[0]
        for (i in 1 until calls.size) {
            val nextCall = calls[i]
            if (shouldGroupCalls(currentCall, nextCall)) {
                if (currentCall.groupedCalls.isNullOrEmpty()) {
                    currentCall = currentCall.copy(groupedCalls = mutableListOf(currentCall))
                }

                currentCall.groupedCalls?.add(nextCall)
            } else {
                result += currentCall
                currentCall = nextCall
            }
        }

        result.add(currentCall)
        return result
    }

    /**
     * Nhóm tất cả cuộc gọi của cùng một số điện thoại trong cùng một ngày
     * Khác với groupSubsequentCalls chỉ nhóm các cuộc gọi liên tiếp
     */
    fun groupCallsByDay(calls: List<RecentCall>): List<RecentCall> {
        if (calls.isEmpty()) return calls

        android.util.Log.d("RecentsHelper", "Starting groupCallsByDay with ${calls.size} calls")

        // Debug: Log tất cả calls trước khi nhóm
        calls.forEachIndexed { index, call ->
            android.util.Log.d(
                "RecentsHelper",
                "Call $index: ${call.phoneNumber} - ${call.name} - ${call.startTS} - ${call.getDayCode()}"
            )
        }

        // Nhóm theo số điện thoại và ngày
        val groupedByPhoneAndDay = calls.groupBy { call ->
            val dayCode = call.getDayCode()
            // Chuẩn hóa số điện thoại để tránh vấn đề format khác nhau
            val normalizedPhone =
                call.phoneNumber.replace(" ", "").replace("-", "").replace("+84", "0")
            Pair(normalizedPhone, dayCode)
        }

        android.util.Log.d("RecentsHelper", "Grouped into ${groupedByPhoneAndDay.size} groups")

        val result = mutableListOf<RecentCall>()

        for ((key, phoneCalls) in groupedByPhoneAndDay) {
            val (phoneNumber, dayCode) = key

            android.util.Log.d(
                "RecentsHelper",
                "Processing group: $phoneNumber on $dayCode with ${phoneCalls.size} calls"
            )

            if (phoneCalls.size == 1) {
                // Chỉ có 1 cuộc gọi trong ngày, không cần nhóm
                result.add(phoneCalls.first())
                android.util.Log.d("RecentsHelper", "Single call for $phoneNumber on $dayCode")
            } else {
                // Có nhiều cuộc gọi trong ngày, nhóm lại
                // Sắp xếp theo thời gian giảm dần (mới nhất trước)
                val sortedCalls = phoneCalls.sortedByDescending { it.startTS }

                // Debug: Log tất cả calls trong group này
                sortedCalls.forEachIndexed { index, call ->
                    android.util.Log.d(
                        "RecentsHelper",
                        "  Group call $index: ${call.id} - ${call.phoneNumber} - ${call.startTS} - type: ${call.type}"
                    )
                }

                // Lấy cuộc gọi đầu tiên (mới nhất) làm main call
                val mainCall = sortedCalls.first()

                // Tạo grouped calls (tất cả cuộc gọi còn lại)
                val groupedCalls = sortedCalls.drop(1).toMutableList()

                // Tạo RecentCall mới với grouped calls
                val groupedRecentCall = mainCall.copy(
                    groupedCalls = groupedCalls
                )

                result.add(groupedRecentCall)

                android.util.Log.d(
                    "RecentsHelper",
                    "Grouped ${phoneCalls.size} calls for $phoneNumber on $dayCode (main: ${mainCall.id}, grouped: ${groupedCalls.map { it.id }})"
                )
            }
        }

        // Sắp xếp kết quả theo thời gian giảm dần
        val finalResult = result.sortedByDescending { it.startTS }
        android.util.Log.d("RecentsHelper", "Final result: ${finalResult.size} grouped calls")

        return finalResult
    }

    @SuppressLint("NewApi")
    private fun getRecents(
        contacts: List<Contact>,
        selection: String? = null,
        selectionParams: Array<String>? = null,
    ): List<RecentCall> {
        val recentCalls = mutableListOf<RecentCall>()
        var previousStartTS = 0L
        val contactsNumbersMap = HashMap<String, String>()
        val contactPhotosMap = HashMap<String, String>()

        val projection = arrayOf(
            Calls._ID,
            Calls.NUMBER,
            Calls.CACHED_NAME,
            Calls.CACHED_PHOTO_URI,
            Calls.DATE,
            Calls.DURATION,
            Calls.TYPE,
            Calls.PHONE_ACCOUNT_ID
        )

        val accountIdToSimAccountMap = HashMap<String, SIMAccount>()
        context.getAvailableSIMCardLabels().forEach {
            accountIdToSimAccountMap[it.handle.id] = it
        }

        val cursor = if (isNougatPlus()) {
            // https://issuetracker.google.com/issues/175198972?pli=1#comment6
            val limitedUri = contentUri.buildUpon()
                .appendQueryParameter(Calls.LIMIT_PARAM_KEY, queryLimit.toString())
                .build()
            val sortOrder = "${Calls.DATE} DESC"
            context.contentResolver.query(
                limitedUri,
                projection,
                selection,
                selectionParams,
                sortOrder
            )
        } else {
            val sortOrder = "${Calls.DATE} DESC LIMIT $queryLimit"
            context.contentResolver.query(
                contentUri,
                projection,
                selection,
                selectionParams,
                sortOrder
            )
        }

        val contactsWithMultipleNumbers = contacts.filter { it.phoneNumbers.size > 1 }
        val numbersToContactIDMap = HashMap<String, Int>()
        contactsWithMultipleNumbers.forEach { contact ->
            contact.phoneNumbers.forEach { phoneNumber ->
                numbersToContactIDMap[phoneNumber.value] = contact.contactId
                numbersToContactIDMap[phoneNumber.normalizedNumber] = contact.contactId
            }
        }

        cursor?.use {
            if (!cursor.moveToFirst()) {
                return@use
            }

            do {
                val id = cursor.getLongValue(Calls._ID)
                var isUnknownNumber = false
                val number = cursor.getStringValueOrNull(Calls.NUMBER)
                if (number == null || number == "-1") {
                    isUnknownNumber = true
                }

                var name = cursor.getStringValueOrNull(Calls.CACHED_NAME)
                if (name.isNullOrEmpty() || name == "-1") {
                    name = number.orEmpty()
                }

                if (name == number && !isUnknownNumber) {
                    if (contactsNumbersMap.containsKey(number)) {
                        name = contactsNumbersMap[number]!!
                    } else {
                        val normalizedNumber = number.normalizePhoneNumber()
                        if (normalizedNumber!!.length >= COMPARABLE_PHONE_NUMBER_LENGTH) {
                            name = contacts.filter { it.phoneNumbers.isNotEmpty() }
                                .firstOrNull { contact ->
                                    val curNumber = contact.phoneNumbers.first().normalizedNumber
                                    if (curNumber.length >= COMPARABLE_PHONE_NUMBER_LENGTH) {
                                        if (curNumber.substring(curNumber.length - COMPARABLE_PHONE_NUMBER_LENGTH) == normalizedNumber.substring(
                                                normalizedNumber.length - COMPARABLE_PHONE_NUMBER_LENGTH
                                            )
                                        ) {
                                            contactsNumbersMap[number] = contact.getNameToDisplay()
                                            return@firstOrNull true
                                        }
                                    }
                                    false
                                }?.name ?: number
                        }
                    }
                }

                if (name.isEmpty() || name == "-1") {
//                    name = context.getString(R.string.unknown)
                    name = "UK"
                }

                var photoUri = cursor.getStringValue(Calls.CACHED_PHOTO_URI) ?: ""
                var contactId: String? = null
                
                // Luôn tìm contactId từ danh bạ nếu có số điện thoại
                if (!number.isNullOrEmpty()) {
                    val contact = contacts.firstOrNull { it.doesContainPhoneNumber(number) }
                    if (contact != null) {
                        contactId = contact.contactId.toString()
                    }
                }
                
                // Chỉ tìm photoUri từ danh bạ nếu call log không có photo
                if (photoUri.isEmpty() && !number.isNullOrEmpty()) {
                    if (contactPhotosMap.containsKey(number)) {
                        photoUri = contactPhotosMap[number]!!
                    } else {
                        val contact = contacts.firstOrNull { it.doesContainPhoneNumber(number) }
                        if (contact != null) {
                            photoUri = contact.photoUri
                            contactPhotosMap[number] = contact.photoUri
                        }
                    }
                }

                val startTS = cursor.getLongValue(Calls.DATE)
                android.util.Log.d(
                    "RecentsHelper",
                    "Processing call: id=$id, number=$number, startTS=$startTS, previousStartTS=$previousStartTS"
                )

                if (previousStartTS == startTS) {
                    android.util.Log.d(
                        "RecentsHelper",
                        "Skipping call with same startTS: id=$id, number=$number"
                    )
                    continue
                } else {
                    previousStartTS = startTS
                }

                val duration = cursor.getIntValue(Calls.DURATION)
                val type = cursor.getIntValue(Calls.TYPE)
                val accountId = cursor.getStringValue(Calls.PHONE_ACCOUNT_ID)
                val simAccount = accountIdToSimAccountMap[accountId]
                var specificNumber = ""
                var specificType = ""

                val contactIdWithMultipleNumbers = numbersToContactIDMap[number]
                if (contactIdWithMultipleNumbers != null) {
                    val specificPhoneNumber =
                        contacts.firstOrNull { it.contactId == contactIdWithMultipleNumbers }?.phoneNumbers?.firstOrNull { it.value == number }
                    if (specificPhoneNumber != null) {
                        specificNumber = specificPhoneNumber.value
                        specificType = context.getPhoneNumberTypeText(
                            specificPhoneNumber.type,
                            specificPhoneNumber.label
                        )
                    }
                }

                recentCalls.add(
                    RecentCall(
                        id = id,
                        phoneNumber = number.orEmpty(),
                        name = name,
                        photoUri = photoUri,
                        startTS = startTS,
                        duration = duration,
                        type = type,
                        simID = simAccount?.id ?: -1,
                        simColor = simAccount?.color ?: -1,
                        specificNumber = specificNumber,
                        specificType = specificType,
                        isUnknownNumber = isUnknownNumber,
                        contactId = contactId
                    )
                )
            } while (cursor.moveToNext() && recentCalls.size < queryLimit)
        }

        val blockedNumbers = context.getBlockedNumbers()
        android.util.Log.d(
            "RecentsHelper",
            "Total calls before blocking filter: ${recentCalls.size}"
        )

        val filteredCalls =
            recentCalls.filter { !context.isNumberBlocked(it.phoneNumber, blockedNumbers) }
        android.util.Log.d(
            "RecentsHelper",
            "Total calls after blocking filter: ${filteredCalls.size}"
        )

        return filteredCalls
    }

    fun removeRecentCalls(ids: List<Long>, callback: () -> Unit) {
        ensureBackgroundThread {
            ids.chunked(30).forEach { chunk ->
                val selection = "${Calls._ID} IN (${getQuestionMarks(chunk.size)})"
                val selectionArgs = chunk.map { it.toString() }.toTypedArray()
                context.contentResolver.delete(contentUri, selection, selectionArgs)
            }
            callback()
        }
    }

//    @SuppressLint("MissingPermission")
//    fun removeAllRecentCalls(activity: SimpleActivity, callback: () -> Unit) {
//        activity.handlePermission(PERMISSION_WRITE_CALL_LOG) {
//            if (it) {
//                ensureBackgroundThread {
//                    context.contentResolver.delete(contentUri, null, null)
//                    callback()
//                }
//            }
//        }
//    }
//
//    fun restoreRecentCalls(activity: SimpleActivity, objects: List<RecentCall>, callback: () -> Unit) {
//        activity.handlePermission(PERMISSION_WRITE_CALL_LOG) { granted ->
//            if (granted) {
//                ensureBackgroundThread {
//                    val values = objects
//                        .sortedBy { it.startTS }
//                        .map {
//                            ContentValues().apply {
//                                put(Calls.NUMBER, it.phoneNumber)
//                                put(Calls.TYPE, it.type)
//                                put(Calls.DATE, it.startTS)
//                                put(Calls.DURATION, it.duration)
//                                put(Calls.CACHED_NAME, it.name)
//                            }
//                        }.toTypedArray()
//
//                    context.contentResolver.bulkInsert(contentUri, values)
//                    callback()
//                }
//            }
//        }
//    }
}