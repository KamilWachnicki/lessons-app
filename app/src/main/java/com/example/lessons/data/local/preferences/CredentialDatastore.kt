package com.example.lessons.data.local.preferences

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("credentials")

private const val ENCRYPTED_PREFIX = "v1:"

data class Credentials(val login: String, val pass: String)

@Singleton
class CredentialsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val keyLogin = stringPreferencesKey("login")
    private val keyPass = stringPreferencesKey("pass")
    private val crypto = CredentialCipher()

    val credentials: Flow<Credentials?> = context.dataStore.data.map { prefs ->
        val loginRaw = prefs[keyLogin] ?: return@map null
        val passRaw = prefs[keyPass] ?: return@map null

        val login = decodeStoredValue(loginRaw) ?: return@map null
        val pass = decodeStoredValue(passRaw) ?: return@map null

        Credentials(login, pass)
    }

    suspend fun save(login: String, pass: String) {
        val loginEncrypted = ENCRYPTED_PREFIX + crypto.encrypt(login)
        val passEncrypted = ENCRYPTED_PREFIX + crypto.encrypt(pass)

        context.dataStore.edit { prefs ->
            prefs[keyLogin] = loginEncrypted
            prefs[keyPass] = passEncrypted
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }

    suspend fun migrateLegacyIfNeeded() {
        context.dataStore.edit { prefs ->
            val loginRaw = prefs[keyLogin] ?: return@edit
            val passRaw = prefs[keyPass] ?: return@edit

            if (!loginRaw.startsWith(ENCRYPTED_PREFIX)) {
                prefs[keyLogin] = ENCRYPTED_PREFIX + crypto.encrypt(loginRaw)
            }
            if (!passRaw.startsWith(ENCRYPTED_PREFIX)) {
                prefs[keyPass] = ENCRYPTED_PREFIX + crypto.encrypt(passRaw)
            }
        }
    }

    private fun decodeStoredValue(rawValue: String): String? {
        if (!rawValue.startsWith(ENCRYPTED_PREFIX)) {
            // Backward compatibility for old plaintext values already on device.
            return rawValue
        }
        return crypto.decrypt(rawValue.removePrefix(ENCRYPTED_PREFIX))
    }
}

private class CredentialCipher {
    private val keyAlias = "lessons_credentials_key"
    private val keystoreType = "AndroidKeyStore"
    private val transformation = "AES/GCM/NoPadding"
    private val ivSizeBytes = 12
    private val tagSizeBits = 128

    fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance(transformation).apply {
            init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        }
        val cipherText = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val merged = cipher.iv + cipherText
        return Base64.encodeToString(merged, Base64.NO_WRAP)
    }

    fun decrypt(payload: String): String? = runCatching {
        val decoded = Base64.decode(payload, Base64.NO_WRAP)
        require(decoded.size > ivSizeBytes) { "Encrypted payload is too short" }

        val iv = decoded.copyOfRange(0, ivSizeBytes)
        val encryptedData = decoded.copyOfRange(ivSizeBytes, decoded.size)

        val cipher = Cipher.getInstance(transformation).apply {
            init(
                Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(tagSizeBits, iv)
            )
        }
        String(cipher.doFinal(encryptedData), Charsets.UTF_8)
    }.getOrNull()

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(keystoreType).apply { load(null) }
        val existingKey = keyStore.getKey(keyAlias, null) as? SecretKey
        if (existingKey != null) return existingKey

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES, keystoreType
        )
        val spec = KeyGenParameterSpec.Builder(
            keyAlias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build()

        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }
}
