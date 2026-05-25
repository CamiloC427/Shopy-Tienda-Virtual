package com.example.shopy.data.repository

import com.example.shopy.data.model.CartItem
import com.example.shopy.data.model.Product
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class CartRepository {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private fun cartCollection() =
        db.collection("users").document(auth.currentUser?.uid ?: "guest").collection("cart")

    suspend fun addToCart(product: Product) {
        val ref = cartCollection().document(product.id)
        val snap = ref.get().await()
        if (snap.exists()) {
            val current = snap.getLong("quantity") ?: 1
            ref.update("quantity", current + 1).await()
        } else {
            val item = CartItem(
                id = product.id,
                productId = product.id,
                name = product.name,
                price = product.price,
                imageUrl = if (product.images.isNotEmpty()) product.images[0] else "",
                sellerId = product.sellerId
            )
            ref.set(item).await()
        }
    }

    suspend fun removeFromCart(itemId: String) {
        cartCollection().document(itemId).delete().await()
    }

    suspend fun updateQuantity(itemId: String, quantity: Int) {
        if (quantity <= 0) removeFromCart(itemId)
        else cartCollection().document(itemId).update("quantity", quantity).await()
    }
}