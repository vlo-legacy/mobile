package com.f19.domain.repository

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class ContactData(
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val profileImageUri: String? = null
)

class ContactRepository @Inject constructor(
    private val context: Context
) {
    
    suspend fun saveContact(contactData: ContactData): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            
            // Tạo raw contact mới
            val rawContactValues = ContentValues().apply {
                put(ContactsContract.RawContacts.ACCOUNT_TYPE, "com.google")
                put(ContactsContract.RawContacts.ACCOUNT_NAME, "Google")
            }
            
            val rawContactUri = contentResolver.insert(ContactsContract.RawContacts.CONTENT_URI, rawContactValues)
            val rawContactId = rawContactUri?.lastPathSegment?.toLongOrNull()
            
            if (rawContactId == null) {
                return@withContext Result.failure(Exception("Không thể tạo raw contact"))
            }
            
            // Thêm tên
            val nameValues = ContentValues().apply {
                put(ContactsContract.Data.RAW_CONTACT_ID, rawContactId)
                put(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE)
                put(ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME, contactData.firstName)
                put(ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME, contactData.lastName)
            }
            contentResolver.insert(ContactsContract.Data.CONTENT_URI, nameValues)
            
            // Thêm số điện thoại
            val phoneValues = ContentValues().apply {
                put(ContactsContract.Data.RAW_CONTACT_ID, rawContactId)
                put(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE)
                put(ContactsContract.CommonDataKinds.Phone.NUMBER, contactData.phoneNumber)
                put(ContactsContract.CommonDataKinds.Phone.TYPE, ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE)
            }
            contentResolver.insert(ContactsContract.Data.CONTENT_URI, phoneValues)
            
            // Thêm ảnh đại diện nếu có
            contactData.profileImageUri?.let { imageUri ->
                try {
                    val photoValues = ContentValues().apply {
                        put(ContactsContract.Data.RAW_CONTACT_ID, rawContactId)
                        put(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Photo.CONTENT_ITEM_TYPE)
                        put(ContactsContract.CommonDataKinds.Photo.PHOTO_URI, imageUri)
                    }
                    contentResolver.insert(ContactsContract.Data.CONTENT_URI, photoValues)
                } catch (e: Exception) {
                    // Log error nhưng không fail toàn bộ operation
                    e.printStackTrace()
                }
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun checkContactExists(phoneNumber: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            val uri = Uri.withAppendedPath(
                ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                Uri.encode(phoneNumber)
            )
            
            val projection = arrayOf(ContactsContract.PhoneLookup._ID)
            val cursor = contentResolver.query(uri, projection, null, null, null)
            
            cursor?.use {
                return@withContext it.count > 0
            }
            
            false
        } catch (e: Exception) {
            false
        }
    }
}
