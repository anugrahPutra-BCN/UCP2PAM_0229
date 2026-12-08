package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenStore
import com.example.ternakku.data.model.*
import com.example.ternakku.data.remote.ApiService
import kotlinx.coroutines.flow.Flow

class AuthRepository(private val api: ApiService, private val store: TokenStore) {
    val token: Flow<String?> = store.token
    val username: Flow<String?> = store.username

    suspend fun login(email: String, password: String): Resource<LoginResponse> {
        val result = safeApiCall { api.login(LoginRequest(email, password)) }
        if (result is Resource.Success) {
            val token = result.data.token
            if (token.isNullOrBlank()) return Resource.Error("Token tidak diterima dari server")
            store.save(token, result.data.user?.username ?: email)
        }
        return result
    }

    suspend fun register(username: String, email: String, password: String) =
        safeApiCall { api.register(RegisterRequest(username, email, password)) }

    suspend fun logout() = store.clear()
}
