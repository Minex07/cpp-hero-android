package com.example.proiect_licenta_cpphero.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proiect_licenta_cpphero.model.LeaderboardEntry
import com.example.proiect_licenta_cpphero.utils.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LeaderboardViewModel(application: Application) : AndroidViewModel(application) {

    private val api = RetrofitClient.getApiService()

    private val _entries = MutableStateFlow<List<LeaderboardEntry>>(emptyList())
    val entries: StateFlow<List<LeaderboardEntry>> = _entries

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun loadLeaderboard() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = api.getLeaderboard()
                if (response.isSuccessful) {
                    _entries.value = response.body() ?: emptyList()
                }
            } catch (e: Exception) {
                // Eroare de retea — lista ramane goala
            } finally {
                _isLoading.value = false
            }
        }
    }
}