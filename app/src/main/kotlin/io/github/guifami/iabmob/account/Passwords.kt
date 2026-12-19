package io.github.guifami.iabmob.account

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Keeps "rounds:salt:hash" instead of the password, so a copy of the file does not reveal it. */
class Passwords(
    private val rounds: Int = 210_000,
) {
    fun hash(password: String): String {
        val salt = ByteArray(SALT_BYTES).also(SecureRandom()::nextBytes)
        return listOf(rounds.toString(), salt.encoded(), derive(password, salt, rounds).encoded()).joinToString(":")
    }

    fun matches(
        password: String,
        saved: String,
    ): Boolean {
        val (rounds, salt, hash) = saved.split(":")
        return MessageDigest.isEqual(derive(password, salt.decoded(), rounds.toInt()), hash.decoded())
    }

    private fun derive(
        password: String,
        salt: ByteArray,
        rounds: Int,
    ): ByteArray =
        SecretKeyFactory
            .getInstance("PBKDF2WithHmacSHA512")
            .generateSecret(PBEKeySpec(password.toCharArray(), salt, rounds, HASH_BITS))
            .encoded

    private fun ByteArray.encoded() = Base64.getEncoder().encodeToString(this)

    private fun String.decoded() = Base64.getDecoder().decode(this)

    private companion object {
        const val SALT_BYTES = 16
        const val HASH_BITS = 256
    }
}
