package com.example.barberpro.model

data class Booking(
    val id: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val capsterId: String = "",
    val capsterName: String = "",
    val bookingDate: String = "",
    val bookingTime: String = "",
    val status: String = "pending",
    val createdAt: Long = System.currentTimeMillis()
)
