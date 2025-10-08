package com.f19.local.security

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyPairGenerator
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec
import kotlin.random.Random

object KeyStoreCrypto {

    private const val KEY_ALIAS = "F19VLORSAKey"
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val PREFS_NAME = "secure_prefs"
    private const val PREFS_AES_KEY = "local_encrypted_aes_key"
    private const val PREFS_DH_AES_KEY = "session_encrypted_dh_aes_key"
    private const val PREFS_HASH_KEY = "session_encrypted_hash_key"

    // Gọi trong Application.onCreate
    fun generateRSAKeyIfNeeded() {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        if (!ks.containsAlias(KEY_ALIAS)) {
            val kpg = KeyPairGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_RSA, ANDROID_KEYSTORE
            )
            kpg.initialize(
                KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setDigests(KeyProperties.DIGEST_SHA256)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_RSA_PKCS1)
                    .build()
            )
            kpg.generateKeyPair()
        }
    }

    fun generateAndStoreAesKey(context: Context): ByteArray {
        val rawAesKey = Random.Default.nextBytes(32)
        val encryptedKey = wrapAesKey(rawAesKey)
        getPrefs(context).edit()
            .putString(PREFS_AES_KEY, Base64.encodeToString(encryptedKey, Base64.NO_WRAP))
            .apply()
        return rawAesKey
    }

    fun getUnwrappedAesKey(context: Context): SecretKey? {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val privateKey = ks.getKey(KEY_ALIAS, null)
        val encryptedKeyBase64 = getPrefs(context).getString(PREFS_AES_KEY, null) ?: return null
        val encryptedKey = Base64.decode(encryptedKeyBase64, Base64.NO_WRAP)

        val cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding")
        cipher.init(Cipher.DECRYPT_MODE, privateKey)
        val decryptedKey = cipher.doFinal(encryptedKey)
        return SecretKeySpec(decryptedKey, "AES")
    }

    private fun wrapAesKey(aesKey: ByteArray): ByteArray {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val cert = ks.getCertificate(KEY_ALIAS)
        val publicKey = cert.publicKey
        val cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding")
        cipher.init(Cipher.ENCRYPT_MODE, publicKey)
        return cipher.doFinal(aesKey)
    }

    fun wrapAndStoreDH_AESKey(context: Context, aesKeyBytes: ByteArray) {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE)
        keyStore.load(null)
        val publicKey = keyStore.getCertificate(KEY_ALIAS).publicKey

        val cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding")
        cipher.init(Cipher.ENCRYPT_MODE, publicKey)
        val wrappedKey = cipher.doFinal(aesKeyBytes)

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(PREFS_DH_AES_KEY, Base64.encodeToString(wrappedKey, Base64.DEFAULT)).apply()
    }

    fun unwrapDH_AESKey(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val wrappedKeyBase64 = prefs.getString(PREFS_DH_AES_KEY, null) ?: throw Exception("No AES key")

        val wrappedKey = Base64.decode(wrappedKeyBase64, Base64.DEFAULT)

        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE)
        keyStore.load(null)
        val privateKey = keyStore.getKey(KEY_ALIAS, null)

        val cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding")
        cipher.init(Cipher.DECRYPT_MODE, privateKey)
        val decryptedKey = cipher.doFinal(wrappedKey)
        return Base64.encodeToString(decryptedKey, Base64.NO_WRAP)
    }

    fun wrapAndStoreHashKey(context: Context, hashKey: String) {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE)
        keyStore.load(null)
        val publicKey = keyStore.getCertificate(KEY_ALIAS).publicKey

        val cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding")
        cipher.init(Cipher.ENCRYPT_MODE, publicKey)
        val wrappedKey = cipher.doFinal(hashKey.toByteArray())

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(PREFS_HASH_KEY, Base64.encodeToString(wrappedKey, Base64.DEFAULT)).apply()
    }

    fun unwrapHashKey(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val wrappedKeyBase64 = prefs.getString(PREFS_HASH_KEY, null) ?: throw Exception("No Hash key")

        val wrappedKey = Base64.decode(wrappedKeyBase64, Base64.DEFAULT)

        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE)
        keyStore.load(null)
        val privateKey = keyStore.getKey(KEY_ALIAS, null)

        val cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding")
        cipher.init(Cipher.DECRYPT_MODE, privateKey)
        val decryptedKey = cipher.doFinal(wrappedKey)
        return String(decryptedKey)
    }

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
}