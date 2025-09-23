package com.f19.auth.utils

import com.f19.l10n.R

enum class ErrorCode(val code: Int, val stringResId: Int) {
    INVALID_PHONE_NUMBER(4000001, R.string.authScreen_errorMessage_invalidPhoneNumber),
    INVALID_OTP(4010008, R.string.authScreen_errorMessage_invalidOtp),
    REGISTER_OTP_SPAM(1040010, R.string.authScreen_errorMessage_registrationOTPSpam),
    LOGIN_OTP_SPAM(1010024, R.string.authScreen_errorMessage_loginOTPSpam),
    INVALID_NAME_LENGTH(400137, R.string.authScreen_errorMessage_invalidNameLength),
    DOUBLE_SPACES_IN_NAME(400138, R.string.authScreen_errorMessage_consecutiveSpaces),
    INVALID_SPECIAL_CHARACTERS(400139, R.string.authScreen_errorMessage_invalidSpecialCharacters),
    NAME_NOT_START_WITH_LETTER(400140, R.string.authScreen_errorMessage_invalidWordStart);

    companion object {
        fun fromCode(code: Int?): ErrorCode? {
            return code?.let { c ->
                values().find { it.code == c }
            }
        }
    }
}

object ErrorCodeConverter {

    fun getErrorMessage(errorCode: Int?): Int? {
        return ErrorCode.fromCode(errorCode)?.stringResId
    }
}
