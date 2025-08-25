package com.f19.call.helpers

import android.content.Context
import android.graphics.Bitmap
import android.provider.MediaStore
import android.util.Base64
import android.util.Size
import androidx.core.net.toUri
import java.io.ByteArrayOutputStream

object ImageHelper {

    fun getBitmap(photoUri: String,context: Context,): Bitmap? {
        var bitmap: Bitmap? = null
        if (photoUri.isNotEmpty() == true) {
            val photoUri = photoUri.toUri()
            try {
                val contentResolver = context.contentResolver
                bitmap = if (isQPlus()) {
                    val tmbSize = 40
                    contentResolver.loadThumbnail(photoUri, Size(tmbSize, tmbSize), null)
                } else {
                    MediaStore.Images.Media.getBitmap(contentResolver, photoUri)
                }
            } catch (ignored: Exception) {
                return null
            }
        }
        return bitmap
    }

    fun bitmapToBase64(photoUri: String,context: Context,): String? {
        var bitmap = getBitmap(photoUri,context)
        if (bitmap == null) return null
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream) // Hoặc JPEG
        val byteArray = outputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }
}