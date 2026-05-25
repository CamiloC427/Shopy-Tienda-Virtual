package com.example.shopy.data.model

data class Order(
    val id: String = "",
    val buyerId: String = "",
    val sellerId: String = "",
    val items: List<CartItem> = emptyList(),
    val total: Double = 0.0,
    val status: String = "PENDIENTE",
    val address: String = "",
    val createdAt: Long = System.currentTimeMillis()
)