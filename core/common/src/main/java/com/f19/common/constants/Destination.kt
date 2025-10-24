package com.f19.common.constants

import com.f19.model.response.SearchHotlineDomainEntity
import com.f19.model.response.SearchPhoneNumberDomainEntity
import kotlinx.serialization.Serializable

// ============================================
// AUTH
// ============================================

@Serializable
data object Profile

@Serializable
data class OtpCheck(
    val phoneNumber: String,
    val flow: String,
    val step: String
)

@Serializable
data object SentOtp

@Serializable
data class CreateName(
    val phoneNum: String,
    val otp: String,
    val flow: String
)

@Serializable
data object CheckPhone

@Serializable
data object PermissionLockScreen

// ============================================
// CALL
// ============================================

@Serializable
data object HomeScreen

@Serializable
data object PhoneScreen

@Serializable
data object Contacts

@Serializable
data object Search

@Serializable
data object AddFavoriteContact

@Serializable
data object ContactToFavourite

@Serializable
data class ViewProfile(
    val phoneNumber: String,
    val contactId: String,
    val fromDialog: Boolean
)

@Serializable
data class AddContact(
    val phoneNumber: String,
    val fromDialog: Boolean
)

@Serializable
data class EditContact(
    val phoneNumber: String,
)

@Serializable
data class CallLogAll(
    val phoneNumber: String
)

@Serializable
data class ReportPhone(
    val phoneNumber: String
)

@Serializable
data class ReportPhoneLog(
    val phoneNumber: String
)

@Serializable
data object BlockContactListScreen

@Serializable
data class AdvancedBlocking(
    val page: String
)

@Serializable
data class FilteredCallList(
    val page: String
)

@Serializable
data object BlockManage

@Serializable
data object ListBlock

@Serializable
data object BlockPhoneVlo

@Serializable
data object DialerScreen

// ============================================
// CHAT / MESSAGE
// ============================================

@Serializable
data object MessageScreen

@Serializable
data object SearchMessageScreenV2

@Serializable
data class MessageCollection(
    val phoneNumber: String = ""
)

@Serializable
data object MessageCreate

@Serializable
data class MessageDetail(
    val threadId: Long,
    val contactName: String?,
    val contactAddress: String,
)

@Serializable
data object GuideMessageLockDestination

@Serializable
data object SetupMessageLockDestination

@Serializable
data class ConfirmMessageLockDestination(val setupPin: String)

@Serializable
data object SettingMessageLockDestination

@Serializable
data class OtpSpamScreen(
    val expiredAt: String
)

// ============================================
// SETTING
// ============================================

@Serializable
data object Account

@Serializable
data object Setting

@Serializable
data object MyProfile

@Serializable
data object GeneralSetting

@Serializable
data object TermsOfService

@Serializable
data object UserGuide

@Serializable
data object PrivacyPolicy

@Serializable
data object SettingNotification

@Serializable
data class ViewedMe(
    val isSearched: Boolean = false
)

@Serializable
data object ChangeLanguage

@Serializable
data object AddBlackList

@Serializable
data class DetailBlackList(
    val id: String,
    val bankName: String,
    val countryName: String,
    val accountName: String,
    val accountNumber: String,
    val bankCode: String,
    val bankImageUrl: String
)

@Serializable
data class EditBlackList(
    val id: String,
    val bankCode: String,
    val accountName: String,
    val accountNumber: String
)

@Serializable
data class AddBlacklistBankAccountScreen(
    val bankId: String = "",
    val accountNumber: String = "",
    val accountName: String = "",
)

@Serializable
data class BlacklistBankAccountDetailScreen(
    val bankId: String = "",
    val bankCode: String = "",
    val accountNumber: String,
)

@Serializable
data class ListReportOfBankAccountScreen(
    val bankId: String,
    val accountNumber: String
)
@Serializable
data object ListBlacklistBankAccountScreen

// Search Features
@Serializable
data object SearchBankAccountDetail

@Serializable
data class SearchHotlineDetail(
    val name: String,
    val number: String,
    val classification: String = "",
    val phoneType: String = "",
    val type: String = "",
    val spamScore: Double = 0.0,
    val phoneId: String = "",
    val userId: String = ""
)

@Serializable
data class SearchPhoneDetail(
    val phoneInfo: SearchPhoneNumberDomainEntity.PhoneNumberInfoDomainEntity
)

@Serializable
data class SearchBusinessTaxIdentificationDetail(
    val taxId: String
)

@Serializable
data class SearchPersonalTaxIdentificationDetail(
    val taxId: String
)