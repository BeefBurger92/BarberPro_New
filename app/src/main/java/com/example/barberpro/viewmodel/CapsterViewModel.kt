package com.example.barberpro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barberpro.data.CapsterRepository
import com.example.barberpro.model.Capster
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class CapsterUiState {
    object Idle : CapsterUiState()
    object Loading : CapsterUiState()
    data class Success(val capsters: List<Capster>) : CapsterUiState()
    data class Error(val message: String) : CapsterUiState()
}

class CapsterViewModel(
    private val repo: CapsterRepository = CapsterRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<CapsterUiState>(CapsterUiState.Idle)
    val uiState: StateFlow<CapsterUiState> = _uiState.asStateFlow()

    init {
        loadCapsters()
    }

    fun loadCapsters() {
        viewModelScope.launch {
            _uiState.value = CapsterUiState.Loading
            try {
                repo.getAllCapsters().collect { capsters ->
                    _uiState.value = CapsterUiState.Success(capsters)
                }
            } catch (e: Exception) {
                _uiState.value = CapsterUiState.Error(e.message ?: "Gagal memuat capster")
            }
        }
    }

    fun addCapster(capster: Capster, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                repo.addCapster(capster)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Gagal menambah capster")
            }
        }
    }

    fun updateCapster(capster: Capster, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                repo.updateCapster(capster)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Gagal update capster")
            }
        }
    }

    fun deleteCapster(capsterId: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                repo.deleteCapster(capsterId)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Gagal hapus capster")
            }
        }
    }
}