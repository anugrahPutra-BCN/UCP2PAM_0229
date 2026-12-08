package com.example.ternakku.data.remote

import com.example.ternakku.data.model.*
import retrofit2.http.*

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): RegisterResponse

    @GET("hewan")
    suspend fun getHewan(): ApiResponse<List<Hewan>>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): ApiResponse<Hewan>

    @POST("hewan")
    suspend fun createHewan(@Body body: HewanRequest): ApiResponse<Hewan>

    @PUT("hewan/{id}")
    suspend fun updateHewan(@Path("id") id: Int, @Body body: HewanRequest): ApiResponse<Hewan>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): MessageResponse
}
