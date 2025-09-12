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

    @ColumnInfo(name = "recent_call_id")
    val recentCallId: Long,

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

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "contact_id")
    val contactId: String? = null,

    // Thêm các trường từ ProfileEntity
    @ColumnInfo(name = "user_id")
    val userId: String? = null,

    @ColumnInfo(name = "verified")
    val verified: Boolean? = null,

    @ColumnInfo(name = "profile_type")
    val profileType: String? = null,

    @ColumnInfo(name = "classification")
    val classification: String? = null,

    @ColumnInfo(name = "description")
    val description: String? = null,

    @ColumnInfo(name = "address")
    val address: String? = null,

    @ColumnInfo(name = "birth_date")
    val birthDate: String? = null,

    @ColumnInfo(name = "website")
    val website: String? = null,

    @ColumnInfo(name = "email")
    val email: String? = null,

    @ColumnInfo(name = "company_name")
    val companyName: String? = null,

    @ColumnInfo(name = "grouped_calls")
    val groupedCalls: List<CallLogEntity>? = null,

    @ColumnInfo(name = "position")
    val position: String? = null,

    @ColumnInfo(name = "company_address")
    val companyAddress: String? = null,

    @ColumnInfo(name = "company_website")
    val companyWebsite: String? = null
) 