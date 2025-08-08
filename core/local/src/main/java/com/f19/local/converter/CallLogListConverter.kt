package com.f19.local.converter

import androidx.room.TypeConverter
import com.f19.local.entity.CallLogEntity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class CallLogListConverter {
    private val gson = Gson()
    
    @TypeConverter
    fun fromCallLogList(callLogs: List<CallLogEntity>?): String? {
        return callLogs?.let { gson.toJson(it) }
    }
    
    @TypeConverter
    fun toCallLogList(json: String?): List<CallLogEntity>? {
        return json?.let {
            val type = object : TypeToken<List<CallLogEntity>>() {}.type
            gson.fromJson(it, type)
        }
    }
} 