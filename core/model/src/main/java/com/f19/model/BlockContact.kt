package com.f19.model
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class BlockContact(
    val phone: String,
    val name: String?,
    val spamType: String,
    val countryCode:String,
    val score:Double
) : Parcelable