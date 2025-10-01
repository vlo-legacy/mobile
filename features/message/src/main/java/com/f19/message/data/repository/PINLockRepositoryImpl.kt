package com.f19.message.data.repository

import com.f19.common.constants.SecureStorageKey
import com.f19.message.domain.repository.PINLockRepository
import com.tencent.mmkv.MMKV
import dagger.Provides

class PINLockRepositoryImpl : PINLockRepository {
    val mmkv = MMKV.defaultMMKV()
    override fun isPINLockEnabled(): Boolean = mmkv.containsKey(SecureStorageKey.MESSAGE_PIN_LOCK)

    override fun setPIN(pin: String) {
        mmkv.putString(SecureStorageKey.MESSAGE_PIN_LOCK, pin)
    }

    override fun verifyPIN(pin: String): Boolean = mmkv.decodeString(SecureStorageKey.MESSAGE_PIN_LOCK) == pin

    override fun disablePINLock() {
        mmkv.removeValueForKey(SecureStorageKey.MESSAGE_PIN_LOCK)
        mmkv.removeValueForKey(SecureStorageKey.MESSAGE_BIOMETRIC_LOCK_ENABLED)
    }

    override fun toggleBiometricAuthentication(enabled: Boolean) {
        mmkv.putBoolean(SecureStorageKey.MESSAGE_BIOMETRIC_LOCK_ENABLED, enabled)
    }

    override fun isBiometricAuthenticationEnabled(): Boolean =
        mmkv.decodeBool(SecureStorageKey.MESSAGE_BIOMETRIC_LOCK_ENABLED, false)
}