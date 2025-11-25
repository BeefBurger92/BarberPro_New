package com.example.barberpro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barberpro.data.AuthRepository
import com.example.barberpro.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Status UI untuk auth
sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val user: UserProfile) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel(
    private val repo: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Cek apakah sudah ada user yang tersimpan (on app start)
    fun checkCurrentUser() {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val user = repo.getCurrentUserProfile()
                if (user != null) _uiState.value = AuthUiState.Success(user)
                else _uiState.value = AuthUiState.Idle
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.message ?: "Gagal cek user")
            }
        }
    }

    // Register Customer - sekarang menerima field tambahan
    fun register(
        name: String,
        email: String,
        password: String,
        gender: String? = null,
        address: String? = null,
        phone: String? = null
    ) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val user = repo.register(name, email, password, gender, address, phone)
                _uiState.value = AuthUiState.Success(user)
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.message ?: "Gagal register")
            }
        }
    }

    // Register Admin
    fun registerAdmin(
        name: String,
        email: String,
        password: String
    ) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val user = repo.registerAdmin(name, email, password)
                _uiState.value = AuthUiState.Success(user)
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.message ?: "Gagal register admin")
            }
        }
    }

    // Login
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val user = repo.login(email, password)
                _uiState.value = AuthUiState.Success(user)
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.message ?: "Gagal login")
            }
        }
    }

    fun signOut() {
        repo.signOut()
        _uiState.value = AuthUiState.Idle
    }
}