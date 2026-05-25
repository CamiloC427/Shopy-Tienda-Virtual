package com.example.shopy.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shopy.data.model.Product
import com.example.shopy.data.repository.ProductRepository
import kotlinx.coroutines.launch

class ProductViewModel : ViewModel() {

    private val repository = ProductRepository()

    private val _products = MutableLiveData<List<Product>>()
    val products: LiveData<List<Product>> = _products

    private val _productState = MutableLiveData<ProductState>()
    val productState: LiveData<ProductState> = _productState

    fun loadProducts() {
        _productState.value = ProductState.Loading
        viewModelScope.launch {
            val result = repository.getProducts()
            if (result.isSuccess) {
                _products.value = result.getOrNull() ?: emptyList()
                _productState.value = ProductState.Success
            } else {
                _productState.value = ProductState.Error(
                    result.exceptionOrNull()?.message ?: "Error"
                )
            }
        }
    }

    fun createProduct(product: Product) {
        viewModelScope.launch {
            _productState.value = ProductState.Loading
            val result = repository.createProduct(product)
            _productState.value = if (result.isSuccess) {
                loadProducts()
                ProductState.Success
            } else {
                ProductState.Error(result.exceptionOrNull()?.message ?: "Error")
            }
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch {
            val result = repository.updateProduct(product)
            if (result.isSuccess) loadProducts()
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            val result = repository.deleteProduct(productId)
            if (result.isSuccess) loadProducts()
        }
    }

    fun loadProductsBySeller(sellerId: String) {
        viewModelScope.launch {
            val result = repository.getProductsBySeller(sellerId)
            if (result.isSuccess) {
                _products.value = result.getOrNull() ?: emptyList()
            }
        }
    }
}

sealed class ProductState {
    object Loading : ProductState()
    object Success : ProductState()
    data class Error(val message: String) : ProductState()
}