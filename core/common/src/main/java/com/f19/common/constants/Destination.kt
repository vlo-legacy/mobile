package com.f19.common.constants

import androidx.navigation.NavType
import androidx.navigation.navArgument
import kotlinx.serialization.Serializable

sealed class Destination(val path: String) : BaseDestination(path) {

    data object Quotes : Destination(path = "quotes")
    data object QuoteDetail : Destination(path = "quote_detail"){
        const val author = "author"
        const val quote = "quote"
    }
    data object Favorite : Destination(path = "favorite")

    data object Profile : Destination(path = "profile")

    //Auth
    data object OtpCheck : Destination(path = "otp_check") {
        const val phoneNumber = "phoneNumber"
        const val flow = "flow"
        const val step = "step"
    }
    data object SentOtp : Destination(path = "sent_otp"){}
    data object CreateName : Destination(path = "create_name"){
        const val phoneNumber = "phoneNum"
        const val otp = "otp"
        const val flow = "flow"
    }
    data object CheckPhone : Destination(path = "check_phone"){}

    //Home
    data object Policy : Destination(path = "policy"){}
    data object HomeContainer : Destination(path = "home_container"){}
    data object Phone : Destination(path = "phone"){}
    data object Conversation : Destination(path = "conversation"){}
    data object MessageSetting : Destination(path = "messages_setting"){}
    data object MessageArchive : Destination(path = "messages_archive"){}
    data object MessageStar : Destination(path = "messages_star"){}
    data object MessageDelete : Destination(path = "messages_delete"){}
    data object MessageLock : Destination(path = "messages_lock"){}
    data object CreatePasswordMessage : Destination(path = "create_password_message"){}
    data object ChangePasswordMessage : Destination(path = "change_password_message"){}
    data object SettingPasswordMessage : Destination(path = "setting_password_message"){}
    data object ListMessageSpam : Destination(path = "list_message_spam"){}
    data object EnterPasswordMessage : Destination(path = "enter_password_message"){}
    data object CreateMessage : Destination(path = "create_message"){}
    data object SearchMessage : Destination(path = "search_message"){}
    data object Message : Destination(path = "message/{threadId}") {
        const val threadId = "threadId"
        val arguments = listOf(
            navArgument(threadId) {
                type = NavType.StringType
                nullable = false
            }
        )
    }

    @Serializable
    data object MessageScreen

    @Serializable
    data object SearchMessageScreenV2

    @Serializable
    data object MessageCollection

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

    data object ListBacklistBankAccountScreen: Destination(path = "list_backlist_bank_account")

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
    data class OtpSpamScreen(
        val expiredAt: String
    )

    data object Contacts : Destination(path = "contacts"){}
    data object Account : Destination(path = "account"){}
    data object Setting : Destination(path = "setting"){}
    data object MyProfile : Destination(path = "my_profile"){}
    data object GeneralSetting : Destination(path = "general_setting"){}
    data object TermsOfService : Destination(path = "terms_of_service"){}
    data object UserGuide : Destination(path = "user_guide"){}
    data object PrivacyPolicy : Destination(path = "privacy_policy"){}
    data object SettingNotification : Destination(path = "setting_notification"){}
    data object ViewedMe : Destination(path = "viewed_me"){}
    data object BlackList : Destination(path = "black_list"){}
    data object AddBlackList : Destination(path = "add_black_list"){}
    data object DetailBlackList : Destination(path = "detail_black_list"){
        const val id = "id"
        const val bankName = "bankName"
        const val countryName = "countryName"
        const val accountName = "accountName"
        const val accountNumber = "accountNumber"
        const val bankCode = "bankCode"
        const val bankImageUrl = "bankImageUrl"
    }
    data object EditBlackList : Destination(path = "detail_black_list"){
        const val id = "id"
        const val bankCode = "bankCode"
        const val accountName = "accountName"
        const val accountNumber = "accountNumber"
    }
    data object ChangeLanguage : Destination(path = "change_language"){}
    data object BlockManage : Destination(path = "block_manage"){}
    data object ListBlock : Destination(path = "list_block"){}
    data object ViewProfile : Destination(path = "view_profile") {
        const val phoneNumber = "phoneNumber"
        const val contactId = "contactId"
        const val fromDialog = "from_dialog"
    }
    data object Search : Destination(path = "search"){}
    data object BlockPhoneVlo : Destination(path = "block_phone_vlo"){}
    data object AddFavoriteContact : Destination(path = "add_favorite_contact"){}
    data object AdvancedBlocking : Destination(path = "advanced_blocking"){
        const val page = "page"
    }
    data object CallLogAll : Destination(path = "call_log_all") {
        const val phoneNumber = "phoneNumber"
    }
    data object ReportPhone : Destination(path = "report_phone") {
        const val phoneNumber = "phoneNumber"
    }
    data object AddContact : Destination(path = "add_contact"){
        const val phoneNumber = "phoneNumber"
        const val fromDialog = "from_dialog"
    }
    data object EditContact : Destination(path = "delete_contact"){
        const val phoneNumber = "phoneNumber"
        const val firstName = "firstName"
        const val lastName = "lastName"
    }
    data object ReportPhoneLog : Destination(path = "report_phone_log") {
        const val phoneNumber = "phoneNumber"
    }
    data object ContactToFavourite : Destination(path = "contact_to_favourite"){}
    data object SearchBankAccountDetail : Destination(path = "search_bank_account_detail"){}
    data object SearchBusinessTaxIdentificationDetail : Destination(path = "search_business_tax_identification_detail"){
        const val taxId = "taxId"
    }
    data object SearchHotlineDetail : Destination(path = "search_hotline_detail"){}
    data object SearchPersonalTaxIdentificationDetail : Destination(path = "search_personal_tax_identification_detail"){
        const val taxId = "taxId"
    }
    data object SearchPhoneDetail : Destination(path = "search_phone_detail"){}
    data object ContactRequestDetail : Destination(path = "contact_request_detail"){}
    data object FilteredCallList : Destination(path = "filtered_call_list"){
        const val page = "page"
    }

}