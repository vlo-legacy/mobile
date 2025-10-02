package com.f19.message.domain.repository

interface PINLockRepository {
    fun isPINLockEnabled(): Boolean
    fun setPIN(pin: String)
    fun verifyPIN(pin: String): Boolean
    fun disablePINLock()
    fun toggleBiometricAuthentication(enabled: Boolean)
    fun isBiometricAuthenticationEnabled(): Boolean
}