package com.f19.local.security

import java.math.BigInteger
import java.nio.charset.StandardCharsets
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyAgreement
import javax.crypto.interfaces.DHPrivateKey
import javax.crypto.interfaces.DHPublicKey
import javax.crypto.spec.DHParameterSpec
import javax.crypto.spec.DHPrivateKeySpec
import javax.crypto.spec.DHPublicKeySpec
import javax.crypto.spec.SecretKeySpec


data class DHKeyPair(
    var publicKey: BigInteger? = null,
    var privateKey: BigInteger? = null,
    var publicKeyBase64: String? = null,
    var privateKeyBase64: String? = null,
)

object DHKeyExchangeUtils {
    private val DH_P: String =
        "FFFFFFFFFFFFFFFFC90FDAA22168C234C4C6628B80DC1CD1" +
                "29024E088A67CC74020BBEA63B139B22514A08798E3404DD" +
                "EF9519B3CD3A431B302B0A6DF25F14374FE1356D6D51C245" +
                "E485B576625E7EC6F44C42E9A637ED6B0BFF5CB6F406B7ED" +
                "EE386BFB5A899FA5AE9F24117C4B1FE649286651ECE45B3D" +
                "C2007CB8A163BF0598DA48361C55D39A69163FA8FD24CF5F" +
                "83655D23DCA3AD961C62F356208552BB9ED529077096966D" +
                "670C354E4ABC9804F1746C08CA18217C32905E462E36CE3B" +
                "E39E772C180E86039B2783A2EC07A28FB5C55DF06F4C52C9" +
                "DE2BCBF6955817183995497CEA956AE515D2261898FA0510" +
                "15728E5A8AACAA68FFFFFFFFFFFFFFFF"

    private val DH_G: String = "2"

    private val P: BigInteger = BigInteger(DH_P, 16)
    private val G: BigInteger = BigInteger(DH_G)
    private val ALGORITHM: String = "AES"
    private val TRANSFORMATION: String = "AES/ECB/PKCS5Padding"

    fun generateKeyPair(): DHKeyPair {
        try {
            // Create DH parameter spec
            val dhParams = DHParameterSpec(P, G)

            // Generate key pair
            val keyPairGenerator = KeyPairGenerator.getInstance("DH");
            keyPairGenerator.initialize(dhParams);
            val keyPair = keyPairGenerator.generateKeyPair();

            // Extract public key as BigInteger
            val dhPublicKey = keyPair.public as DHPublicKey
            val publicKeyValue = dhPublicKey.y

            // Extract private key as BigInteger
            val dhPrivateKey = keyPair.private as DHPrivateKey
            val privateKeyValue = dhPrivateKey.x

            val dhKeyPair = DHKeyPair().apply {
                publicKey = publicKeyValue
                privateKey = privateKeyValue
                publicKeyBase64 = bigIntegerToBase64(publicKeyValue)
                privateKeyBase64 = bigIntegerToBase64(privateKeyValue)
            }


            return dhKeyPair;

        } catch (e: Exception) {
            throw RuntimeException("DH key generation failed", e);
        }
    }

    fun bigIntegerToBase64(bigInteger: BigInteger): String? {
        requireNotNull(bigInteger) { "BigInteger cannot be null" }


        // Use toByteArray() which handles the sign bit properly
        // For positive numbers, this will not add unnecessary leading zeros
        var bytes = bigInteger.toByteArray()


        // If there's a leading zero byte (sign bit), remove it for positive numbers
        if (bytes.size > 1 && bytes[0].toInt() == 0 && bigInteger.signum() == 1) {
            val trimmed = ByteArray(bytes.size - 1)
            System.arraycopy(bytes, 1, trimmed, 0, trimmed.size)
            bytes = trimmed
        }

        return Base64.getEncoder().encodeToString(bytes)
    }

    fun base64ToBigInteger(base64: String): BigInteger {
        try {
            require(!(base64 == null || base64.trim { it <= ' ' }
                .isEmpty())) { "Base64 string cannot be null or empty" }


            // Clean the base64 string
            val cleanBase64 = base64.trim { it <= ' ' }.replace("\\s+".toRegex(), "")

            val bytes = Base64.getDecoder().decode(cleanBase64)

            require(bytes.size != 0) { "Decoded bytes cannot be empty" }


            // Use the constructor that treats the byte array as a positive number
            // The signum parameter (1) ensures it's treated as positive
            return BigInteger(1, bytes)
        } catch (e: IllegalArgumentException) {
            // Re-throw our custom exceptions
            throw e
        } catch (e: java.lang.Exception) {
            throw IllegalArgumentException("Invalid Base64 encoded BigInteger: " + e.message, e)
        }
    }

    fun generateAESKeyFromSharedSecret(sharedSecret: ByteArray?): String? {
        try {
            val sha256 = MessageDigest.getInstance("SHA-256")
            val hash = sha256.digest(sharedSecret)


            // Take first 32 bytes for AES-256
            val aesKey = ByteArray(32)
            System.arraycopy(hash, 0, aesKey, 0, 32)

            return Base64.getEncoder().encodeToString(aesKey)
        } catch (e: java.lang.Exception) {
            throw java.lang.RuntimeException("Failed to generate AES key from shared secret", e)
        }
    }

    fun derivePublicKeyFromPrivateKey(privateKey: BigInteger): BigInteger {
        requireNotNull(privateKey) { "Private key cannot be null" }


        // Validate private key range: 1 < privateKey < p-1
        require(
            !(privateKey.compareTo(BigInteger.ONE) <= 0 ||
                    privateKey.compareTo(P.subtract(BigInteger.ONE)) >= 0)
        ) { "Private key out of valid range" }


        // Calculate public key: g^privateKey mod p
        return G.modPow(privateKey, P)
    }

    fun isValidPublicKey(publicKey: BigInteger): Boolean {
        // Check if 1 < g_a < p-1
        if (publicKey.compareTo(BigInteger.ONE) <= 0) {
            return false
        }
        if (publicKey.compareTo(P.subtract(BigInteger.ONE)) >= 0) {
            return false
        }


        // Additional security checks similar to Telegram
        // Check if g_a is not in a small subgroup
        val pMinus1: BigInteger = P.subtract(BigInteger.ONE)
        val pMinus1Div2 = pMinus1.divide(BigInteger.valueOf(2))


        // g_a should not be 1, p-1, or (p-1)/2
        if (publicKey == BigInteger.ONE ||
            publicKey == pMinus1 ||
            publicKey == pMinus1Div2
        ) {
            return false
        }

        return true
    }

    fun computeSharedSecret(privateKey: BigInteger?, otherPublicKey: BigInteger): ByteArray {
        try {
            // Validate other party's public key
            require(isValidPublicKey(otherPublicKey)) { "Invalid public key" }


            // Create key specs
            val dhParams = DHParameterSpec(P, G)
            val privateKeySpec =
                DHPrivateKeySpec(privateKey, P, G)
            val publicKeySpec =
                DHPublicKeySpec(otherPublicKey, P, G)


            // Generate keys
            val keyFactory = KeyFactory.getInstance("DH")
            val privKey = keyFactory.generatePrivate(privateKeySpec)
            val pubKey = keyFactory.generatePublic(publicKeySpec)


            // Perform key agreement
            val keyAgreement = KeyAgreement.getInstance("DH")
            keyAgreement.init(privKey)
            keyAgreement.doPhase(pubKey, true)

            val sharedSecret = keyAgreement.generateSecret()
//            log.info("Computed shared secret, length: {} bytes", sharedSecret.size)

            return sharedSecret
        } catch (e: java.lang.Exception) {
//            log.error("Failed to compute shared secret", e)
            throw java.lang.RuntimeException("Shared secret computation failed", e)
        }
    }


    fun decryptWithUserKey(encryptedText: String?, userKey: String?): String {
        val keyBytes = Base64.getDecoder().decode(userKey)
        val secretKey = SecretKeySpec(keyBytes, ALGORITHM)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, secretKey)

        val encryptedBytes = Base64.getDecoder().decode(encryptedText)
        val decryptedBytes = cipher.doFinal(encryptedBytes)
        return String(decryptedBytes, StandardCharsets.UTF_8)
    }

}