package org.occasi.project.data.local

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Creates an EncryptedSharedPreferences store, migrating any values from the
 * old plaintext store of the same name on first use. Falls back to plain
 * SharedPreferences only if the Keystore is unusable on this device.
 */
internal fun createSecurePrefs(context: Context, plainName: String): SharedPreferences {
    val secureName = "${plainName}_secure"
    val prefs = try {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            secureName,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (e: Exception) {
        Log.e("SecurePrefs", "Falling back to plaintext prefs — Keystore unavailable: ${e.message}")
        return context.getSharedPreferences(plainName, Context.MODE_PRIVATE)
    }

    // One-time migration from the legacy plaintext store
    val legacy = context.getSharedPreferences(plainName, Context.MODE_PRIVATE)
    if (legacy.all.isNotEmpty()) {
        val editor = prefs.edit()
        for ((key, value) in legacy.all) {
            when (value) {
                is String -> editor.putString(key, value)
                is Long -> editor.putLong(key, value)
                is Int -> editor.putInt(key, value)
                is Boolean -> editor.putBoolean(key, value)
                is Float -> editor.putFloat(key, value)
            }
        }
        editor.apply()
        legacy.edit().clear().apply()
    }

    return prefs
}
