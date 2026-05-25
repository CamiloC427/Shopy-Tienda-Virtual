package com.example.shopy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shopy.data.model.CartItem
import com.example.shopy.data.model.Product
import com.example.shopy.data.repository.CartRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CartViewModel : ViewModel() {
    private val repo = CartRepository()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems

    private val _total = MutableStateFlow(0.0)
    val total: StateFlow<Double> = _total

    fun addToCart(product: Product) = viewModelScope.launch {
        repo.addToCart(product)
    }

    fun removeItem(itemId: String) = viewModelScope.launch {
        repo.removeFromCart(itemId)
        _cartItems.value = _cartItems.value.filter { it.id != itemId }
        _total.value = _cartItems.value.sumOf { it.price * it.quantity }
    }

    fun updateQuantity(itemId: String, quantity: Int) = viewModelScope.launch {
        repo.updateQuantity(itemId, quantity)
        _cartItems.value = _cartItems.value.map {
            if (it.id == itemId) it.copy(quantity = quantity) else it
        }.filter { it.quantity > 0 }
        _total.value = _cartItems.value.sumOf { it.price * it.quantity }
    }
}