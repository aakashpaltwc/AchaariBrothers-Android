package com.example.data

import kotlinx.coroutines.flow.Flow

class AchaariRepository(private val database: AppDatabase) {
    val cartItems: Flow<List<CartItem>> = database.cartDao().getCartItemsFlow()
    val favoriteItems: Flow<List<FavoriteItem>> = database.favoriteDao().getFavoriteItemsFlow()
    val orderHistory: Flow<List<OrderEntity>> = database.orderDao().getAllOrdersFlow()

    // --- CART ACTIONS ---
    suspend fun addToCart(productId: String, quantity: Int, weightOption: String) {
        val existingItem = database.cartDao().getCartItem(productId, weightOption)
        if (existingItem != null) {
            database.cartDao().updateCartItem(existingItem.copy(quantity = existingItem.quantity + quantity))
        } else {
            database.cartDao().addToCart(CartItem(productId = productId, quantity = quantity, weightOption = weightOption))
        }
    }

    suspend fun updateCartItemQuantity(id: Int, quantity: Int) {
        if (quantity <= 0) {
            database.cartDao().removeCartItem(id)
        } else {
            val items = database.cartDao().getCartItemsList()
            val item = items.find { it.id == id }
            if (item != null) {
                database.cartDao().updateCartItem(item.copy(quantity = quantity))
            }
        }
    }

    suspend fun removeCartItem(id: Int) {
        database.cartDao().removeCartItem(id)
    }

    suspend fun clearCart() {
        database.cartDao().clearCart()
    }

    // --- FAVORITES ACTIONS ---
    suspend fun toggleFavorite(productId: String, isCurrentlyFavorite: Boolean) {
        if (isCurrentlyFavorite) {
            database.favoriteDao().removeFavorite(productId)
        } else {
            database.favoriteDao().addFavorite(FavoriteItem(productId = productId))
        }
    }

    // --- ORDER ACTIONS ---
    suspend fun placeOrder(order: OrderEntity) {
        database.orderDao().insertOrder(order)
        database.cartDao().clearCart()
    }

    suspend fun updateOrderStatus(orderId: String, status: String) {
        database.orderDao().updateOrderStatus(orderId, status)
    }

    // --- USER ACTIONS ---
    suspend fun getUserByEmail(email: String): UserEntity? {
        return database.userDao().getUserByEmail(email)
    }

    suspend fun insertUser(user: UserEntity) {
        database.userDao().insertUser(user)
    }
}
