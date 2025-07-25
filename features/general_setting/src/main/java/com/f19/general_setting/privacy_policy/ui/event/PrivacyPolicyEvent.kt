package com.f19.general_setting.privacy_policy.ui.event

sealed class PrivacyPolicyEvent {
    object LoadPrivacyPolicy : PrivacyPolicyEvent()
    object ClearError : PrivacyPolicyEvent()
} 