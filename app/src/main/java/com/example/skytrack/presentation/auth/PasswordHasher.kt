
package com.example.skytrack.presentation.auth

import android.util.Base64
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {

    fun hashPassword(password: String): String {

        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)

        val spec = PBEKeySpec(
            password.toCharArray(),
            salt,
            120_000,
            256
        )

        val hash = SecretKeyFactory
            .getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(spec)
            .encoded

        spec.clearPassword()

        return Base64.encodeToString(
            salt + hash,
            Base64.NO_WRAP
        )
    }

    fun verifyPassword(
        password: String,
        storedHash: String
    ): Boolean {

        return try {

            val decoded = Base64.decode(
                storedHash,
                Base64.NO_WRAP
            )

            val salt = decoded.copyOfRange(0, 16)
            val expectedHash = decoded.copyOfRange(16, decoded.size)

            val spec = PBEKeySpec(
                password.toCharArray(),
                salt,
                120_000,
                256
            )

            val actualHash = SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded

            spec.clearPassword()

            java.security.MessageDigest.isEqual(
                expectedHash,
                actualHash
            )

        } catch (exception: Exception) {
            false
        }
    }
}
