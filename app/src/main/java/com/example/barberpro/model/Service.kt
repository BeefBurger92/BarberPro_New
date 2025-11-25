package com.example.barberpro.model

data class Service(
    val id: String = "",
    val name: String = "",
    val category: String = "", // Man/Women
    val duration: String = "45 Menit", // atau 60 Menit
    val price: String = "Rp. 100.000",
    val photoUrl: String = "",
    val capsterId: String = "",
    val capsterName: String = ""
)