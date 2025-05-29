package com.f19.common.constants

sealed class Destination(val path: String) : BaseDestination(path) {

    data object Quotes : Destination(path = "quotes")
    data object QuoteDetail : Destination(path = "quote_detail"){
        const val author = "author"
        const val quote = "quote"
    }
    data object Home : Destination(path = "home"){}
    data object Favorite : Destination(path = "favorite")
    data object Profile : Destination(path = "profile")
    data object OtpCheck : Destination(path = "otp_check") {
        const val phoneNumber = "phone_number"
        const val step = "step"
        const val transactionId = "transaction_id"
    }
    data object SentOtp : Destination(path = "sent_otp"){}
    data object CreateName : Destination(path = "create_name"){}
    data object CheckPhone : Destination(path = "check_phone"){}

}