package com.example.readoir.repositori

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TokenManager(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _accessTokenFlow = MutableStateFlow(prefs.getString(KEY_ACCESS_TOKEN, null))
    val accessTokenFlow: StateFlow<String?> = _accessTokenFlow.asStateFlow()

    private val _refreshTokenFlow = MutableStateFlow(prefs.getString(KEY_REFRESH_TOKEN, null))
    val refreshTokenFlow: StateFlow<String?> = _refreshTokenFlow.asStateFlow()

    private val _userNamaFlow = MutableStateFlow(prefs.getString(KEY_USER_NAMA, null))
    val userNamaFlow: StateFlow<String?> = _userNamaFlow.asStateFlow()

    private val _userEmailFlow = MutableStateFlow(prefs.getString(KEY_USER_EMAIL, null))
    val userEmailFlow: StateFlow<String?> = _userEmailFlow.asStateFlow()

    fun saveSession(
        accessToken: String,
        refreshToken: String,
        userId: Int,
        nama: String,
        email: String
    ) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putInt(KEY_USER_ID, userId)
            .putString(KEY_USER_NAMA, nama)
            .putString(KEY_USER_EMAIL, email)
            .apply()

        _accessTokenFlow.value = accessToken
        _refreshTokenFlow.value = refreshToken
        _userNamaFlow.value = nama
        _userEmailFlow.value = email
    }

    fun updateTokens(accessToken: String, refreshToken: String) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .apply()

        _accessTokenFlow.value = accessToken
        _refreshTokenFlow.value = refreshToken
    }

    fun getAccessToken(): String? = _accessTokenFlow.value ?: prefs.getString(KEY_ACCESS_TOKEN, null)

    fun getRefreshToken(): String? = _refreshTokenFlow.value ?: prefs.getString(KEY_REFRESH_TOKEN, null)

    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)

    fun clearSession() {
        prefs.edit().clear().apply()
        _accessTokenFlow.value = null
        _refreshTokenFlow.value = null
        _userNamaFlow.value = null
        _userEmailFlow.value = null
    }

    companion object {
        private const val PREFS_NAME = "readoir_session"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAMA = "user_nama"
        private const val KEY_USER_EMAIL = "user_email"
    }
}
