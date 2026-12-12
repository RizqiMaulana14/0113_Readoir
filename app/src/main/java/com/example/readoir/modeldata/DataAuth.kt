package com.example.readoir.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class UserData(
    val id_user: Int,
    val nama: String,
    val email: String
)

@Serializable
data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String
)

@Serializable
data class RegisterResponse(
    val success: Boolean,
    val message: String,
    val data: UserData? = null
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class LoginData(
    val user: UserData,
    val accessToken: String,
    val refreshToken: String
)

@Serializable
data class LoginResponse(
    val success: Boolean,
    val message: String,
    val data: LoginData? = null
)

@Serializable
data class RefreshRequest(
    val refreshToken: String
)

@Serializable
data class RefreshData(
    val accessToken: String,
    val refreshToken: String
)

@Serializable
data class RefreshResponse(
    val success: Boolean,
    val message: String = "",
    val data: RefreshData? = null
)

@Serializable
data class ProfileResponse(
    val success: Boolean,
    val data: UserData? = null,
    val message: String? = null
)

@Serializable
data class ApiMessageResponse(
    val success: Boolean,
    val message: String
)

@Serializable
data class ApiErrorResponse(
    val success: Boolean = false,
    val message: String = "Terjadi kesalahan pada server",
    val code: String? = null
)
