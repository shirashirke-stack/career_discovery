package com.educorp.career.ai

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class KeystoreManager(private val context: Context) {

  private val keyAlias = "CareerDiscovery_NemotronKeyAlias"
  private val prefName = "ai_secure_prefs"
  private val prefs = context.getSharedPreferences(prefName, Context.MODE_PRIVATE)

  init {
    ensureKeyExists()
  }

  private fun ensureKeyExists() {
    val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    if (!keyStore.containsAlias(keyAlias)) {
      val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
      val spec = KeyGenParameterSpec.Builder(
        keyAlias,
        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
      )
        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
        .setKeySize(256)
        .build()
      keyGenerator.init(spec)
      keyGenerator.generateKey()
    }
  }

  private fun getSecretKey(): SecretKey {
    val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    val entry = keyStore.getEntry(keyAlias, null) as KeyStore.SecretKeyEntry
    return entry.secretKey
  }

  fun saveApiKey(apiKey: String) {
    if (apiKey.isBlank()) {
      prefs.edit().remove("encrypted_api_key").remove("iv").apply()
      return
    }

    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    cipher.init(Cipher.ENCRYPT_MODE, getSecretKey())
    val encryptedBytes = cipher.doFinal(apiKey.toByteArray(Charsets.UTF_8))
    val iv = cipher.iv

    val encryptedBase64 = Base64.encodeToString(encryptedBytes, Base64.NO_WRAP)
    val ivBase64 = Base64.encodeToString(iv, Base64.NO_WRAP)

    prefs.edit()
      .putString("encrypted_api_key", encryptedBase64)
      .putString("iv", ivBase64)
      .apply()
  }

  fun getApiKey(): String? {
    val encryptedBase64 = prefs.getString("encrypted_api_key", null) ?: return null
    val ivBase64 = prefs.getString("iv", null) ?: return null

    try {
      val encryptedBytes = Base64.decode(encryptedBase64, Base64.NO_WRAP)
      val iv = Base64.decode(ivBase64, Base64.NO_WRAP)

      val cipher = Cipher.getInstance("AES/GCM/NoPadding")
      val spec = GCMParameterSpec(128, iv)
      cipher.init(Cipher.DECRYPT_MODE, getSecretKey(), spec)

      val decryptedBytes = cipher.doFinal(encryptedBytes)
      return String(decryptedBytes, Charsets.UTF_8)
    } catch (e: Exception) {
      return null
    }
  }

  fun isAiEnabled(): Boolean {
    return prefs.getBoolean("ai_enabled", false)
  }

  fun setAiEnabled(enabled: Boolean) {
    prefs.edit().putBoolean("ai_enabled", enabled).apply()
  }

  fun getModelName(): String {
    return prefs.getString("selected_model_name", "meta/llama-3.3-70b-instruct") ?: "meta/llama-3.3-70b-instruct"
  }

  fun saveModelName(modelName: String) {
    prefs.edit().putString("selected_model_name", modelName.trim()).apply()
  }
}
