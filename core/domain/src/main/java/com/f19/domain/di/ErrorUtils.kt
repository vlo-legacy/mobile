package com.f19.domain.di

import com.google.gson.Gson
import com.google.gson.JsonObject
/**
 * parseErrorMessage lấy message trả về
 */
object ErrorUtils {
    fun parseErrorMessage(errorBody: String): String? {
        return try {
            val gson = Gson()
            val jsonObject = gson.fromJson(errorBody, JsonObject::class.java)
            val message = jsonObject.get("message")?.asString ?: jsonObject.get("error")?.asString
            message
        } catch (e: Exception) {
            null
        }
    }
}