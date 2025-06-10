package com.f19.local.repository

import android.app.Application
import android.provider.CallLog
import android.net.Uri
import android.provider.ContactsContract
import android.telephony.PhoneNumberUtils
import com.f19.local.model.CallLogEntry
import com.f19.local.model.CallType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.random.Random

class CallLogRepository(private val app: Application) {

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
            CallLog.Calls.CACHED_PHOTO_URI
        )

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

            while (c.moveToNext()) {
                val id       = c.getString(idxId)
                val number   = c.getString(idxNum) ?: ""
                val typeInt  = c.getInt(idxType)
                val dateMs   = c.getLong(idxDate)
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
                    else                        -> CallType.MISSED
                }

                // Random data
                val isVloAccRandom = Random.nextInt(0, 10) < 3  // ~30% true
                val isFraudRandom  = Random.nextInt(0, 10) < 1  // ~10% true
                val hasRandomPhoto = Random.nextInt(0, 10) < 3  // ~10% true

                // Chuyển timestamp thành chuỗi “x phút trước”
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

}
