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

    suspend fun setSaveForLater(id: Int, saved: Boolean) {
        val items = database.cartDao().getCartItemsList()
        val item = items.find { it.id == id }
        if (item != null) {
            database.cartDao().updateCartItem(item.copy(isSavedForLater = saved))
        }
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
        // Clear only active cart items and keep saved items
        val items = database.cartDao().getCartItemsList()
        items.filter { !it.isSavedForLater }.forEach {
            database.cartDao().removeCartItem(it.id)
        }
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

    // --- ADDRESS ACTIONS ---
    val savedAddresses: Flow<List<AddressEntity>> = database.addressDao().getAllAddressesFlow()

    suspend fun insertAddress(address: AddressEntity) {
        if (address.isDefault) {
            if (address.userEmail != null) {
                database.addressDao().clearDefaultAddressesForUser(address.userEmail)
            } else {
                database.addressDao().clearDefaultAddressesForGuest()
            }
        }
        database.addressDao().insertAddress(address)
    }

    suspend fun updateAddress(address: AddressEntity) {
        if (address.isDefault) {
            if (address.userEmail != null) {
                database.addressDao().clearDefaultAddressesForUser(address.userEmail)
            } else {
                database.addressDao().clearDefaultAddressesForGuest()
            }
        }
        database.addressDao().updateAddress(address)
    }

    suspend fun deleteAddress(id: Int) {
        database.addressDao().deleteAddress(id)
    }

    suspend fun setDefaultAddress(id: Int, userEmail: String?) {
        if (userEmail != null) {
            database.addressDao().clearDefaultAddressesForUser(userEmail)
        } else {
            database.addressDao().clearDefaultAddressesForGuest()
        }
        database.addressDao().setDefaultAddress(id)
    }
}
