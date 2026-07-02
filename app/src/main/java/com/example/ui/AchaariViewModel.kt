package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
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

    // --- RECENTLY VIEWED PRODUCTS STATE ---
    private val _recentlyViewed = MutableStateFlow<List<Product>>(
        listOfNotNull(
            ProductCatalog.getProductById("p_gaon_ghee"),
            ProductCatalog.getProductById("p_jaggery_masala")
        )
    )
    val recentlyViewed = _recentlyViewed.asStateFlow()

    // --- DELIVERY AVAILABILITY STATE ---
    private val _pincode = MutableStateFlow("")
    val pincode = _pincode.asStateFlow()

    private val _deliveryInfo = MutableStateFlow<DeliveryInfo?>(null)
    val deliveryInfo = _deliveryInfo.asStateFlow()

    private val _isCheckingDelivery = MutableStateFlow(false)
    val isCheckingDelivery = _isCheckingDelivery.asStateFlow()

    private val _deliveryError = MutableStateFlow<String?>(null)
    val deliveryError = _deliveryError.asStateFlow()

    // --- REUSABLE PRODUCT CUSTOMER REVIEWS STATE ---
    private val _productReviews = MutableStateFlow<Map<String, List<CustomerReview>>>(emptyMap())
    val productReviews = _productReviews.asStateFlow()

    private val _isReviewSubmitting = MutableStateFlow(false)
    val isReviewSubmitting = _isReviewSubmitting.asStateFlow()

    fun submitReview(
        productId: String,
        userName: String,
        rating: Int,
        title: String,
        reviewText: String,
        imageUrls: List<String> = emptyList()
    ) {
        viewModelScope.launch {
            _isReviewSubmitting.value = true
            kotlinx.coroutines.delay(1200) // Simulated network delay for premium feel
            
            val currentMap = _productReviews.value.toMutableMap()
            val list = currentMap[productId]?.toMutableList() ?: mutableListOf()
            
            val newReview = CustomerReview(
                id = "r_" + UUID.randomUUID().toString().take(6),
                productId = productId,
                userName = userName.ifBlank { "Verified Buyer" },
                rating = rating,
                title = title.ifBlank { "Authentic Flavor" },
                reviewText = reviewText,
                date = "Today",
                verifiedPurchase = true,
                imageUrls = imageUrls
            )
            
            list.add(0, newReview) // Add to top
            currentMap[productId] = list
            _productReviews.value = currentMap
            _isReviewSubmitting.value = false
        }
    }

    fun toggleHelpful(productId: String, reviewId: String) {
        val currentMap = _productReviews.value.toMutableMap()
        val list = currentMap[productId]?.map { review ->
            if (review.id == reviewId) {
                if (review.isHelpfulClicked) {
                    review.copy(
                        helpfulCount = (review.helpfulCount - 1).coerceAtLeast(0),
                        isHelpfulClicked = false
                    )
                } else {
                    review.copy(
                        helpfulCount = review.helpfulCount + 1,
                        isHelpfulClicked = true
                    )
                }
            } else {
                review
            }
        } ?: emptyList()
        currentMap[productId] = list
        _productReviews.value = currentMap
    }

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

    val activeCartWithDetails: StateFlow<List<CartItemWithDetails>> = cartWithDetails
        .map { list -> list.filter { !it.item.isSavedForLater } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedForLaterWithDetails: StateFlow<List<CartItemWithDetails>> = cartWithDetails
        .map { list -> list.filter { it.item.isSavedForLater } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun applyCoupon(code: String) {
        _appliedCoupon.value = code
    }

    fun removeCoupon() {
        _appliedCoupon.value = null
    }

    fun setSaveForLater(cartId: Int, saved: Boolean) {
        viewModelScope.launch {
            repository.setSaveForLater(cartId, saved)
        }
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

    val savedAddresses: StateFlow<List<AddressEntity>> = repository.savedAddresses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedAddressId = MutableStateFlow<Int?>(null)
    val selectedAddressId = _selectedAddressId.asStateFlow()

    // Additional checkout options
    private val _deliveryDate = MutableStateFlow("")
    val deliveryDate = _deliveryDate.asStateFlow()

    private val _deliveryTimeSlot = MutableStateFlow("08:00 AM - 11:00 AM (Early Morning)")
    val deliveryTimeSlot = _deliveryTimeSlot.asStateFlow()

    private val _isExpress = MutableStateFlow(false)
    val isExpress = _isExpress.asStateFlow()

    private val _isGstInvoiceEnabled = MutableStateFlow(false)
    val isGstInvoiceEnabled = _isGstInvoiceEnabled.asStateFlow()

    private val _gstNumber = MutableStateFlow("")
    val gstNumber = _gstNumber.asStateFlow()

    private val _deliveryInstructions = MutableStateFlow("")
    val deliveryInstructions = _deliveryInstructions.asStateFlow()

    // --- CART CALCULATIONS ---
    val subtotal: StateFlow<Double> = activeCartWithDetails.map { items ->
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

    val deliveryFee: StateFlow<Double> = combine(subtotal, _appliedCoupon, _isExpress) { sub, coupon, express ->
        if (sub == 0.0) 0.0
        else {
            val baseFee = if (sub >= 500.0 || coupon?.uppercase() == "FREEGHEE") 0.0 else 49.0
            if (express) baseFee + 99.0 else baseFee
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val finalTotal: StateFlow<Double> = combine(subtotal, gstAmount, deliveryFee, couponDiscount) { sub, gst, deliv, disc ->
        val sum = sub + gst + deliv - disc
        if (sum < 0.0) 0.0 else sum
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    init {
        // Pre-populate reviews
        val reviewsMap = mutableMapOf<String, List<CustomerReview>>()
        
        // p_mango
        reviewsMap["p_mango"] = listOf(
            CustomerReview(
                id = "r_m1",
                productId = "p_mango",
                userName = "Aarav Sharma",
                rating = 5,
                title = "Absolute perfection! Tastes like Daadi's home recipe",
                reviewText = "I have tried so many store-bought pickles but this one is completely different. The raw mangoes are chunks of joy and the cold-pressed mustard oil flavor with whole roasted fennel is out of this world. Highly, highly recommended!",
                date = "June 28, 2026",
                verifiedPurchase = true,
                helpfulCount = 42,
                imageUrls = listOf("https://images.unsplash.com/photo-1589135303604-b93b8c7a2849?auto=format&fit=crop&q=80&w=300")
            ),
            CustomerReview(
                id = "r_m2",
                productId = "p_mango",
                userName = "Priya Patel",
                rating = 5,
                title = "Authentic sun-dried texture",
                reviewText = "You can tell these were actually sun-dried and not made in some fast industrial dryer. The mango peel is perfectly soft yet chewy. Not overly salted, spices are perfectly balanced. Direct purchase from now on!",
                date = "June 20, 2026",
                verifiedPurchase = true,
                helpfulCount = 18,
                imageUrls = listOf("https://images.unsplash.com/photo-1596797038530-2c107229654b?auto=format&fit=crop&q=80&w=300")
            ),
            CustomerReview(
                id = "r_m3",
                productId = "p_mango",
                userName = "Vikram Rathore",
                rating = 4,
                title = "Excellent flavor, a bit too spicy for kids",
                reviewText = "The authenticity is top-notch. The oil and spices are extremely fresh. It's slightly on the fiery side, so my kids couldn't eat much of it, but for adults who love spicy pickles, this is pure heaven.",
                date = "June 12, 2026",
                verifiedPurchase = true,
                helpfulCount = 8
            ),
            CustomerReview(
                id = "r_m4",
                productId = "p_mango",
                userName = "Meera Nair",
                rating = 5,
                title = "Aromatic mustard oil delight",
                reviewText = "Opening the jar fills the room with raw mustard oil aroma. It's tangy, sharp, and delicious with simple dal-chawal. Reminds me of summer vacations in UP.",
                date = "May 25, 2026",
                verifiedPurchase = true,
                helpfulCount = 31,
                imageUrls = listOf("https://images.unsplash.com/photo-1544816155-12df9643f363?auto=format&fit=crop&q=80&w=300")
            ),
            CustomerReview(
                id = "r_m5",
                productId = "p_mango",
                userName = "Sanjay Dutt",
                rating = 3,
                title = "Decent but too much oil for my liking",
                reviewText = "Flavor is very traditional but I found the oil level slightly high. Though I know mustard oil acts as a natural preservative, I prefer dry-style pickles. Still, quality of ingredients is premium.",
                date = "May 10, 2026",
                verifiedPurchase = false,
                helpfulCount = 2
            )
        )

        // p_gaon_ghee
        reviewsMap["p_gaon_ghee"] = listOf(
            CustomerReview(
                id = "r_g1",
                productId = "p_gaon_ghee",
                userName = "Sunita Mishra",
                rating = 5,
                title = "Perfect graininess and firewood aroma!",
                reviewText = "This Bilona Cow Ghee is incredible. It has that authentic granulated texture (danedar) and a subtle smoky aroma from wood-fire boiling. Eating it on piping hot rotis is pure bliss.",
                date = "June 25, 2026",
                verifiedPurchase = true,
                helpfulCount = 56,
                imageUrls = listOf("https://images.unsplash.com/photo-1589135303604-b93b8c7a2849?auto=format&fit=crop&q=80&w=300")
            ),
            CustomerReview(
                id = "r_g2",
                productId = "p_gaon_ghee",
                userName = "Rajesh Kumar",
                rating = 5,
                title = "Pure aroma that fills the entire house",
                reviewText = "When I heated a spoonful on top of my khichdi, the smell filled the entire house just like the ghee my grandmother used to make in Rajasthan. Highly pure quality.",
                date = "June 18, 2026",
                verifiedPurchase = true,
                helpfulCount = 22
            ),
            CustomerReview(
                id = "r_g3",
                productId = "p_gaon_ghee",
                userName = "Ananya Sen",
                rating = 4,
                title = "Very rich and golden",
                reviewText = "Excellent quality ghee, clear yellow and beautiful grains. Minus one star only because shipping took 4 days, but the packaging was completely vacuum-sealed and safe.",
                date = "June 05, 2026",
                verifiedPurchase = true,
                helpfulCount = 11
            )
        )

        // p_jaggery_masala
        reviewsMap["p_jaggery_masala"] = listOf(
            CustomerReview(
                id = "r_j1",
                productId = "p_jaggery_masala",
                userName = "Devendra Patil",
                rating = 5,
                title = "Best winter post-meal digestant",
                reviewText = "The dry ginger and black pepper hit in this jaggery is super cleansing. It instantly cures sweet cravings and aids digestion perfectly. Love the soft texture.",
                date = "June 22, 2026",
                verifiedPurchase = true,
                helpfulCount = 19
            ),
            CustomerReview(
                id = "r_j2",
                productId = "p_jaggery_masala",
                userName = "Karan Johar",
                rating = 4,
                title = "Spicy yet sweet, very delicious",
                reviewText = "The hint of fennel seeds is lovely. It has a beautiful warmth from ginger. Cuts down sugar cravings perfectly. Will buy again.",
                date = "May 29, 2026",
                verifiedPurchase = true,
                helpfulCount = 7
            )
        )

        _productReviews.value = reviewsMap

        // Pre-populate addresses if empty
        viewModelScope.launch {
            try {
                val list = repository.savedAddresses.first()
                if (list.isEmpty()) {
                    repository.insertAddress(AddressEntity(alias = "Home", fullName = "Aarav Sharma", phone = "9876543210", addressLine = "Flat 405, Barni Mansion, Sun-Cured Complex, Kashi", pincode = "221001", isDefault = true))
                    repository.insertAddress(AddressEntity(alias = "Office", fullName = "Aarav Sharma", phone = "9876543210", addressLine = "DLF Cyber City, Building 10C, 14th Floor, Sector 24", pincode = "122002", isDefault = false))
                    repository.insertAddress(AddressEntity(alias = "Ancestral Farm", fullName = "Daadi & Chacha", phone = "9453001245", addressLine = "Achaari Farms, Mango Orchards, Cholapur, Varanasi District", pincode = "221101", isDefault = false))
                }
            } catch (e: Exception) {
                // Ignore empty flow errors
            }
        }

        // Auto-select default address when loaded
        viewModelScope.launch {
            savedAddresses.collect { list ->
                if (_selectedAddressId.value == null && list.isNotEmpty()) {
                    list.find { it.isDefault }?.let { def ->
                        selectAddress(def)
                    } ?: selectAddress(list.first())
                }
            }
        }
    }


    fun updateDeliveryDate(value: String) { _deliveryDate.value = value }
    fun updateDeliveryTimeSlot(value: String) { _deliveryTimeSlot.value = value }
    fun setExpress(value: Boolean) { _isExpress.value = value }
    fun setGstInvoiceEnabled(value: Boolean) { _isGstInvoiceEnabled.value = value }
    fun updateGstNumber(value: String) { _gstNumber.value = value }
    fun updateDeliveryInstructions(value: String) { _deliveryInstructions.value = value }

    fun selectAddress(address: AddressEntity?) {
        if (address != null) {
            _selectedAddressId.value = address.id
            _customerName.value = address.fullName
            _customerPhone.value = address.phone
            _customerAddress.value = address.addressLine + ", PIN: " + address.pincode
        } else {
            _selectedAddressId.value = null
        }
    }

    fun addAddress(alias: String, name: String, phone: String, addressLine: String, pincode: String, isDefault: Boolean) {
        viewModelScope.launch {
            val email = _loggedInUser.value?.email
            val newAddr = AddressEntity(
                alias = alias,
                fullName = name,
                phone = phone,
                addressLine = addressLine,
                pincode = pincode,
                isDefault = isDefault,
                userEmail = email
            )
            repository.insertAddress(newAddr)
        }
    }

    fun updateAddress(id: Int, alias: String, name: String, phone: String, addressLine: String, pincode: String, isDefault: Boolean) {
        viewModelScope.launch {
            val email = _loggedInUser.value?.email
            val updatedAddr = AddressEntity(
                id = id,
                alias = alias,
                fullName = name,
                phone = phone,
                addressLine = addressLine,
                pincode = pincode,
                isDefault = isDefault,
                userEmail = email
            )
            repository.updateAddress(updatedAddr)
        }
    }

    fun deleteAddress(id: Int) {
        viewModelScope.launch {
            repository.deleteAddress(id)
        }
    }

    fun setDefaultAddress(id: Int) {
        viewModelScope.launch {
            repository.setDefaultAddress(id, _loggedInUser.value?.email)
        }
    }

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
        if (product != null) {
            val currentList = _recentlyViewed.value.toMutableList()
            currentList.removeAll { it.id == product.id }
            currentList.add(0, product)
            _recentlyViewed.value = currentList.take(10)
        }
    }

    fun checkDeliveryAvailability(pincodeStr: String) {
        val trimmed = pincodeStr.trim()
        if (trimmed.length != 6 || !trimmed.all { it.isDigit() }) {
            _deliveryError.value = "Please enter a valid 6-digit PIN code."
            _deliveryInfo.value = null
            return
        }
        
        _pincode.value = trimmed
        _deliveryError.value = null
        _isCheckingDelivery.value = true
        
        viewModelScope.launch {
            // Simulate API request delay
            kotlinx.coroutines.delay(1000)
            
            val firstDigit = trimmed[0]
            val firstTwoDigits = trimmed.take(2)
            
            val info = when {
                trimmed == "999999" || firstTwoDigits == "99" -> {
                    DeliveryInfo(
                        pincode = trimmed,
                        isAvailable = false,
                        estimatedDays = 0,
                        codAvailable = false,
                        shippingCharge = 0.0,
                        message = "We currently do not deliver to this location due to high logistics restrictions."
                    )
                }
                firstTwoDigits in listOf("11", "40", "56", "70", "60", "38") -> {
                    DeliveryInfo(
                        pincode = trimmed,
                        isAvailable = true,
                        estimatedDays = 2,
                        codAvailable = true,
                        shippingCharge = 40.0,
                        message = "Super-fast Metro Air Express Delivery"
                    )
                }
                firstTwoDigits in listOf("79", "19") -> {
                    DeliveryInfo(
                        pincode = trimmed,
                        isAvailable = true,
                        estimatedDays = 7,
                        codAvailable = false,
                        shippingCharge = 90.0,
                        message = "Prepaid-only due to remote/high-terrain logistics"
                    )
                }
                else -> {
                    val days = when (firstDigit) {
                        '1', '2' -> 3
                        '3', '4' -> 4
                        '5', '6' -> 5
                        else -> 6
                    }
                    DeliveryInfo(
                        pincode = trimmed,
                        isAvailable = true,
                        estimatedDays = days,
                        codAvailable = true,
                        shippingCharge = 60.0,
                        message = "Standard Surface Delivery"
                    )
                }
            }
            
            _deliveryInfo.value = info
            _isCheckingDelivery.value = false
        }
    }

    fun clearDeliveryInfo() {
        _pincode.value = ""
        _deliveryInfo.value = null
        _deliveryError.value = null
        _isCheckingDelivery.value = false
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
                userEmail = _loggedInUser.value?.email,
                deliveryDate = _deliveryDate.value,
                deliveryTimeSlot = _deliveryTimeSlot.value,
                deliveryInstructions = _deliveryInstructions.value,
                gstNumber = if (_isGstInvoiceEnabled.value) _gstNumber.value else "",
                isExpress = _isExpress.value
            )

            repository.placeOrder(newOrder)

            _lastPlacedOrderId.value = orderId
            _showOrderSuccessDialog.value = true

            // Clean form state
            _customerName.value = ""
            _customerPhone.value = ""
            _customerAddress.value = ""
            _deliveryInstructions.value = ""
            _gstNumber.value = ""
            _isExpress.value = false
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

    // --- FUTURE GATEWAY INTEGRATION PREPARATION (RAZORPAY / UPI DEEP-LINKING) ---
    private val _isRazorpayLoading = MutableStateFlow(false)
    val isRazorpayLoading = _isRazorpayLoading.asStateFlow()

    fun initializeRazorpayPayment(
        orderId: String,
        amount: Double,
        customerEmail: String,
        customerContact: String,
        onSuccess: (paymentId: String, signature: String) -> Unit,
        onFailure: (errorCode: Int, description: String) -> Unit
    ) {
        viewModelScope.launch {
            _isRazorpayLoading.value = true
            // Ready for production Razorpay SDK:
            // val checkout = Checkout()
            // checkout.setKeyID("rzp_live_XXXXXXXXXXXXXX")
            // val options = JSONObject()
            // options.put("name", "Achaari Brothers")
            // options.put("description", "Premium Indian Pickles & Ghee")
            // options.put("order_id", orderId)
            // options.put("amount", amount * 100) // in paise
            // ...
            delay(1000)
            _isRazorpayLoading.value = false
            onSuccess("pay_mock_" + UUID.randomUUID().toString().take(8), "sig_mock_" + UUID.randomUUID().toString().take(12))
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
