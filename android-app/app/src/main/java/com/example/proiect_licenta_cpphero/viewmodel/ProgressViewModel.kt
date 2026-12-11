package com.example.proiect_licenta_cpphero.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proiect_licenta_cpphero.model.StatsResponse
import com.example.proiect_licenta_cpphero.utils.RetrofitClient
import com.example.proiect_licenta_cpphero.utils.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ProgressViewModel(application: Application) : AndroidViewModel(application) {

    private val api = RetrofitClient.getApiService()
    private val tokenManager = TokenManager(application)

    private val _stats = MutableStateFlow<StatsResponse?>(null)
    val stats: StateFlow<StatsResponse?> = _stats

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun loadStats() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val token = tokenManager.token.first() ?: return@launch
                val response = api.getStats(token)
                if (response.isSuccessful) {
                    _stats.value = response.body()
                }
            } catch (e: Exception) {
                // Eroare de retea — stats raman null
            } finally {
                _isLoading.value = false
            }
        }
    }
}