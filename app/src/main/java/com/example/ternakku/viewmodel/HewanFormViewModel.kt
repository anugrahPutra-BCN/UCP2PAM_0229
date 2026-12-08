package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.data.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanFormState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia",
    val isLoading: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false
)

class HewanFormViewModel(
    private val id: Int?,
    private val repo: HewanRepository,
    private val auth: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HewanFormState())
    val state: StateFlow<HewanFormState> = _state.asStateFlow()

    val isEdit get() = id != null

    init {
        if (id != null) viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            when (val r = repo.getById(id)) {
                is Resource.Success -> _state.update {
                    it.copy(
                        isLoading = false,
                        nama = r.data.nama,
                        jenis = r.data.jenis,
                        tanggalLahir = r.data.tanggalLahir?.take(10) ?: "",
                        harga = r.data.harga.toString(),
                        status = r.data.status
                    )
                }
                is Resource.Error -> {
                    if (r.code == 401 || r.code == 403) auth.logout()
                    _state.update { it.copy(isLoading = false, error = r.message) }
                }
            }
        }
    }

    fun onNama(v: String) = _state.update { it.copy(nama = v, error = null) }
    fun onJenis(v: String) = _state.update { it.copy(jenis = v, error = null) }
    fun onTanggal(v: String) = _state.update { it.copy(tanggalLahir = v, error = null) }
    fun onHarga(v: String) = _state.update { it.copy(harga = v.filter(Char::isDigit), error = null) }
    fun onStatus(v: String) = _state.update { it.copy(status = v, error = null) }

    fun save() {
        val s = _state.value
        val harga = s.harga.toIntOrNull()
        val err = when {
            s.nama.isBlank() -> "Nama hewan wajib diisi"
            s.jenis.isBlank() -> "Jenis hewan wajib diisi"
            s.tanggalLahir.isBlank() -> "Tanggal lahir wajib diisi (YYYY-MM-DD)"
            harga == null || harga <= 0 -> "Harga harus berupa angka lebih dari 0"
            else -> null
        }
        if (err != null) {
            _state.update { it.copy(error = err) }
            return
        }
        val req = HewanRequest(s.nama.trim(), s.jenis.trim(), s.tanggalLahir, harga!!, s.status)
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val r = if (id == null) repo.create(req) else repo.update(id, req)
            when (r) {
                is Resource.Success -> _state.update { it.copy(isLoading = false, saved = true) }
                is Resource.Error -> {
                    if (r.code == 401 || r.code == 403) auth.logout()
                    _state.update { it.copy(isLoading = false, error = r.message) }
                }
            }
        }
    }
}
