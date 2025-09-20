package com.f19.model
import android.os.Parcelable
import com.f19.model.response.DataProfileByUserId
import kotlinx.parcelize.Parcelize

@Parcelize
data class BlockContact(
    val avatar: String,
    val phone: String,
    val name: String?,
    val userId: String?,
    val spamType: String,
    val type: String,
    val countryCode:String,
    val score:Double,
) : Parcelable