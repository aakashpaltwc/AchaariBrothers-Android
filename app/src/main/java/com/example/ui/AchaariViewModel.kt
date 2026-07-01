package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class AchaariViewModel(private val repository: AchaariRepository) : ViewModel() {

    // --- SEARCH & FILTER STATE ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory = _selectedCategory.asStateFlow()

    // --- SELECTED PRODUCT FOR DETAILS SCREEN ---
    private val _selectedProduct = MutableStateFlow<Product?>(null)
    val selectedProduct = _selectedProduct.asStateFlow()

    // --- CART ITEMS WITH DETAILS ---
    val cartWithDetails: StateFlow<List<CartItemWithDetails>> = repository.cartItems
        .map { cartItems ->
            cartItems.mapNotNull { cartItem ->
                val product = ProductCatalog.getProductById(cartItem.productId)
                if (product != null) {
                    val optIndex = product.weightOptions.indexOf(cartItem.weightOption).coerceAtLeast(0)
                    val multiplier = product.priceMultipliers.getOrNull(optIndex) ?: 1.0
                    val itemPrice = product.basePrice * multiplier
                    CartItemWithDetails(cartItem, product, itemPrice)
                } else {
                    null
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- CART CALCULATIONS ---
    val subtotal: StateFlow<Double> = cartWithDetails.map { items ->
        items.sumOf { it.itemPrice * it.item.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val gstAmount: StateFlow<Double> = subtotal.map { sub ->
        sub * 0.05 // 5% GST for food items
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    private val _appliedCoupon = MutableStateFlow<String?>(null)
    val appliedCoupon = _appliedCoupon.asStateFlow()

    val couponDiscount: StateFlow<Double> = combine(subtotal, _appliedCoupon) { sub, coupon ->
        if (sub == 0.0 || coupon == null) 0.0
        else {
            when (coupon.uppercase()) {
                "ACHAARI10" -> sub * 0.10
                "FESTIVE25" -> sub * 0.25
                "NAMASTE50" -> if (sub >= 150.0) 50.0 else 0.0
                else -> 0.0
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val deliveryFee: StateFlow<Double> = combine(subtotal, _appliedCoupon) { sub, coupon ->
        if (sub == 0.0 || sub >= 500.0 || coupon?.uppercase() == "FREEGHEE") 0.0 else 49.0 // Free delivery above 500 or with FREEGHEE coupon
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val finalTotal: StateFlow<Double> = combine(subtotal, gstAmount, deliveryFee, couponDiscount) { sub, gst, deliv, disc ->
        val sum = sub + gst + deliv - disc
        if (sum < 0.0) 0.0 else sum
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun applyCoupon(code: String) {
        _appliedCoupon.value = code
    }

    fun removeCoupon() {
        _appliedCoupon.value = null
    }

    // --- WISHLIST / FAVORITES ---
    val favorites: StateFlow<List<Product>> = repository.favoriteItems
        .map { favItems ->
            favItems.mapNotNull { favItem ->
                ProductCatalog.getProductById(favItem.productId)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- ORDER HISTORY ---
    val orders: StateFlow<List<OrderEntity>> = repository.orderHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- AUTHENTICATION STATE ---
    private val _loggedInUser = MutableStateFlow<UserEntity?>(null)
    val loggedInUser = _loggedInUser.asStateFlow()

    private val _loginEmail = MutableStateFlow("")
    val loginEmail = _loginEmail.asStateFlow()

    private val _loginPassword = MutableStateFlow("")
    val loginPassword = _loginPassword.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError = _loginError.asStateFlow()

    private val _signupName = MutableStateFlow("")
    val signupName = _signupName.asStateFlow()

    private val _signupEmail = MutableStateFlow("")
    val signupEmail = _signupEmail.asStateFlow()

    private val _signupPhone = MutableStateFlow("")
    val signupPhone = _signupPhone.asStateFlow()

    private val _signupAddress = MutableStateFlow("")
    val signupAddress = _signupAddress.asStateFlow()

    private val _signupPassword = MutableStateFlow("")
    val signupPassword = _signupPassword.asStateFlow()

    private val _signupError = MutableStateFlow<String?>(null)
    val signupError = _signupError.asStateFlow()

    // --- CHECKOUT FORM STATE ---
    private val _customerName = MutableStateFlow("")
    val customerName = _customerName.asStateFlow()

    private val _customerPhone = MutableStateFlow("")
    val customerPhone = _customerPhone.asStateFlow()

    private val _customerAddress = MutableStateFlow("")
    val customerAddress = _customerAddress.asStateFlow()

    private val _paymentMethod = MutableStateFlow("Cash on Delivery (COD)")
    val paymentMethod = _paymentMethod.asStateFlow()

    // --- DIALOGS, CONFIRMATION & ORDER SUCCESS STATES ---
    private val _lastPlacedOrderId = MutableStateFlow<String?>(null)
    val lastPlacedOrderId = _lastPlacedOrderId.asStateFlow()

    private val _showOrderSuccessDialog = MutableStateFlow(false)
    val showOrderSuccessDialog = _showOrderSuccessDialog.asStateFlow()

    // --- CONTACT SUPPORT STATE ---
    private val _supportName = MutableStateFlow("")
    val supportName = _supportName.asStateFlow()
    private val _supportEmail = MutableStateFlow("")
    val supportEmail = _supportEmail.asStateFlow()
    private val _supportInquiryType = MutableStateFlow("General Feedback")
    val supportInquiryType = _supportInquiryType.asStateFlow()
    private val _supportMessage = MutableStateFlow("")
    val supportMessage = _supportMessage.asStateFlow()
    private val _supportSuccessMessage = MutableStateFlow<String?>(null)
    val supportSuccessMessage = _supportSuccessMessage.asStateFlow()

    // --- CORE BUSINESS ACTIONS ---

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun selectProduct(product: Product?) {
        _selectedProduct.value = product
    }

    fun addToCart(product: Product, quantity: Int, weightOption: String) {
        viewModelScope.launch {
            repository.addToCart(product.id, quantity, weightOption)
        }
    }

    fun updateCartQuantity(cartId: Int, newQuantity: Int) {
        viewModelScope.launch {
            repository.updateCartItemQuantity(cartId, newQuantity)
        }
    }

    fun removeCartItem(cartId: Int) {
        viewModelScope.launch {
            repository.removeCartItem(cartId)
        }
    }

    fun toggleFavorite(product: Product) {
        viewModelScope.launch {
            val isFav = favorites.value.any { it.id == product.id }
            repository.toggleFavorite(product.id, isFav)
        }
    }

    // Form updates
    fun updateCheckoutName(value: String) { _customerName.value = value }
    fun updateCheckoutPhone(value: String) { _customerPhone.value = value }
    fun updateCheckoutAddress(value: String) { _customerAddress.value = value }
    fun updatePaymentMethod(value: String) { _paymentMethod.value = value }

    fun updateSupportName(value: String) { _supportName.value = value }
    fun updateSupportEmail(value: String) { _supportEmail.value = value }
    fun updateSupportInquiryType(value: String) { _supportInquiryType.value = value }
    fun updateSupportMessage(value: String) { _supportMessage.value = value }

    fun submitSupportInquiry() {
        if (_supportName.value.isBlank() || _supportMessage.value.isBlank()) return
        
        viewModelScope.launch {
            // Simulate saving or sending inquiry
            _supportSuccessMessage.value = "Thank you, ${_supportName.value}! Your inquiry about '${_supportInquiryType.value}' has been received. Our team will get back to you shortly."
            // Reset message fields
            _supportMessage.value = ""
        }
    }

    fun clearSupportSuccess() {
        _supportSuccessMessage.value = null
    }

    // Checkout execution
    fun executeCheckout() {
        if (_customerName.value.isBlank() || _customerPhone.value.isBlank() || _customerAddress.value.isBlank()) return
        
        viewModelScope.launch {
            val items = cartWithDetails.value
            if (items.isEmpty()) return@launch

            val orderId = "AB-" + UUID.randomUUID().toString().take(6).uppercase()
            val summary = items.joinToString(", ") { "${it.product.name} (${it.item.weightOption} x ${it.item.quantity})" }
            val amount = finalTotal.value

            val newOrder = OrderEntity(
                orderId = orderId,
                timestamp = System.currentTimeMillis(),
                totalAmount = amount,
                itemsSummary = summary,
                status = "Order Placed",
                customerName = _customerName.value,
                address = _customerAddress.value,
                phone = _customerPhone.value,
                paymentMethod = _paymentMethod.value,
                userEmail = _loggedInUser.value?.email
            )

            repository.placeOrder(newOrder)

            _lastPlacedOrderId.value = orderId
            _showOrderSuccessDialog.value = true

            // Clean form state
            _customerName.value = ""
            _customerPhone.value = ""
            _customerAddress.value = ""
        }
    }

    fun updateOrderStatus(orderId: String, status: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, status)
        }
    }

    fun dismissSuccessDialog() {
        _showOrderSuccessDialog.value = false
        _lastPlacedOrderId.value = null
    }

    // --- AUTHENTICATION ACTIONS ---
    fun updateLoginEmail(value: String) { _loginEmail.value = value }
    fun updateLoginPassword(value: String) { _loginPassword.value = value }
    fun clearLoginError() { _loginError.value = null }

    fun updateSignupName(value: String) { _signupName.value = value }
    fun updateSignupEmail(value: String) { _signupEmail.value = value }
    fun updateSignupPhone(value: String) { _signupPhone.value = value }
    fun updateSignupAddress(value: String) { _signupAddress.value = value }
    fun updateSignupPassword(value: String) { _signupPassword.value = value }
    fun clearSignupError() { _signupError.value = null }

    fun login() {
        val email = _loginEmail.value.trim()
        val password = _loginPassword.value
        if (email.isBlank() || password.isBlank()) {
            _loginError.value = "Please enter both email and password."
            return
        }
        viewModelScope.launch {
            val user = repository.getUserByEmail(email)
            if (user == null) {
                _loginError.value = "User not found. Please sign up."
            } else if (user.passwordHash != password) {
                _loginError.value = "Incorrect password. Please try again."
            } else {
                _loggedInUser.value = user
                _loginError.value = null
                // Prefill checkout details
                _customerName.value = user.name
                _customerPhone.value = user.phone
                _customerAddress.value = user.address
                
                // Clear login fields
                _loginEmail.value = ""
                _loginPassword.value = ""
            }
        }
    }

    fun signup() {
        val name = _signupName.value.trim()
        val email = _signupEmail.value.trim()
        val phone = _signupPhone.value.trim()
        val address = _signupAddress.value.trim()
        val password = _signupPassword.value
        
        if (name.isBlank() || email.isBlank() || phone.isBlank() || address.isBlank() || password.isBlank()) {
            _signupError.value = "All fields are mandatory."
            return
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _signupError.value = "Please enter a valid email address."
            return
        }

        viewModelScope.launch {
            val existing = repository.getUserByEmail(email)
            if (existing != null) {
                _signupError.value = "Account with this email already exists."
                return@launch
            }

            val newUser = UserEntity(
                email = email,
                name = name,
                phone = phone,
                address = address,
                passwordHash = password
            )
            repository.insertUser(newUser)
            _loggedInUser.value = newUser
            _signupError.value = null
            
            // Prefill checkout details
            _customerName.value = name
            _customerPhone.value = phone
            _customerAddress.value = address

            // Reset signup form
            _signupName.value = ""
            _signupEmail.value = ""
            _signupPhone.value = ""
            _signupAddress.value = ""
            _signupPassword.value = ""
        }
    }

    fun changePassword(oldPass: String, newPass: String, onResult: (Boolean, String) -> Unit) {
        val user = _loggedInUser.value ?: return
        if (user.passwordHash != oldPass) {
            onResult(false, "Incorrect current password.")
            return
        }
        if (newPass.length < 4) {
            onResult(false, "Password must be at least 4 characters.")
            return
        }
        viewModelScope.launch {
            val updatedUser = user.copy(passwordHash = newPass)
            repository.insertUser(updatedUser)
            _loggedInUser.value = updatedUser
            onResult(true, "Password changed successfully!")
        }
    }

    fun updatePhoneNumber(newPhone: String, onResult: (Boolean, String) -> Unit) {
        val user = _loggedInUser.value ?: return
        if (newPhone.length != 10 || !newPhone.all { it.isDigit() }) {
            onResult(false, "Phone number must be exactly 10 digits.")
            return
        }
        viewModelScope.launch {
            val updatedUser = user.copy(phone = newPhone)
            repository.insertUser(updatedUser)
            _loggedInUser.value = updatedUser
            _customerPhone.value = newPhone
            onResult(true, "Phone number updated successfully!")
        }
    }

    fun updateProfilePicture(avatarUrlOrName: String) {
        val user = _loggedInUser.value ?: return
        viewModelScope.launch {
            val updatedUser = user.copy(profilePicUrl = avatarUrlOrName)
            repository.insertUser(updatedUser)
            _loggedInUser.value = updatedUser
        }
    }

    fun updateProfileAddress(newAddress: String, onResult: (Boolean, String) -> Unit) {
        val user = _loggedInUser.value ?: return
        if (newAddress.isBlank()) {
            onResult(false, "Address cannot be blank.")
            return
        }
        viewModelScope.launch {
            val updatedUser = user.copy(address = newAddress)
            repository.insertUser(updatedUser)
            _loggedInUser.value = updatedUser
            _customerAddress.value = newAddress
            onResult(true, "Address updated successfully!")
        }
    }

    fun logout() {
        _loggedInUser.value = null
        // Clear checkout fields
        _customerName.value = ""
        _customerPhone.value = ""
        _customerAddress.value = ""
    }
}

// Wrapper class for rich cart rendering
data class CartItemWithDetails(
    val item: CartItem,
    val product: Product,
    val itemPrice: Double
)

class AchaariViewModelFactory(private val repository: AchaariRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AchaariViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AchaariViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
