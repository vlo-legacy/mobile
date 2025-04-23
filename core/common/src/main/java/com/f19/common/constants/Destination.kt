package com.f19.common.constants

sealed class Destination(val path: String) : BaseDestination(path) {

    data object Quotes : Destination(path = "quotes")
    data object QuoteDetail : Destination(path = "quote_detail"){
        const val author = "author"
        const val quote = "quote"
    }
    data object Favorite : Destination(path = "favorite")
    data object Profile : Destination(path = "profile")
    data object Welcome : Destination(path = "welcome"){}
    data object LoginOtp : Destination(path = "LoginOtp"){}
    data object LoginPassword : Destination(path = "LoginPassword"){}
    data object OtpCheck : Destination(path = "OtpCheck"){}
    data object Register : Destination(path = "register"){}

}