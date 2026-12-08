package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

// ---------- Auth ----------
data class LoginRequest(val email: String, val password: String)

data class RegisterRequest(val username: String, val email: String, val password: String)

data class UserDto(val id: String, val username: String, val email: String? = null)

data class LoginResponse(val message: String?, val token: String?, val user: UserDto?)

data class RegisterResponse(val message: String?, val data: UserDto?)

// ---------- Hewan (Katalog) ----------
data class Hewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Int = 0,
    val status: String = "tersedia"
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String,
    val harga: Int,
    val status: String
)

data class ApiResponse<T>(
    val success: Boolean = true,
    val message: String? = null,
    val data: T? = null
)

data class MessageResponse(val success: Boolean = true, val message: String? = null)
