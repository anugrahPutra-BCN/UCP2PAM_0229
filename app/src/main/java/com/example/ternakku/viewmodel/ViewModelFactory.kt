package com.example.ternakku.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ternakku.data.local.TokenStore
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository

/** Dependency container sederhana (manual DI). */
class AppContainer(context: Context) {
    private val tokenStore = TokenStore(context.applicationContext)
    private val api = RetrofitClient.create(tokenStore)
    val authRepository = AuthRepository(api, tokenStore)
    val hewanRepository = HewanRepository(api)
}

class ViewModelFactory(
    private val container: AppContainer,
    private val hewanId: Int? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(AuthViewModel::class.java) ->
            AuthViewModel(container.authRepository) as T
        modelClass.isAssignableFrom(HewanViewModel::class.java) ->
            HewanViewModel(container.hewanRepository, container.authRepository) as T
        modelClass.isAssignableFrom(HewanFormViewModel::class.java) ->
            HewanFormViewModel(hewanId, container.hewanRepository, container.authRepository) as T
        else -> throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
    }
}
