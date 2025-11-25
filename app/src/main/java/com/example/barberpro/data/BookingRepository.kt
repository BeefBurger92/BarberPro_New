package com.example.barberpro.data

import com.example.barberpro.model.Booking
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class BookingRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val bookingsCol = firestore.collection("bookings")

    // CREATE
    suspend fun addBooking(booking: Booking): String {
        val docRef = bookingsCol.document()
        val newBooking = booking.copy(id = docRef.id)
        docRef.set(newBooking).await()
        return docRef.id
    }

    // READ ALL (for admin)
    fun getAllBookings(): Flow<List<Booking>> = callbackFlow {
        val listener = bookingsCol.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val bookings = snapshot?.documents?.mapNotNull {
                it.toObject(Booking::class.java)
            } ?: emptyList()
            trySend(bookings)
        }
        awaitClose { listener.remove() }
    }

    // READ by Customer ID
    fun getBookingsByCustomer(customerId: String): Flow<List<Booking>> = callbackFlow {
        val listener = bookingsCol
            .whereEqualTo("customerId", customerId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val bookings = snapshot?.documents?.mapNotNull {
                    it.toObject(Booking::class.java)
                } ?: emptyList()
                trySend(bookings)
            }
        awaitClose { listener.remove() }
    }

    // UPDATE
    suspend fun updateBooking(booking: Booking) {
        bookingsCol.document(booking.id).set(booking).await()
    }

    // DELETE
    suspend fun deleteBooking(bookingId: String) {
        bookingsCol.document(bookingId).delete().await()
    }
}