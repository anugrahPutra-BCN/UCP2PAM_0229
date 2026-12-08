package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.data.repository.Resource
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class HewanListState(
    val isLoading: Boolean = false,
    val items: List<Hewan> = emptyList(),
    val query: String = "",
    val error: String? = null
) {
    /** S pada CRUDS = Search (filter nama / jenis / status) */
    val filtered: List<Hewan>
        get() = if (query.isBlank()) items else items.filter {
            it.nama.contains(query, true) || it.jenis.contains(query, true) ||
                it.status.contains(query, true)
        }
}

class HewanViewModel(
    private val repo: HewanRepository,
    private val auth: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HewanListState())
    val state: StateFlow<HewanListState> = _state.asStateFlow()

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()


    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val r = repo.getAll()) {
                is Resource.Success -> _state.update { it.copy(isLoading = false, items = r.data) }
                is Resource.Error -> {
                    handleAuthError(r.code)
                    _state.update { it.copy(isLoading = false, error = r.message) }
                }
            }
        }
    }

    fun onQueryChange(q: String) = _state.update { it.copy(query = q) }

    fun delete(id: Int) {
        viewModelScope.launch {
            when (val r = repo.delete(id)) {
                is Resource.Success -> {
                    _state.update { s -> s.copy(items = s.items.filterNot { it.id == id }) }
                    _messages.send(r.data.message ?: "Data berhasil dihapus")
                }
                is Resource.Error -> {
                    handleAuthError(r.code)
                    _messages.send(r.message)
                }
            }
        }
    }

    private suspend fun handleAuthError(code: Int?) {
        // Token tidak valid / kadaluarsa -> paksa logout, NavGraph otomatis ke Login
        if (code == 401 || code == 403) auth.logout()
    }
}
