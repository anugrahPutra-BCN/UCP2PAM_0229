package com.example.ternakku.data.repository

import com.google.gson.JsonParser
import retrofit2.HttpException
import java.io.IOException

sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String, val code: Int? = null) : Resource<Nothing>()
}

/** Menjalankan call API dan mengubah semua kemungkinan error menjadi pesan yang ramah. */
suspend fun <T> safeApiCall(block: suspend () -> T): Resource<T> =
    try {
        Resource.Success(block())
    } catch (e: HttpException) {
        Resource.Error(parseError(e), e.code())
    } catch (e: IOException) {
        Resource.Error("Tidak dapat terhubung ke server. Periksa koneksi / BASE_URL.")
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Terjadi kesalahan tidak terduga")
    }

private fun parseError(e: HttpException): String {
    val raw = try { e.response()?.errorBody()?.string() } catch (_: Exception) { null }
    if (!raw.isNullOrBlank()) {
        try {
            val obj = JsonParser.parseString(raw).asJsonObject
            // Format validasi: { errors: [ { msg: "..." } ] }
            if (obj.has("errors")) {
                val msgs = obj.getAsJsonArray("errors").mapNotNull {
                    it.asJsonObject.get("msg")?.asString
                }
                if (msgs.isNotEmpty()) return msgs.joinToString("\n")
            }
            // Format umum: { message: "..." }
            if (obj.has("message")) return obj.get("message").asString
        } catch (_: Exception) { }
    }
    return when (e.code()) {
        401 -> "Sesi tidak valid, silakan login kembali"
        403 -> "Token tidak valid atau kadaluarsa"
        404 -> "Data tidak ditemukan"
        else -> "Terjadi kesalahan server (${e.code()})"
    }
}
