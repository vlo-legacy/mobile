package com.f19.common.utils

import android.util.Log
import net.openhft.hashing.LongHashFunction

/**
 * Utility class for generating XXHASH64 hashes
 * Optimized for phone number hashing with secret salt
 */
object HashUtils {

    private const val TAG = "HashUtils"

    /**
     * Generate XXHASH64 hash for phone number with secret salt
     *
     * @param phoneNumber The phone number to hash
     * @param secretSalt The secret salt to use for hashing
     * @return XXHASH64 hash as hexadecimal string, null if failed
     *
     * Example:
     * - generateXXHash64("84977470374", "mySecretKey") -> "a1b2c3d4e5f6..."
     */
    fun generateXXHash64(phoneNumber: String?, secretSalt: String?): String? {
        if (phoneNumber.isNullOrEmpty()) {
            Log.w(TAG, "Phone number is null or empty, cannot generate hash")
            return null
        }

        if (secretSalt.isNullOrEmpty()) {
            Log.w(TAG, "Secret salt is null or empty, cannot generate hash")
            return null
        }

        return try {
            // Combine phone number with secret salt
            val dataToHash = phoneNumber + secretSalt

            // Generate XXHASH64 hash
            val hash = LongHashFunction.xx().hashChars(dataToHash)

            // Convert to hexadecimal string
            val hashHex = hash.toString(16)

            Log.d(TAG, "Generated XXHASH64 for phone number: $phoneNumber -> $hashHex")
            hashHex

        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate XXHASH64 for phone number: $phoneNumber", e)
            null
        }
    }
}