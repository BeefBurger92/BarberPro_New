package com.example.barberpro.model

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "customer",
    val gender: String? = null,
    val address: String? = null,
    val phone: String? = null
)
