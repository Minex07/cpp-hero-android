package com.example.proiect_licenta_cpphero.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proiect_licenta_cpphero.model.LoginRequest
import com.example.proiect_licenta_cpphero.model.RegisterRequest
import com.example.proiect_licenta_cpphero.utils.RetrofitClient
import com.example.proiect_licenta_cpphero.utils.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val api = RetrofitClient.getApiService()
    private val tokenManager = TokenManager(application)

    sealed class AuthState {
        object Idle : AuthState()
        object Loading : AuthState()
        data class Success(val message: String) : AuthState()
        data class Error(val message: String) : AuthState()
    }

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    private val _token = MutableStateFlow<String?>(null)
    val token: StateFlow<String?> = _token

    private val _username = MutableStateFlow<String?>(null)
    val username: StateFlow<String?> = _username

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady

    // La pornirea aplicatiei verificam daca exista un token salvat
    init {
        viewModelScope.launch {
            tokenManager.token.collect { savedToken ->
                _token.value = savedToken
                _isReady.value = true
            }
        }
        viewModelScope.launch {
            tokenManager.username.collect { savedUsername ->
                _username.value = savedUsername
            }
        }
    }

    fun isLoggedIn(): Boolean {
        return _token.value != null
    }

    fun register(username: String, email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val response = api.register(RegisterRequest(username, email, password))
                if (response.isSuccessful) {
                    _authState.value = AuthState.Success("Cont creat cu succes!")
                } else {
                    _authState.value = AuthState.Error("Eroare: ${response.code()}")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Nu s-a putut conecta la server")
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val response = api.login(LoginRequest(email, password))
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        val bearerToken = "Bearer ${body.token}"
                        _token.value = bearerToken
                        _username.value = body.user.username
                        // Salvam pe telefon
                        tokenManager.saveToken(bearerToken, body.user.username)
                        _authState.value = AuthState.Success("Login reusit!")
                    }
                } else {
                    _authState.value = AuthState.Error("Email sau parola incorecte")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Nu s-a putut conecta la server")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            tokenManager.clearToken()
            _token.value = null
            _username.value = null
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}