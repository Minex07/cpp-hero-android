package com.example.proiect_licenta_cpphero.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proiect_licenta_cpphero.model.ChangeUsernameRequest
import com.example.proiect_licenta_cpphero.utils.RetrofitClient
import com.example.proiect_licenta_cpphero.utils.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val api = RetrofitClient.getApiService()
    private val tokenManager = TokenManager(application)

    sealed class SettingsState {
        object Idle : SettingsState()
        object Loading : SettingsState()
        data class Success(val message: String) : SettingsState()
        data class Error(val message: String) : SettingsState()
    }

    private val _settingsState = MutableStateFlow<SettingsState>(SettingsState.Idle)
    val settingsState: StateFlow<SettingsState> = _settingsState

    fun changeUsername(newUsername: String) {
        viewModelScope.launch {
            _settingsState.value = SettingsState.Loading
            try {
                val token = tokenManager.token.first() ?: return@launch
                val response = api.changeUsername(
                    token = token,
                    request = ChangeUsernameRequest(newUsername)
                )
                if (response.isSuccessful) {
                    _settingsState.value = SettingsState.Success("Username schimbat cu succes!")
                } else {
                    _settingsState.value = SettingsState.Error("Username-ul există deja")
                }
            } catch (e: Exception) {
                _settingsState.value = SettingsState.Error("Nu s-a putut conecta la server")
            }
        }
    }

    fun resetState() {
        _settingsState.value = SettingsState.Idle
    }
}