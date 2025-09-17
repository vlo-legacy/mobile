package com.f19.domain.repository

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.ContactsContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream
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
            contactData.profileImageUri?.let { imageUriString ->
                try {
                    val imageUri = Uri.parse(imageUriString)
                    val photoBytes = uriToByteArray(context, imageUri)
                    
                    if (photoBytes != null) {
                        val photoValues = ContentValues().apply {
                            put(ContactsContract.Data.RAW_CONTACT_ID, rawContactId)
                            put(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Photo.CONTENT_ITEM_TYPE)
                            put(ContactsContract.CommonDataKinds.Photo.PHOTO, photoBytes)
                        }
                        contentResolver.insert(ContactsContract.Data.CONTENT_URI, photoValues)
                    }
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
    
    suspend fun deleteContact(phoneNumber: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            
            // Tìm contact ID dựa trên số điện thoại
            val uri = Uri.withAppendedPath(
                ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                Uri.encode(phoneNumber)
            )
            
            val projection = arrayOf(ContactsContract.PhoneLookup._ID)
            val cursor = contentResolver.query(uri, projection, null, null, null)
            
            cursor?.use {
                if (it.moveToFirst()) {
                    val contactId = it.getLong(0)
                    
                    // Xóa contact
                    val deleteUri = Uri.withAppendedPath(
                        ContactsContract.Contacts.CONTENT_URI,
                        contactId.toString()
                    )
                    
                    val deletedRows = contentResolver.delete(deleteUri, null, null)
                    
                    if (deletedRows > 0) {
                        return@withContext Result.success(Unit)
                    } else {
                        return@withContext Result.failure(Exception("Không thể xóa liên hệ"))
                    }
                } else {
                    return@withContext Result.failure(Exception("Không tìm thấy liên hệ"))
                }
            }
            
            Result.failure(Exception("Không tìm thấy liên hệ"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateContact(phoneNumber: String, contactData: ContactData): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            
            // Tìm contact ID dựa trên số điện thoại
            val uri = Uri.withAppendedPath(
                ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                Uri.encode(phoneNumber)
            )
            
            val projection = arrayOf(ContactsContract.PhoneLookup._ID)
            val cursor = contentResolver.query(uri, projection, null, null, null)
            
            cursor?.use {
                if (it.moveToFirst()) {
                    val contactId = it.getLong(0)
                    
                    // Cập nhật tên
                    val nameValues = ContentValues().apply {
                        put(ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME, contactData.firstName)
                        put(ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME, contactData.lastName)
                    }
                    
                    val nameSelection = "${ContactsContract.Data.RAW_CONTACT_ID} = ? AND ${ContactsContract.Data.MIMETYPE} = ?"
                    val nameSelectionArgs = arrayOf(contactId.toString(), ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE)
                    
                    val updatedNameRows = contentResolver.update(ContactsContract.Data.CONTENT_URI, nameValues, nameSelection, nameSelectionArgs)
                    
                    // Nếu không có tên, thêm mới
                    if (updatedNameRows == 0) {
                        val insertNameValues = ContentValues().apply {
                            put(ContactsContract.Data.RAW_CONTACT_ID, contactId)
                            put(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE)
                            put(ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME, contactData.firstName)
                            put(ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME, contactData.lastName)
                        }
                        contentResolver.insert(ContactsContract.Data.CONTENT_URI, insertNameValues)
                    }
                    
                    // Cập nhật số điện thoại
                    val phoneValues = ContentValues().apply {
                        put(ContactsContract.CommonDataKinds.Phone.NUMBER, contactData.phoneNumber)
                    }
                    
                    val phoneSelection = "${ContactsContract.Data.RAW_CONTACT_ID} = ? AND ${ContactsContract.Data.MIMETYPE} = ?"
                    val phoneSelectionArgs = arrayOf(contactId.toString(), ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE)
                    
                    contentResolver.update(ContactsContract.Data.CONTENT_URI, phoneValues, phoneSelection, phoneSelectionArgs)
                    
                    // Cập nhật ảnh đại diện nếu có
                    contactData.profileImageUri?.let { imageUriString ->
                        try {
                            val imageUri = Uri.parse(imageUriString)
                            val photoBytes = uriToByteArray(context, imageUri)
                            
                            if (photoBytes != null) {
                                val photoValues = ContentValues().apply {
                                    put(ContactsContract.CommonDataKinds.Photo.PHOTO, photoBytes)
                                }
                                
                                val photoSelection = "${ContactsContract.Data.RAW_CONTACT_ID} = ? AND ${ContactsContract.Data.MIMETYPE} = ?"
                                val photoSelectionArgs = arrayOf(contactId.toString(), ContactsContract.CommonDataKinds.Photo.CONTENT_ITEM_TYPE)
                                
                                val updatedPhotoRows = contentResolver.update(ContactsContract.Data.CONTENT_URI, photoValues, photoSelection, photoSelectionArgs)
                                
                                // Nếu không có ảnh, thêm mới
                                if (updatedPhotoRows == 0) {
                                    val insertPhotoValues = ContentValues().apply {
                                        put(ContactsContract.Data.RAW_CONTACT_ID, contactId)
                                        put(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Photo.CONTENT_ITEM_TYPE)
                                        put(ContactsContract.CommonDataKinds.Photo.PHOTO, photoBytes)
                                    }
                                    contentResolver.insert(ContactsContract.Data.CONTENT_URI, insertPhotoValues)
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                    
                    return@withContext Result.success(Unit)
                } else {
                    return@withContext Result.failure(Exception("Không tìm thấy liên hệ"))
                }
            }
            
            Result.failure(Exception("Không tìm thấy liên hệ"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Chuyển đổi URI thành byte array để lưu vào ContactsContract
     */
    private fun uriToByteArray(context: Context, uri: Uri): ByteArray? {
        return try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            inputStream?.use { stream ->
                // Đọc và nén ảnh để tránh OutOfMemoryError
                val bitmap = BitmapFactory.decodeStream(stream)
                bitmap?.let {
                    // Resize ảnh nếu quá lớn (tối đa 512x512 pixels)
                    val resizedBitmap = resizeBitmap(it, 512, 512)
                    
                    // Chuyển đổi thành byte array với chất lượng nén 80%
                    val outputStream = ByteArrayOutputStream()
                    resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
                    val result = outputStream.toByteArray()
                    
                    // Cleanup
                    if (resizedBitmap != it) {
                        resizedBitmap.recycle()
                    }
                    it.recycle()
                    
                    result
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Resize bitmap để tránh OutOfMemoryError và giảm kích thước file
     */
    private fun resizeBitmap(bitmap: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        
        if (width <= maxWidth && height <= maxHeight) {
            return bitmap
        }
        
        val aspectRatio = width.toFloat() / height.toFloat()
        val newWidth: Int
        val newHeight: Int
        
        if (aspectRatio > 1) {
            // Landscape orientation
            newWidth = maxWidth
            newHeight = (maxWidth / aspectRatio).toInt()
        } else {
            // Portrait orientation  
            newHeight = maxHeight
            newWidth = (maxHeight * aspectRatio).toInt()
        }
        
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }
}
