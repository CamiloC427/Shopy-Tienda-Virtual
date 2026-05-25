package com.example.shopy.data.model

data class Product(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val stock: Int = 0,
    val category: String = "",
    val images: List<String> = emptyList(),
    val sellerId: String = "",
    val isActive: Boolean = true
)