package com.grolle.vpn.core

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.Gson

object ProfileStore {
    private const val PREFS_NAME = "encrypted_vpn_prefs"
    private const val PROFILE_KEY = "vpn_profile"
    private val gson = Gson()

    private fun getPrefs(context: Context) = EncryptedSharedPreferences.create(
        context,
        PREFS_NAME,
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveProfile(context: Context, profile: VpnProfile) {
        val json = gson.toJson(profile)
        getPrefs(context).edit().putString(PROFILE_KEY, json).apply()
    }

    fun getProfile(context: Context): VpnProfile? {
        val json = getPrefs(context).getString(PROFILE_KEY, null) ?: return null
        return try {
            gson.fromJson(json, VpnProfile::class.java)
        } catch (e: Exception) {
            null
        }
    }
}

