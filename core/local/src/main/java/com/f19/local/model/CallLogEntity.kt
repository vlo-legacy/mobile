package com.f19.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.TypeConverters
import com.f19.local.converter.CallLogListConverter

@Entity(tableName = "call_logs")
@TypeConverters(CallLogListConverter::class)
data class CallLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "phone_number")
    val phoneNumber: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "photo_uri")
    val photoUri: String,

    @ColumnInfo(name = "start_ts")
    val startTS: Long,

    @ColumnInfo(name = "duration")
    val duration: Int,

    @ColumnInfo(name = "type")
    val type: Int,

    @ColumnInfo(name = "sim_id")
    val simID: Int,

    @ColumnInfo(name = "sim_color")
    val simColor: Int,

    @ColumnInfo(name = "specific_number")
    val specificNumber: String,

    @ColumnInfo(name = "specific_type")
    val specificType: String,

    @ColumnInfo(name = "is_unknown_number")
    val isUnknownNumber: Boolean,

    @ColumnInfo(name = "grouped_calls")
    val groupedCalls: List<CallLogEntity>? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
) 