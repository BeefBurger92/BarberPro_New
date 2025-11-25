package com.example.barberpro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barberpro.data.BookingRepository
import com.example.barberpro.model.Booking
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class BookingUiState {
    object Idle : BookingUiState()
    object Loading : BookingUiState()
    data class Success(val bookings: List<Booking>) : BookingUiState()
    data class Error(val message: String) : BookingUiState()
}

class BookingViewModel(
    private val repo: BookingRepository = BookingRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<BookingUiState>(BookingUiState.Idle)
    val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

    fun loadAllBookings() {
        viewModelScope.launch {
            _uiState.value = BookingUiState.Loading
            try {
                repo.getAllBookings().collect { bookings ->
                    _uiState.value = BookingUiState.Success(bookings)
                }
            } catch (e: Exception) {
                _uiState.value = BookingUiState.Error(e.message ?: "Gagal memuat booking")
            }
        }
    }

    fun loadBookingsByCustomer(customerId: String) {
        viewModelScope.launch {
            _uiState.value = BookingUiState.Loading
            try {
                repo.getBookingsByCustomer(customerId).collect { bookings ->
                    _uiState.value = BookingUiState.Success(bookings)
                }
            } catch (e: Exception) {
                _uiState.value = BookingUiState.Error(e.message ?: "Gagal memuat booking")
            }
        }
    }

    fun addBooking(booking: Booking, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                repo.addBooking(booking)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Gagal menambah booking")
            }
        }
    }

    fun updateBooking(booking: Booking, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                repo.updateBooking(booking)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Gagal update booking")
            }
        }
    }

    fun deleteBooking(bookingId: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                repo.deleteBooking(bookingId)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Gagal hapus booking")
            }
        }
    }
}