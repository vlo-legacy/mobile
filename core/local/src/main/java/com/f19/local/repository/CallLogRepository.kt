package com.f19.local.repository

import android.app.Application
import android.content.Context
import android.provider.CallLog
import android.net.Uri
import android.provider.CallLog.Calls
import android.provider.ContactsContract
import android.telecom.PhoneAccount
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.telephony.PhoneNumberUtils
import android.annotation.SuppressLint

import com.f19.local.model.CallLogEntry
import com.f19.local.model.CallType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.random.Random

// Data class tương tự SIMAccount trong service/call
data class SIMAccount(
    val id: Int,
    val handle: PhoneAccountHandle,
    val label: String,
    val phoneNumber: String,
    val color: Int,
)

class CallLogRepository(private val app: Application) {

    /**
     * Lấy danh sách SIM accounts có sẵn, tương tự logic trong RecentsHelper
     */
    @SuppressLint("MissingPermission")
    private fun getAvailableSIMCardLabels(): List<SIMAccount> {
        val simAccounts = mutableListOf<SIMAccount>()
        try {
            val telecomManager = app.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
            telecomManager.callCapablePhoneAccounts.forEachIndexed { index, account ->
                val phoneAccount = telecomManager.getPhoneAccount(account)
                var label = phoneAccount.label.toString()
                var address = phoneAccount.address.toString()
                if (address.startsWith("tel:") && address.substringAfter("tel:").isNotEmpty()) {
                    address = Uri.decode(address.substringAfter("tel:"))
                    label += " ($address)"
                }

                simAccounts.add(
                    SIMAccount(
                        id = index + 1,
                        handle = phoneAccount.accountHandle,
                        label = label,
                        phoneNumber = address.substringAfter("tel:"),
                        color = phoneAccount.highlightColor
                    )
                )
            }
        } catch (ignored: Exception) {
            // Ignore exceptions
        }

        return simAccounts
    }

    /**
     * Lấy tất cả cuộc gọi, sắp xếp theo ngày giảm dần,
     * ánh xạ thành List<CallLogEntry> để UI render.
     * Đồng thời random dữ liệu cho isVloAcc, isFraud và ngẫu nhiên dùng photoUri hoặc ảnh thật.
     */
    suspend fun getCallLogs(): List<CallLogEntry> = withContext(Dispatchers.IO) {
        val resolver = app.contentResolver
        val projection = arrayOf(
            CallLog.Calls._ID,
            CallLog.Calls.NUMBER,
            CallLog.Calls.TYPE,
            CallLog.Calls.DATE,
            CallLog.Calls.CACHED_NAME,
            CallLog.Calls.CACHED_PHOTO_URI,
            CallLog.Calls.DURATION,
            CallLog.Calls.PHONE_ACCOUNT_ID
        )

        // Tạo map từ phone account ID đến SIM account, tương tự RecentsHelper
        val accountIdToSimAccountMap = HashMap<String, SIMAccount>()
        getAvailableSIMCardLabels().forEach {
            accountIdToSimAccountMap[it.handle.id] = it
        }

        val cursor = resolver.query(
            CallLog.Calls.CONTENT_URI,
            projection,
            null, null,
            "${CallLog.Calls.DATE} DESC"
        )

        val result = mutableListOf<CallLogEntry>()
        cursor?.use { c ->
            val idxId    = c.getColumnIndexOrThrow(CallLog.Calls._ID)
            val idxNum   = c.getColumnIndexOrThrow(CallLog.Calls.NUMBER)
            val idxType  = c.getColumnIndexOrThrow(CallLog.Calls.TYPE)
            val idxDate  = c.getColumnIndexOrThrow(CallLog.Calls.DATE)
            val idxName  = c.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME)
            val idxPhoto = c.getColumnIndexOrThrow(CallLog.Calls.CACHED_PHOTO_URI)
            val idxDuration = c.getColumnIndexOrThrow(CallLog.Calls.DURATION)
            val idxPhoneAccountId = c.getColumnIndexOrThrow(CallLog.Calls.PHONE_ACCOUNT_ID)

            while (c.moveToNext()) {
                val id       = c.getString(idxId)
                val number   = c.getString(idxNum) ?: ""
                val typeInt  = c.getInt(idxType)
                val dateMs   = c.getLong(idxDate)
                val duration = c.getInt(idxDuration)
                val phoneAccountId = c.getString(idxPhoneAccountId)
                // Nếu cached name null hoặc trống, tra thông tin từ Contacts
                val rawName  = c.getString(idxName)
                val name     = if (!rawName.isNullOrBlank()) rawName else lookupContactName(resolver, number)
                // Ảnh nguyên bản
                val rawPhoto = c.getString(idxPhoto)

                val type = when (typeInt) {
                    CallLog.Calls.OUTGOING_TYPE -> CallType.OUTGOING
                    CallLog.Calls.INCOMING_TYPE -> CallType.INCOMING
                    CallLog.Calls.MISSED_TYPE   -> CallType.MISSED
                    CallLog.Calls.BLOCKED_TYPE  -> CallType.BLOCKED
                    5 -> CallType.REJECTED  // Giá trị 5 thường là REJECTED_TYPE
                    else                        -> CallType.MISSED
                }

                // Xác định SIM slot từ phone account ID, tương tự RecentsHelper
                val simAccount = accountIdToSimAccountMap[phoneAccountId]
                val simSlot = simAccount?.id ?: 1 // Mặc định là SIM 1 nếu không tìm thấy

                // Random data
                val isVloAccRandom = Random.nextInt(0, 10) < 3  // ~30% true
                val isFraudRandom  = Random.nextInt(0, 10) < 1  // ~10% true
                val hasRandomPhoto = Random.nextInt(0, 10) < 3  // ~10% true

                // Chuyển timestamp thành chuỗi "x phút trước"
                val timeText = android.text.format.DateUtils.getRelativeTimeSpanString(
                    dateMs,
                    System.currentTimeMillis(),
                    android.text.format.DateUtils.MINUTE_IN_MILLIS
                ).toString()

                result += CallLogEntry(
                    id         = id,
                    name       = name,
                    number     = number,
                    type       = type,
                    count      = 1,
                    time       = timeText,
                    timestamp  = dateMs,
                    duration   = duration,
                    simSlot    = simSlot,
                    isVloAcc   = isVloAccRandom,
                    isFraud    = isFraudRandom,
                    isFavorite = false,
                    isBlocked  = (type == CallType.BLOCKED),
                    photoUri   = if (hasRandomPhoto) {
                        "https://random-image-pepebigotes.vercel.app/api/random-image"
                    } else {
                        rawPhoto
                    }
                )
            }
        }
        result
    }

    /**
     * Lấy lịch sử cuộc gọi theo số điện thoại cụ thể, sử dụng logic tương tự RecentsHelper
     */
    suspend fun getCallLogsByPhoneNumber(phoneNumber: String, limit: Int = 3): List<CallLogEntry> = withContext(Dispatchers.IO) {
        val result = mutableListOf<CallLogEntry>()
        
        val resolver = app.contentResolver
        val projection = arrayOf(
            CallLog.Calls._ID,
            CallLog.Calls.NUMBER,
            CallLog.Calls.TYPE,
            CallLog.Calls.DATE,
            CallLog.Calls.CACHED_NAME,
            CallLog.Calls.CACHED_PHOTO_URI,
            CallLog.Calls.DURATION,
            "subscription_id",
            CallLog.Calls.PHONE_ACCOUNT_ID
        )

        // Tạo map từ phone account ID đến SIM account, tương tự RecentsHelper
        val accountIdToSimAccountMap = HashMap<String, SIMAccount>()
        getAvailableSIMCardLabels().forEach {
            accountIdToSimAccountMap[it.handle.id] = it
        }

        // Tìm kiếm theo số điện thoại (có thể có các format khác nhau)
        val selection = "${CallLog.Calls.NUMBER} LIKE ? OR ${CallLog.Calls.NUMBER} LIKE ? OR ${CallLog.Calls.NUMBER} LIKE ?"
        val searchPatterns = arrayOf(
            "%$phoneNumber%",
            "%${phoneNumber.takeLast(9)}%", // Lấy 9 số cuối
            "%${phoneNumber.takeLast(10)}%" // Lấy 10 số cuối
        )

        val cursor = resolver.query(
            CallLog.Calls.CONTENT_URI,
            projection,
            selection,
            searchPatterns,
            "${CallLog.Calls.DATE} DESC"
        )

        cursor?.use { c ->
            val idxId    = c.getColumnIndexOrThrow(CallLog.Calls._ID)
            val idxNum   = c.getColumnIndexOrThrow(CallLog.Calls.NUMBER)
            val idxType  = c.getColumnIndexOrThrow(CallLog.Calls.TYPE)
            val idxDate  = c.getColumnIndexOrThrow(CallLog.Calls.DATE)
            val idxName  = c.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME)
            val idxPhoto = c.getColumnIndexOrThrow(CallLog.Calls.CACHED_PHOTO_URI)
            val idxDuration = c.getColumnIndexOrThrow(CallLog.Calls.DURATION)
            val idxSubscriptionId = c.getColumnIndex("subscription_id")
            val idxPhoneAccountId = c.getColumnIndex(CallLog.Calls.PHONE_ACCOUNT_ID)

            var count = 0
            while (c.moveToNext() && count < limit) {
                val id       = c.getString(idxId)
                val number   = c.getString(idxNum) ?: ""
                val typeInt  = c.getInt(idxType)
                val dateMs   = c.getLong(idxDate)
                val duration = c.getInt(idxDuration)
                val rawName  = c.getString(idxName)

                val subscriptionId = if (idxSubscriptionId != -1) c.getInt(idxSubscriptionId) else null
                val phoneAccountId = if (idxPhoneAccountId != -1) c.getString(idxPhoneAccountId) else null
                
                // Logic tương tự RecentsHelper để lấy tên
                var name = if (!rawName.isNullOrEmpty() && rawName != "-1") {
                    rawName
                } else {
                    number
                }
                
                // Nếu name == number, tìm trong contacts
                if (name == number && number.isNotEmpty()) {
                    name = lookupContactName(resolver, number)
                }
                
                if (name.isEmpty() || name == "-1") {
                    name = "UK"
                }
                
                val rawPhoto = c.getString(idxPhoto)
                var photoUri = rawPhoto ?: ""
                
                // Tìm photo trong contacts nếu không có
                if (photoUri.isEmpty() && number.isNotEmpty()) {
                    photoUri = lookupContactPhoto(resolver, number)
                }

                val type = when (typeInt) {
                    CallLog.Calls.OUTGOING_TYPE -> CallType.OUTGOING
                    CallLog.Calls.INCOMING_TYPE -> CallType.INCOMING
                    CallLog.Calls.MISSED_TYPE   -> CallType.MISSED
                    CallLog.Calls.BLOCKED_TYPE  -> CallType.BLOCKED
                    5 -> CallType.REJECTED  // Giá trị 5 thường là REJECTED_TYPE
                    else                        -> CallType.MISSED
                }

                // Xác định SIM slot từ phone account ID, tương tự RecentsHelper
                val simAccount = accountIdToSimAccountMap[phoneAccountId]
                val simSlot = simAccount?.id ?: 1 // Mặc định là SIM 1 nếu không tìm thấy
                
                // Random data
                val isVloAccRandom = Random.nextInt(0, 10) < 3
                val isFraudRandom  = Random.nextInt(0, 10) < 1
                val hasRandomPhoto = Random.nextInt(0, 10) < 3

                val timeText = android.text.format.DateUtils.getRelativeTimeSpanString(
                    dateMs,
                    System.currentTimeMillis(),
                    android.text.format.DateUtils.MINUTE_IN_MILLIS
                ).toString()

                result.add(
                    CallLogEntry(
                        id         = id,
                        name       = name,
                        number     = number,
                        type       = type,
                        count      = 1,
                        time       = timeText,
                        timestamp  = dateMs,
                        duration   = duration,
                        simSlot    = simSlot,
                        isVloAcc   = isVloAccRandom,
                        isFraud    = isFraudRandom,
                        isFavorite = false,
                        isBlocked  = (type == CallType.BLOCKED),
                        photoUri   = if (hasRandomPhoto) {
                            "https://random-image-pepebigotes.vercel.app/api/random-image"
                        } else {
                            photoUri
                        }
                    )
                )
                count++
            }
        }
        
        result
    }

    /**
     * Lấy lịch sử cuộc gọi theo số điện thoại cụ thể, sắp xếp theo ngày giảm dần
     */
    suspend fun getCallLogsByPhoneNumberLegacy(phoneNumber: String, limit: Int = 3): List<CallLogEntry> = withContext(Dispatchers.IO) {
        val resolver = app.contentResolver
        val projection = arrayOf(
            CallLog.Calls._ID,
            CallLog.Calls.NUMBER,
            CallLog.Calls.TYPE,
            CallLog.Calls.DATE,
            CallLog.Calls.CACHED_NAME,
            CallLog.Calls.CACHED_PHOTO_URI,
            CallLog.Calls.DURATION,
            "subscription_id",
            CallLog.Calls.PHONE_ACCOUNT_ID
        )

        // Tạo map từ phone account ID đến SIM account, tương tự RecentsHelper
        val accountIdToSimAccountMap = HashMap<String, SIMAccount>()
        getAvailableSIMCardLabels().forEach {
            accountIdToSimAccountMap[it.handle.id] = it
        }

        // Tìm kiếm theo số điện thoại (có thể có các format khác nhau)
        val selection = "${CallLog.Calls.NUMBER} LIKE ? OR ${CallLog.Calls.NUMBER} LIKE ? OR ${CallLog.Calls.NUMBER} LIKE ?"
        val searchPatterns = arrayOf(
            "%$phoneNumber%",
            "%${phoneNumber.takeLast(9)}%", // Lấy 9 số cuối
            "%${phoneNumber.takeLast(10)}%" // Lấy 10 số cuối
        )

        val cursor = resolver.query(
            CallLog.Calls.CONTENT_URI,
            projection,
            selection,
            searchPatterns,
            "${CallLog.Calls.DATE} DESC LIMIT $limit"
        )

        val result = mutableListOf<CallLogEntry>()
        cursor?.use { c ->
            val idxId    = c.getColumnIndexOrThrow(CallLog.Calls._ID)
            val idxNum   = c.getColumnIndexOrThrow(CallLog.Calls.NUMBER)
            val idxType  = c.getColumnIndexOrThrow(CallLog.Calls.TYPE)
            val idxDate  = c.getColumnIndexOrThrow(CallLog.Calls.DATE)
            val idxName  = c.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME)
            val idxPhoto = c.getColumnIndexOrThrow(CallLog.Calls.CACHED_PHOTO_URI)
            val idxDuration = c.getColumnIndexOrThrow(CallLog.Calls.DURATION)
            val idxSubscriptionId = c.getColumnIndex("subscription_id")
            val idxPhoneAccountId = c.getColumnIndex(CallLog.Calls.PHONE_ACCOUNT_ID)

            while (c.moveToNext()) {
                val id       = c.getString(idxId)
                val number   = c.getString(idxNum) ?: ""
                val typeInt  = c.getInt(idxType)
                val dateMs   = c.getLong(idxDate)
                val duration = c.getInt(idxDuration)
                val rawName  = c.getString(idxName)
                val name     = if (!rawName.isNullOrBlank()) rawName else lookupContactName(resolver, number)
                val rawPhoto = c.getString(idxPhoto)

                val subscriptionId = if (idxSubscriptionId != -1) c.getInt(idxSubscriptionId) else null
                val phoneAccountId = if (idxPhoneAccountId != -1) c.getString(idxPhoneAccountId) else null

                val type = when (typeInt) {
                    CallLog.Calls.OUTGOING_TYPE -> CallType.OUTGOING
                    CallLog.Calls.INCOMING_TYPE -> CallType.INCOMING
                    CallLog.Calls.MISSED_TYPE   -> CallType.MISSED
                    CallLog.Calls.BLOCKED_TYPE  -> CallType.BLOCKED
                    5 -> CallType.REJECTED  // Giá trị 5 thường là REJECTED_TYPE
                    else                        -> CallType.MISSED
                }

                // Xác định SIM slot từ phone account ID, tương tự RecentsHelper
                val simAccount = accountIdToSimAccountMap[phoneAccountId]
                val simSlot = simAccount?.id ?: 1 // Mặc định là SIM 1 nếu không tìm thấy

                // Random data
                val isVloAccRandom = Random.nextInt(0, 10) < 3
                val isFraudRandom  = Random.nextInt(0, 10) < 1
                val hasRandomPhoto = Random.nextInt(0, 10) < 3

                val timeText = android.text.format.DateUtils.getRelativeTimeSpanString(
                    dateMs,
                    System.currentTimeMillis(),
                    android.text.format.DateUtils.MINUTE_IN_MILLIS
                ).toString()

                result += CallLogEntry(
                    id         = id,
                    name       = name,
                    number     = number,
                    type       = type,
                    count      = 1,
                    time       = timeText,
                    timestamp  = dateMs,
                    duration   = duration,
                    simSlot    = simSlot,
                    isVloAcc   = isVloAccRandom,
                    isFraud    = isFraudRandom,
                    isFavorite = false,
                    isBlocked  = (type == CallType.BLOCKED),
                    photoUri   = if (hasRandomPhoto) {
                        "https://random-image-pepebigotes.vercel.app/api/random-image"
                    } else {
                        rawPhoto
                    }
                )
            }
        }
        result
    }

    fun getSimSlotBySubId(context: Context, subId: Int): Int? {
        return try {
            val subscriptionManager = context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE)
                    as android.telephony.SubscriptionManager
            subscriptionManager.activeSubscriptionInfoList?.find {
                it.subscriptionId == subId
            }?.simSlotIndex
        } catch (e: Exception) {
            null
        }
    }


    private fun lookupContactName(resolver: android.content.ContentResolver, rawNumber: String): String {
        // Chuẩn hóa số (bỏ ký tự đặc biệt)
        val normalized = PhoneNumberUtils.normalizeNumber(rawNumber)

        // URI đến bảng Phone
        val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI

        // SELECT DISPLAY_NAME WHERE NORMALIZED_NUMBER = ? OR NUMBER LIKE ?
        val projection = arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
        val selection = buildString {
            append("${ContactsContract.CommonDataKinds.Phone.NORMALIZED_NUMBER} = ?")
            append(" OR ${ContactsContract.CommonDataKinds.Phone.NUMBER} LIKE ?")
        }
        // Với điều kiện LIKE để match các trường hợp +84 vs 0…
        val args = arrayOf(normalized, "%${normalized.takeLast(9)}")

        resolver.query(uri, projection, selection, args, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                return cursor.getString(0)  // DISPLAY_NAME
            }
        }
        return "UK"
    }



    private fun lookupContactPhoto(resolver: android.content.ContentResolver, rawNumber: String): String {
        // Chuẩn hóa số (bỏ ký tự đặc biệt)
        val normalized = PhoneNumberUtils.normalizeNumber(rawNumber)

        // URI đến bảng Phone
        val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI

        // SELECT PHOTO_URI WHERE NORMALIZED_NUMBER = ? OR NUMBER LIKE ?
        val projection = arrayOf(ContactsContract.CommonDataKinds.Phone.PHOTO_URI)
        val selection = buildString {
            append("${ContactsContract.CommonDataKinds.Phone.NORMALIZED_NUMBER} = ?")
            append(" OR ${ContactsContract.CommonDataKinds.Phone.NUMBER} LIKE ?")
        }
        // Với điều kiện LIKE để match các trường hợp +84 vs 0…
        val args = arrayOf(normalized, "%${normalized.takeLast(9)}")

        resolver.query(uri, projection, selection, args, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                return cursor.getString(0) ?: ""  // PHOTO_URI
            }
        }
        return ""
    }

    /**
     * Xác định SIM slot từ call ID (fallback method)
     */
    private fun getSimSlotFromCallId(callId: String): Int {
        return when {
            callId.contains("1") -> 1
            callId.contains("2") -> 2
            else -> Random.nextInt(1, 3) // Random 1 hoặc 2
        }
    }
}
