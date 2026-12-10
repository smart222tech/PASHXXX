package com.smart222tech.pasha18tv.security

import android.content.Context
import java.security.MessageDigest
import java.security.SecureRandom

class AdultPinStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("pashxxx_adult_security", Context.MODE_PRIVATE)

    fun isConfigured(): Boolean = !prefs.getString("pin_hash", null).isNullOrBlank()

    @Synchronized
    fun setPin(pin: String) {
        require(pin.matches(Regex("^\\d{4,8}$"))) { "PIN must contain 4–8 digits" }
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        prefs.edit()
            .putString("pin_salt", salt.joinToString("") { "%02x".format(it) })
            .putString("pin_hash", hash(pin, salt))
            .apply()
    }

    fun verify(pin: String): Boolean {
        val saltHex = prefs.getString("pin_salt", null) ?: return false
        val expected = prefs.getString("pin_hash", null) ?: return false
        val salt = saltHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val actual = hash(pin, salt)
        return MessageDigest.isEqual(expected.toByteArray(), actual.toByteArray())
    }

    fun clearPin() { prefs.edit().remove("pin_salt").remove("pin_hash").apply() }

    private fun hash(pin: String, salt: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        return digest.digest(pin.toByteArray()).joinToString("") { "%02x".format(it) }
    }
}
