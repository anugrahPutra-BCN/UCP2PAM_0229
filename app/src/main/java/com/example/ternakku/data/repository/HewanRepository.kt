package com.example.ternakku.data.repository

import com.example.ternakku.data.model.*
import com.example.ternakku.data.remote.ApiService

class HewanRepository(private val api: ApiService) {
    suspend fun getAll() = safeApiCall { api.getHewan().data.orEmpty() }

    suspend fun getById(id: Int) = safeApiCall {
        api.getHewanById(id).data ?: throw IllegalStateException("Data kosong")
    }

    suspend fun create(req: HewanRequest) = safeApiCall { api.createHewan(req) }

    suspend fun update(id: Int, req: HewanRequest) = safeApiCall { api.updateHewan(id, req) }

    suspend fun delete(id: Int) = safeApiCall { api.deleteHewan(id) }
}
