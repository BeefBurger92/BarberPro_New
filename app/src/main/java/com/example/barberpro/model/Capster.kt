package com.example.barberpro.model

data class Capster(
    val id: String = "",
    val name: String = "",
    val photoUrl: String = "",
    val availableDays: List<String> = emptyList(),
    val workHours: String = "09:00 - 17:00",
    val createdAt: Long = System.currentTimeMillis()
)