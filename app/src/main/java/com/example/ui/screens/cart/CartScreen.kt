package com.example.ui.screens.cart

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.CartItem
import com.example.data.Product
import com.example.data.ProductCatalog
import com.example.ui.CartItemWithDetails
import com.example.ui.AchaariViewModel
import com.example.ui.components.*
import com.example.ui.screens.auth.AccountAuthDialog
import kotlinx.coroutines.launch
import com.example.data.AddressEntity
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Cancel

data class SavedCard(
    val id: String,
    val cardName: String,
    val cardNumberMasked: String,
    val cardHolder: String,
    val expiry: String,
    val cardType: String
)

@Composable
fun CartTabContent(
    viewModel: AchaariViewModel,
    onShopNowClick: () -> Unit
) {
    val activeCartItems by viewModel.activeCartWithDetails.collectAsState()
    val savedForLaterItems by viewModel.savedForLaterWithDetails.collectAsState()
    val subtotal by viewModel.subtotal.collectAsState()
    val gstAmount by viewModel.gstAmount.collectAsState()
    val deliveryFee by viewModel.deliveryFee.collectAsState()
    val finalTotal by viewModel.finalTotal.collectAsState()
    val appliedCoupon by viewModel.appliedCoupon.collectAsState()
    val couponDiscount by viewModel.couponDiscount.collectAsState()

    // Form inputs
    val customerName by viewModel.customerName.collectAsState()
    val customerPhone by viewModel.customerPhone.collectAsState()
    val customerAddress by viewModel.customerAddress.collectAsState()
    val paymentMethod by viewModel.paymentMethod.collectAsState()

    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // GPS & Pin Location states
    var isLocatingByGps by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pinCodeInput by remember { mutableStateOf("") }
    var pinErrorMessage by remember { mutableStateOf<String?>(null) }

    // Payment sub-form states
    var cardNo by remember { mutableStateOf("") }
    var cardExpiry by remember { mutableStateOf("") }
    var cardCvv by remember { mutableStateOf("") }
    var upiIdInput by remember { mutableStateOf("") }
    var upiVerified by remember { mutableStateOf(false) }
    var selectedUpiApp by remember { mutableStateOf<String?>(null) }
    var selectedBank by remember { mutableStateOf<String?>(null) }
    var selectedWallet by remember { mutableStateOf<String?>(null) }

    // New premium payment flow states
    var isProcessingPayment by remember { mutableStateOf(false) }
    var paymentErrorMessage by remember { mutableStateOf<String?>(null) }
    var cardHolderName by remember { mutableStateOf("") }
    var saveCardChecked by remember { mutableStateOf(true) }

    val savedCards = remember {
        mutableStateListOf(
            SavedCard("1", "HDFC Bank Regalia Credit Card", "•••• •••• •••• 4321", "Aarav Sharma", "12/29", "VISA"),
            SavedCard("2", "SBI SimplyClick Debit Card", "•••• •••• •••• 8765", "Aarav Sharma", "08/28", "Mastercard")
        )
    }
    var selectedSavedCardId by remember { mutableStateOf<String?>("1") }

    // Load preference on launch
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("achaari_prefs", android.content.Context.MODE_PRIVATE) }

    LaunchedEffect(Unit) {
        val saved = prefs.getString("preferred_payment_method", null)
        if (saved != null) {
            viewModel.updatePaymentMethod(saved)
        }
    }

    // Multiple Address states
    val savedAddresses by viewModel.savedAddresses.collectAsState()
    val selectedAddressId by viewModel.selectedAddressId.collectAsState()
    var showAddressDialog by remember { mutableStateOf(false) }
    var addressToEdit by remember { mutableStateOf<AddressEntity?>(null) }
    var addressAliasInput by remember { mutableStateOf("Home") }
    var addressNameInput by remember { mutableStateOf("") }
    var addressPhoneInput by remember { mutableStateOf("") }
    var addressLineInput by remember { mutableStateOf("") }
    var addressPincodeInput by remember { mutableStateOf("") }
    var addressIsDefaultInput by remember { mutableStateOf(false) }
    var addressDialogError by remember { mutableStateOf<String?>(null) }

    // Extra delivery & invoicing options
    val deliveryDate by viewModel.deliveryDate.collectAsState()
    val deliveryTimeSlot by viewModel.deliveryTimeSlot.collectAsState()
    val isExpress by viewModel.isExpress.collectAsState()
    val isGstInvoiceEnabled by viewModel.isGstInvoiceEnabled.collectAsState()
    val gstNumber by viewModel.gstNumber.collectAsState()
    val deliveryInstructions by viewModel.deliveryInstructions.collectAsState()

    // Date generation for delivery date selection
    val calendar = remember { java.util.Calendar.getInstance() }
    val sdfDay = remember { java.text.SimpleDateFormat("EEE, dd MMM", java.util.Locale.getDefault()) }
    val selectableDates = remember {
        (0..6).map { offset ->
            val cal = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_YEAR, offset) }
            sdfDay.format(cal.time)
        }
    }

    LaunchedEffect(selectableDates) {
        if (deliveryDate.isEmpty() && selectableDates.isNotEmpty()) {
            viewModel.updateDeliveryDate(selectableDates[1]) // Default to tomorrow
        }
    }

    // Recommended Products calculations (Done at top level for @Composable scope)
    val recommendedProducts = remember(activeCartItems) {
        val activeIds = activeCartItems.map { it.product.id }.toSet()
        ProductCatalog.products.filter { it.id !in activeIds }.shuffled().take(4)
    }

    // Recently Viewed calculation (Collected at top level for @Composable scope)
    val recentlyViewed by viewModel.recentlyViewed.collectAsState()

    val pinMap = mapOf(
        "110001" to "Connaught Place, New Delhi, Delhi - 110001",
        "201301" to "Sector 62, Noida, Uttar Pradesh - 201301",
        "203403" to "Barhana, Siyana, Bulandshahr, Uttar Pradesh - 203403",
        "221001" to "Ghat Road, Varanasi, Uttar Pradesh - 221001",
        "400001" to "Fort, Mumbai, Maharashtra - 400001",
        "560001" to "MG Road, Bengaluru, Karnataka - 560001"
    )

    if (isLocatingByGps) {
        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(1200)
            viewModel.updateCheckoutAddress("Barni House, Sun-Cured Complex, Varanasi, Uttar Pradesh - 221001 (Detected via GPS)")
            isLocatingByGps = false
        }
    }

    if (showPinDialog) {
        Dialog(onDismissRequest = { showPinDialog = false }) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Enter Delivery Pin Code",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723)
                    )
                    
                    OutlinedTextField(
                        value = pinCodeInput,
                        onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) pinCodeInput = it },
                        label = { Text("6-Digit Indian Pin Code") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    pinErrorMessage?.let {
                        Text(text = it, color = Color.Red, fontSize = 11.sp)
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showPinDialog = false; pinCodeInput = ""; pinErrorMessage = null }) {
                            Text("Cancel", color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (pinCodeInput.length != 6) {
                                    pinErrorMessage = "Please enter exactly 6 digits."
                                    return@Button
                                }
                                val resolved = pinMap[pinCodeInput] ?: "Sector 4, Main District, Uttar Pradesh - $pinCodeInput"
                                viewModel.updateCheckoutAddress("Barni House, $resolved")
                                showPinDialog = false
                                pinCodeInput = ""
                                pinErrorMessage = null
                              },
                              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD4B2A))
                        ) {
                            Text("Apply Code", color = Color.White)
                        }
                    }
                }
            }
        }
    }

    if (showAddressDialog) {
        AlertDialog(
            onDismissRequest = { showAddressDialog = false; addressToEdit = null },
            title = {
                Text(
                    text = if (addressToEdit != null) "Edit Shipping Address" else "Add Shipping Address",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3E2723)
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Address Label / Alias", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf("Home", "Office", "Ancestral Farm", "Other").forEach { label ->
                            val isSelected = addressAliasInput == label
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) Color(0xFFFCF4E9) else Color(0xFFF5F2EC))
                                    .border(1.dp, if (isSelected) Color(0xFFBD4B2A) else Color.Transparent, RoundedCornerShape(8.dp))
                                    .clickable { addressAliasInput = label }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = if (isSelected) Color(0xFFBD4B2A) else Color.Gray)
                            }
                        }
                    }
                    if (addressAliasInput == "Other") {
                        OutlinedTextField(
                            value = addressAliasInput,
                            onValueChange = { addressAliasInput = it },
                            label = { Text("Custom Label", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = addressNameInput,
                        onValueChange = { addressNameInput = it },
                        label = { Text("Contact Name", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFBD4B2A))
                    )

                    OutlinedTextField(
                        value = addressPhoneInput,
                        onValueChange = { if (it.length <= 10 && it.all { c -> c.isDigit() }) addressPhoneInput = it },
                        label = { Text("Contact Phone (10-digits)", fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFBD4B2A))
                    )

                    OutlinedTextField(
                        value = addressLineInput,
                        onValueChange = { addressLineInput = it },
                        label = { Text("Full Address Line (House, Street, Area)", fontSize = 11.sp) },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFBD4B2A))
                    )

                    OutlinedTextField(
                        value = addressPincodeInput,
                        onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) addressPincodeInput = it },
                        label = { Text("6-Digit PIN Code", fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFBD4B2A))
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = addressIsDefaultInput,
                            onCheckedChange = { addressIsDefaultInput = it },
                            colors = CheckboxDefaults.colors(checkedColor = Color(0xFFBD4B2A))
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Set as Default Shipping Address", fontSize = 12.sp, color = Color.DarkGray)
                    }

                    addressDialogError?.let {
                        Text(it, color = Color.Red, fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (addressNameInput.isBlank() || addressPhoneInput.length != 10 || addressLineInput.isBlank() || addressPincodeInput.length != 6) {
                            addressDialogError = "All fields are mandatory. Name must be valid, phone must be 10 digits, and PIN must be 6 digits."
                            return@Button
                        }
                        val toEdit = addressToEdit
                        if (toEdit != null) {
                            viewModel.updateAddress(
                                id = toEdit.id,
                                alias = addressAliasInput,
                                name = addressNameInput,
                                phone = addressPhoneInput,
                                addressLine = addressLineInput,
                                pincode = addressPincodeInput,
                                isDefault = addressIsDefaultInput
                            )
                        } else {
                            viewModel.addAddress(
                                alias = addressAliasInput,
                                name = addressNameInput,
                                phone = addressPhoneInput,
                                addressLine = addressLineInput,
                                pincode = addressPincodeInput,
                                isDefault = addressIsDefaultInput
                            )
                        }
                        showAddressDialog = false
                        addressToEdit = null
                        addressDialogError = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD4B2A))
                ) {
                    Text("Save Address")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddressDialog = false; addressToEdit = null; addressDialogError = null }) {
                    Text("Cancel", color = Color.Gray)
                }
            },
            containerColor = Color.White
        )
    }

    val isPaymentValid = when (paymentMethod) {
        "UPI (GPay, PhonePe, Paytm, BHIM)" -> {
            if (selectedUpiApp != null) true
            else upiIdInput.isNotBlank() && upiVerified
        }
        "Credit Card", "Debit Card" -> {
            if (selectedSavedCardId != null) {
                cardCvv.length == 3
            } else {
                cardNo.replace(" ", "").length == 16 && cardExpiry.length == 5 && cardCvv.length == 3 && cardHolderName.isNotBlank()
            }
        }
        "Net Banking" -> selectedBank != null
        "Mobile Wallets" -> selectedWallet != null
        else -> true // Cash on Delivery (COD)
    }

    val isFormValid = customerName.isNotBlank() && customerPhone.length == 10 && customerAddress.isNotBlank() && isPaymentValid

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFFCF9F5))) {
        if (activeCartItems.isEmpty() && savedForLaterItems.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Empty Cart",
                        tint = Color.LightGray,
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Your Cart is empty!",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723),
                        fontFamily = FontFamily.Serif
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Fill your cart with homemade traditional pickles & premium ghee.",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onShopNowClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD4B2A)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Explore Store Now", color = Color.White)
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header Card
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "My Shopping Cart",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF3E2723),
                                    fontFamily = FontFamily.Serif
                                )
                                Text(
                                    text = "Review your fresh hand-made selections.",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }

                            TextButton(
                                onClick = onShopNowClick,
                                modifier = Modifier.testTag("continue_shopping_button"),
                                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFBD4B2A))
                            ) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Back", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add More", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Empty active cart message when items are only in save for later
                    if (activeCartItems.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFFFFCC80))
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Your Active Cart is Empty",
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFE65100),
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "You have saved items below. Move them to the active cart to checkout!",
                                        fontSize = 11.sp,
                                        color = Color.DarkGray,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Button(
                                        onClick = onShopNowClick,
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD4B2A)),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Explore Products", fontSize = 11.sp, color = Color.White)
                                    }
                                }
                            }
                        }
                    }

                    // Active Cart Items List
                    items(activeCartItems) { itemWithDetails ->
                        CartItemRow(
                            cartWithDetails = itemWithDetails,
                            onIncrease = { viewModel.updateCartQuantity(itemWithDetails.item.id, itemWithDetails.item.quantity + 1) },
                            onDecrease = { viewModel.updateCartQuantity(itemWithDetails.item.id, itemWithDetails.item.quantity - 1) },
                            onRemove = { viewModel.removeCartItem(itemWithDetails.item.id) },
                            onSaveForLater = { viewModel.setSaveForLater(itemWithDetails.item.id, true) }
                        )
                    }

                    if (activeCartItems.isNotEmpty()) {
                        // Free Shipping Progress
                        val freeShippingTarget = 500.0
                        val neededForFreeShipping = freeShippingTarget - subtotal
                        val progress = (subtotal / freeShippingTarget).coerceIn(0.0, 1.0)

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F8F5)),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFFDCEFE3))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = if (neededForFreeShipping <= 0) "🎉 You qualify for FREE Shipping!" else "💡 Add ₹${neededForFreeShipping.toInt()} more for FREE Delivery!",
                                            fontSize = 12.sp,
                                            color = if (neededForFreeShipping <= 0) Color(0xFF1B5E20) else Color(0xFFE65100),
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = if (neededForFreeShipping <= 0) Icons.Default.CheckCircle else Icons.Default.Info,
                                            contentDescription = "Free Shipping Info",
                                            tint = if (neededForFreeShipping <= 0) Color(0xFF2E7D32) else Color(0xFFEF6C00),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = progress.toFloat(),
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                        color = Color(0xFF4A7C59),
                                        trackColor = Color(0xFFE0E0E0)
                                    )
                                }
                            }
                        }

                        // Estimated Delivery Card
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFDFBF7)),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFFF3EFEB))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("🚚", fontSize = 20.sp)
                                    Column {
                                        Text(
                                            text = "Estimated Delivery",
                                            fontSize = 11.sp,
                                            color = Color.Gray,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "By Sunday, July 5th - Tuesday, July 7th (3-5 days)",
                                            fontSize = 12.sp,
                                            color = Color(0xFF3E2723),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // Promo Coupon support
                        item {
                            var couponInputText by remember { mutableStateOf("") }
                            var couponError by remember { mutableStateOf<String?>(null) }
                            var couponSuccess by remember { mutableStateOf<String?>(null) }

                            Card(
                                modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(12.dp)),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Apply Promo Coupon",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF3E2723)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedTextField(
                                            value = couponInputText,
                                            onValueChange = {
                                                couponInputText = it.uppercase()
                                                couponError = null
                                                couponSuccess = null
                                            },
                                            placeholder = { Text("Enter Code (e.g. FESTIVE25)", fontSize = 12.sp) },
                                            modifier = Modifier.weight(1f).height(50.dp),
                                            singleLine = true,
                                            shape = RoundedCornerShape(8.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = Color(0xFFBD4B2A),
                                                unfocusedBorderColor = Color(0xFFE0D9D0)
                                            )
                                        )

                                        if (appliedCoupon != null) {
                                            Button(
                                                onClick = {
                                                    viewModel.removeCoupon()
                                                    couponInputText = ""
                                                    couponSuccess = "Coupon removed."
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC84B31)),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.height(50.dp)
                                            ) {
                                                Text("Remove", color = Color.White, fontSize = 12.sp)
                                            }
                                        } else {
                                            Button(
                                                onClick = {
                                                    if (couponInputText.isBlank()) {
                                                        couponError = "Please enter a code."
                                                        return@Button
                                                    }
                                                    val validCodes = listOf("ACHAARI10", "FESTIVE25", "NAMASTE50")
                                                    if (couponInputText in validCodes) {
                                                        if (couponInputText == "NAMASTE50" && subtotal < 150.0) {
                                                            couponError = "NAMASTE50 needs min purchase of ₹150."
                                                        } else {
                                                            viewModel.applyCoupon(couponInputText)
                                                            couponSuccess = "Code applied successfully!"
                                                            couponError = null
                                                        }
                                                    } else {
                                                        couponError = "Invalid coupon code."
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A7C59)),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.height(50.dp)
                                            ) {
                                                Text("Apply", color = Color.White, fontSize = 12.sp)
                                            }
                                        }
                                    }

                                    couponError?.let {
                                        Text(text = "⚠️ $it", color = Color.Red, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                                    }
                                    couponSuccess?.let {
                                        Text(text = "✅ $it", color = Color(0xFF2E7D32), fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Suggested Coupons for You:",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.Gray
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    // Suggested coupon badges
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        val suggestions = listOf(
                                            "ACHAARI10" to "10% Off",
                                            "FESTIVE25" to "25% Off",
                                            "NAMASTE50" to "₹50 Off"
                                        )
                                        suggestions.forEach { (code, desc) ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (appliedCoupon == code) Color(0xFFFFF3E0) else Color(0xFFF5F2EC))
                                                    .border(
                                                        width = 1.dp,
                                                        color = if (appliedCoupon == code) Color(0xFFBD4B2A) else Color.Transparent,
                                                        shape = RoundedCornerShape(8.dp)
                                                    )
                                                    .clickable {
                                                        if (code == "NAMASTE50" && subtotal < 150.0) {
                                                            couponError = "NAMASTE50 needs min purchase of ₹150."
                                                            couponSuccess = null
                                                        } else {
                                                            viewModel.applyCoupon(code)
                                                            couponInputText = code
                                                            couponSuccess = "Coupon applied!"
                                                            couponError = null
                                                        }
                                                    }
                                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(code, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBD4B2A))
                                                    Text(desc, fontSize = 9.sp, color = Color.Gray)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Billing breakdown
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(12.dp)),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Price Summary",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF3E2723)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Subtotal", fontSize = 13.sp, color = Color.DarkGray)
                                        Text("₹${subtotal.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("GST (5% traditional food tax)", fontSize = 13.sp, color = Color.DarkGray)
                                        Text("₹${gstAmount.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Delivery charges", fontSize = 13.sp, color = Color.DarkGray)
                                        Text(
                                            text = if (deliveryFee == 0.0) "FREE" else "₹${deliveryFee.toInt()}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (deliveryFee == 0.0) Color(0xFF4A7C59) else Color.DarkGray
                                        )
                                    }

                                    if (couponDiscount > 0.0) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Coupon Discount (${appliedCoupon})", fontSize = 13.sp, color = Color(0xFFBD4B2A), fontWeight = FontWeight.Bold)
                                            Text("-₹${couponDiscount.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBD4B2A))
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    Divider(color = Color(0xFFF5EFEB))
                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Grand Total", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723))
                                        Text("₹${finalTotal.toInt()}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color(0xFFBD4B2A))
                                    }
                                }
                            }
                        }

                        // Shipping Details Form
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().shadow(3.dp, RoundedCornerShape(12.dp)),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "Shipping Address & Contact",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF3E2723)
                                            )
                                            Text(
                                                text = "Select one of your saved profiles or add a new one",
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                        }
                                        Button(
                                            onClick = {
                                                addressToEdit = null
                                                addressAliasInput = "Home"
                                                addressNameInput = ""
                                                addressPhoneInput = ""
                                                addressLineInput = ""
                                                addressPincodeInput = ""
                                                addressIsDefaultInput = false
                                                addressDialogError = null
                                                showAddressDialog = true
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD4B2A)),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.Add, contentDescription = "Add Address", modifier = Modifier.size(14.dp), tint = Color.White)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Add New", fontSize = 11.sp)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Display Saved Addresses list
                                    if (savedAddresses.isEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .border(1.dp, Color(0xFFE0D9D0), RoundedCornerShape(8.dp))
                                                .padding(16.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("📍 No saved addresses yet", fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("Click 'Add New' to add your shipping coordinates.", fontSize = 11.sp, color = Color.Gray)
                                            }
                                        }
                                    } else {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            savedAddresses.forEach { addr ->
                                                val isSelected = selectedAddressId == addr.id
                                                Card(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .border(
                                                            width = if (isSelected) 2.dp else 1.dp,
                                                            color = if (isSelected) Color(0xFFBD4B2A) else Color(0xFFE0D9D0),
                                                            shape = RoundedCornerShape(10.dp)
                                                        )
                                                        .clickable { viewModel.selectAddress(addr) },
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = if (isSelected) Color(0xFFFCF5ED) else Color.White
                                                    ),
                                                    shape = RoundedCornerShape(10.dp)
                                                ) {
                                                    Column(modifier = Modifier.padding(12.dp)) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                                Text(
                                                                    text = if (addr.alias.uppercase() == "HOME") "🏠" else if (addr.alias.uppercase() == "OFFICE") "💼" else "📍",
                                                                    fontSize = 14.sp
                                                                )
                                                                Text(
                                                                    text = addr.alias,
                                                                    fontSize = 12.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = Color(0xFFBD4B2A)
                                                                )
                                                                if (addr.isDefault) {
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .clip(RoundedCornerShape(4.dp))
                                                                            .background(Color(0xFFE8F5E9))
                                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                                    ) {
                                                                        Text("DEFAULT", fontSize = 8.sp, fontWeight = FontWeight.Black, color = Color(0xFF2E7D32))
                                                                    }
                                                                }
                                                            }

                                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                                // Edit button
                                                                IconButton(
                                                                    onClick = {
                                                                        addressToEdit = addr
                                                                        addressAliasInput = addr.alias
                                                                        addressNameInput = addr.fullName
                                                                        addressPhoneInput = addr.phone
                                                                        addressLineInput = addr.addressLine
                                                                        addressPincodeInput = addr.pincode
                                                                        addressIsDefaultInput = addr.isDefault
                                                                        addressDialogError = null
                                                                        showAddressDialog = true
                                                                    },
                                                                    modifier = Modifier.size(24.dp)
                                                                ) {
                                                                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = Color.Gray, modifier = Modifier.size(14.dp))
                                                                }

                                                                // Delete button
                                                                IconButton(
                                                                    onClick = { viewModel.deleteAddress(addr.id) },
                                                                    modifier = Modifier.size(24.dp)
                                                                ) {
                                                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFC84B31), modifier = Modifier.size(14.dp))
                                                                }
                                                            }
                                                        }

                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text(text = addr.fullName, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF3E2723))
                                                        Text(text = "📞 ${addr.phone}", fontSize = 12.sp, color = Color.DarkGray)
                                                        Text(text = "${addr.addressLine}, PIN: ${addr.pincode}", fontSize = 12.sp, color = Color.Gray, maxLines = 2, overflow = TextOverflow.Ellipsis)

                                                        if (!addr.isDefault) {
                                                            Spacer(modifier = Modifier.height(6.dp))
                                                            TextButton(
                                                                onClick = { viewModel.setDefaultAddress(addr.id) },
                                                                contentPadding = PaddingValues(0.dp),
                                                                modifier = Modifier.height(24.dp)
                                                            ) {
                                                                Text("Set as Default", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBD4B2A))
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))
                                    Divider(color = Color(0xFFF5EFEB))
                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Location Helpers for guest manually typing
                                    Text(
                                        text = "Location Helpers / PIN Search",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF3E2723)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { isLocatingByGps = true },
                                            modifier = Modifier.weight(1f).height(36.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A7C59)),
                                            shape = RoundedCornerShape(6.dp),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            if (isLocatingByGps) {
                                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("GPS Locating...", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            } else {
                                                Icon(imageVector = Icons.Default.LocationOn, contentDescription = "GPS", tint = Color.White, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("GPS Current Loc", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        Button(
                                            onClick = { showPinDialog = true },
                                            modifier = Modifier.weight(1f).height(36.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD4B2A)),
                                            shape = RoundedCornerShape(6.dp),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.Map, contentDescription = "Pin", tint = Color.White, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Select Pin Code", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))
                                    Divider(color = Color(0xFFF5EFEB))
                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Delivery Slot & Speed Selection
                                    Text(
                                        text = "Delivery Preferences",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF3E2723)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Delivery Date
                                    Text("Select Delivery Date", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        items(selectableDates) { date ->
                                            val isSelected = deliveryDate == date
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isSelected) Color(0xFFBD4B2A) else Color(0xFFF5F2EC))
                                                    .clickable { viewModel.updateDeliveryDate(date) }
                                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                            ) {
                                                Text(
                                                    text = date,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) Color.White else Color.DarkGray
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Delivery Time Slot
                                    Text("Select Time Slot", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    val slots = listOf(
                                        "08:00 AM - 11:00 AM (Early Morning)",
                                        "11:00 AM - 02:00 PM (Midday)",
                                        "02:00 PM - 05:00 PM (Afternoon)",
                                        "05:00 PM - 08:00 PM (Evening)"
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        slots.forEach { slot ->
                                            val isSelected = deliveryTimeSlot == slot
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isSelected) Color(0xFFFCF4E9) else Color(0xFFF9F6F0))
                                                    .border(1.dp, if (isSelected) Color(0xFFBD4B2A) else Color(0xFFE0D9D0), RoundedCornerShape(8.dp))
                                                    .clickable { viewModel.updateDeliveryTimeSlot(slot) }
                                                    .padding(10.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    RadioButton(
                                                        selected = isSelected,
                                                        onClick = { viewModel.updateDeliveryTimeSlot(slot) },
                                                        colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFBD4B2A))
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(slot, fontSize = 11.5.sp, color = Color.DarkGray, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Express delivery toggle
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = if (isExpress) Color(0xFFFCF4E9) else Color(0xFFF9F6F0)),
                                        border = BorderStroke(1.2.dp, if (isExpress) Color(0xFFBD4B2A) else Color(0xFFE0D9D0)),
                                        modifier = Modifier.fillMaxWidth().clickable { viewModel.setExpress(!isExpress) },
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Checkbox(
                                                checked = isExpress,
                                                onCheckedChange = { viewModel.setExpress(it) },
                                                colors = CheckboxDefaults.colors(checkedColor = Color(0xFFBD4B2A))
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("🚀 Express Next-Day Air Delivery", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF3E2723))
                                                Text("Add ₹99 for superfast premium delivery in sun-cured transport containers.", fontSize = 10.sp, color = Color.Gray)
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))
                                    Divider(color = Color(0xFFF5EFEB))
                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Notes / Delivery Instructions
                                    Text(
                                        text = "Delivery Instructions (Optional)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF3E2723)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    OutlinedTextField(
                                        value = deliveryInstructions,
                                        onValueChange = { viewModel.updateDeliveryInstructions(it) },
                                        label = { Text("Instructions for delivery executive", fontSize = 11.sp) },
                                        placeholder = { Text("e.g. Please ring bell, leave with neighbor, keep jar upright...", fontSize = 11.sp) },
                                        modifier = Modifier.fillMaxWidth().height(70.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFBD4B2A))
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    // Quick instructions chips
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        val instructionChips = listOf(
                                            "📞 Call on arrival" to "Call",
                                            "🚪 Leave at gate" to "Gate",
                                            "🏡 Drop with neighbor" to "Neighbor",
                                            "☀️ Keep in shade" to "Shade"
                                        )
                                        instructionChips.forEach { (fullText, shortText) ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(Color(0xFFF5F2EC))
                                                    .clickable {
                                                        val current = deliveryInstructions
                                                        if (!current.contains(fullText)) {
                                                            val separator = if (current.isBlank()) "" else ", "
                                                            viewModel.updateDeliveryInstructions(current + separator + fullText)
                                                        }
                                                    }
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(shortText, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBD4B2A))
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))
                                    Divider(color = Color(0xFFF5EFEB))
                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Billing details & B2B GST
                                    Text(
                                        text = "Billing & Invoicing Details",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF3E2723)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Switch(
                                            checked = isGstInvoiceEnabled,
                                            onCheckedChange = { viewModel.setGstInvoiceEnabled(it) },
                                            colors = SwitchDefaults.colors(checkedIconColor = Color(0xFFBD4B2A))
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text("Generate B2B GST Tax Invoice", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = Color(0xFF3E2723))
                                            Text("Claim business tax credits on input purchases.", fontSize = 9.5.sp, color = Color.Gray)
                                        }
                                    }

                                    if (isGstInvoiceEnabled) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedTextField(
                                            value = gstNumber,
                                            onValueChange = { if (it.length <= 15) viewModel.updateGstNumber(it.uppercase()) },
                                            label = { Text("GSTIN (15-characters, e.g. 09AAAAA1111A1Z1)", fontSize = 11.sp) },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFBD4B2A))
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))
                                    Divider(color = Color(0xFFF5EFEB))
                                    Spacer(modifier = Modifier.height(16.dp))

                                    // --- EXCLUSIVE OFFERS & BENEFITS ---
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
                                        border = BorderStroke(1.dp, Color(0xFFFCF4E9))
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = "Offers",
                                                    tint = Color(0xFFBD4B2A),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = "Exclusive Payment Offers",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF3E2723)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            
                                            // Offer 1: Bank Offer
                                            Row(
                                                verticalAlignment = Alignment.Top,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.padding(vertical = 4.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .background(Color(0xFFE8F5E9), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text("BANK", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                                }
                                                Column {
                                                    Text("Flat 10% Instant Discount on Credit Cards", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                                                    Text("Valid on credit card payments above ₹500. Auto-applied.", fontSize = 9.5.sp, color = Color.Gray)
                                                }
                                            }
                                            
                                            // Offer 2: Cashback Banner / UPI
                                            Row(
                                                verticalAlignment = Alignment.Top,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.padding(vertical = 4.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .background(Color(0xFFE1F5FE), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text("CASHBACK", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0288D1))
                                                }
                                                Column {
                                                    Text("Get flat ₹50 Cashback on UPI & Wallets", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                                                    Text("No minimum order value. Received in your wallet instantly.", fontSize = 9.5.sp, color = Color.Gray)
                                                }
                                            }
                                            
                                            // Coupon Reminder
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Divider(color = Color(0xFFFCF4E9))
                                            Spacer(modifier = Modifier.height(6.dp))
                                            
                                            if (appliedCoupon != null) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp))
                                                        .padding(8.dp)
                                                ) {
                                                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Applied", tint = Color(0xFF2E7D32), modifier = Modifier.size(14.dp))
                                                    Text(
                                                        text = "Coupon '${appliedCoupon}' applied successfully! You saved ₹${couponDiscount.toInt()}.",
                                                        fontSize = 11.sp,
                                                        color = Color(0xFF2E7D32),
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            } else {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(Color(0xFFFCF4E9), RoundedCornerShape(8.dp))
                                                        .padding(8.dp)
                                                ) {
                                                    Icon(imageVector = Icons.Default.Info, contentDescription = "Promo", tint = Color(0xFFBD4B2A), modifier = Modifier.size(14.dp))
                                                    Text(
                                                        text = "Coupon reminder: Use code 'ACHAARI25' at coupon section above to get 25% OFF!",
                                                        fontSize = 10.5.sp,
                                                        color = Color(0xFF3E2723),
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))
                                    Divider(color = Color(0xFFF5EFEB))
                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Choose Payment Option Header
                                    Text(
                                        text = "Choose Payment Option",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF3E2723)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    val paymentOptions = listOf(
                                        "Cash on Delivery (COD)",
                                        "UPI ID Payment",
                                        "UPI Apps (GPay, PhonePe, Paytm)",
                                        "Credit & Debit Card",
                                        "Net Banking",
                                        "Wallets (Paytm, PhonePe, Amazon Pay)"
                                    )
                                    val paymentOptionsList = listOf(
                                        Triple("Cash on Delivery (COD)", "Pay via Cash, Card or UPI at your doorstep", Icons.Default.Payments),
                                        Triple("UPI (GPay, PhonePe, Paytm, BHIM)", "Instant direct bank transfer using UPI ID or App", Icons.Default.Send),
                                        Triple("Credit Card", "Pay securely with Visa, Mastercard, RuPay, etc.", Icons.Default.CreditCard),
                                        Triple("Debit Card", "Pay securely with any major debit card", Icons.Default.CreditCard),
                                        Triple("Net Banking", "Secure checkout with major Indian banking networks", Icons.Default.AccountBalance),
                                        Triple("Mobile Wallets", "Fast checkout using Paytm or Amazon Pay Wallets", Icons.Default.AccountBalanceWallet)
                                    )

                                    paymentOptionsList.forEach { (method, desc, icon) ->
                                        val isSelected = paymentMethod == method
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                                .clickable { 
                                                    viewModel.updatePaymentMethod(method) 
                                                    prefs.edit().putString("preferred_payment_method", method).apply()
                                                },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isSelected) Color(0xFFFFF9F5) else Color.White
                                            ),
                                            border = BorderStroke(
                                                width = if (isSelected) 1.5.dp else 1.dp,
                                                color = if (isSelected) Color(0xFFBD4B2A) else Color(0xFFEFECE6)
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RadioButton(
                                                    selected = isSelected,
                                                    onClick = { 
                                                        viewModel.updatePaymentMethod(method) 
                                                        prefs.edit().putString("preferred_payment_method", method).apply()
                                                    },
                                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFBD4B2A))
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Icon(
                                                    imageVector = icon,
                                                    contentDescription = method,
                                                    tint = if (isSelected) Color(0xFFBD4B2A) else Color(0xFF8D6E63),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = method,
                                                        fontSize = 13.sp,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isSelected) Color(0xFFBD4B2A) else Color(0xFF3E2723)
                                                    )
                                                    Text(
                                                        text = desc,
                                                        fontSize = 10.sp,
                                                        color = Color.Gray
                                                    )
                                                }
                                            }
                                        }

                                        // Sub-fields based on method selection
                                        if (isSelected) {
                                            when (method) {
                                                "UPI (GPay, PhonePe, Paytm, BHIM)" -> {
                                                    Column(modifier = Modifier.padding(16.dp)) {
                                                        // Popular UPI Apps
                                                        Text("Popular UPI Apps", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                                        Spacer(modifier = Modifier.height(6.dp))
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            val upiApps = listOf(
                                                                "Google Pay" to Color(0xFF1A73E8),
                                                                "PhonePe" to Color(0xFF5F259F),
                                                                "Paytm" to Color(0xFF00B9F5),
                                                                "BHIM" to Color(0xFFEF7C00)
                                                            )
                                                            upiApps.forEach { (app, brandColor) ->
                                                                val appSelected = selectedUpiApp == app
                                                                Box(
                                                                    modifier = Modifier
                                                                        .weight(1f)
                                                                        .clip(RoundedCornerShape(8.dp))
                                                                        .background(if (appSelected) brandColor.copy(alpha = 0.08f) else Color(0xFFF5F2EC))
                                                                        .border(1.2.dp, if (appSelected) brandColor else Color.Transparent, RoundedCornerShape(8.dp))
                                                                        .clickable { 
                                                                            selectedUpiApp = app
                                                                            upiIdInput = "" 
                                                                            upiVerified = true 
                                                                        }
                                                                        .padding(vertical = 8.dp),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Text(
                                                                        text = app, 
                                                                        fontSize = 11.sp, 
                                                                        fontWeight = if (appSelected) FontWeight.Bold else FontWeight.Normal, 
                                                                        color = if (appSelected) brandColor else Color.Gray,
                                                                        textAlign = TextAlign.Center
                                                                    )
                                                                }
                                                            }
                                                        }

                                                        Spacer(modifier = Modifier.height(12.dp))
                                                        Text("Or Enter UPI ID", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                                        Spacer(modifier = Modifier.height(6.dp))

                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                            modifier = Modifier.fillMaxWidth()
                                                        ) {
                                                            OutlinedTextField(
                                                                value = upiIdInput,
                                                                onValueChange = { 
                                                                    upiIdInput = it
                                                                    upiVerified = false 
                                                                    selectedUpiApp = null
                                                                },
                                                                placeholder = { Text("e.g. user@upi", fontSize = 12.sp) },
                                                                modifier = Modifier.weight(1f).height(48.dp),
                                                                shape = RoundedCornerShape(6.dp),
                                                                singleLine = true,
                                                                colors = OutlinedTextFieldDefaults.colors(
                                                                    focusedBorderColor = Color(0xFFBD4B2A),
                                                                    unfocusedBorderColor = if (upiVerified) Color(0xFF4A7C59) else Color(0xFFD9D4CE)
                                                                )
                                                            )
                                                            Button(
                                                                onClick = { 
                                                                    if (upiIdInput.contains("@") && upiIdInput.length >= 5) {
                                                                        upiVerified = true 
                                                                    }
                                                                },
                                                                colors = ButtonDefaults.buttonColors(
                                                                    containerColor = if (upiVerified) Color(0xFF4A7C59) else Color(0xFFBD4B2A)
                                                                ),
                                                                shape = RoundedCornerShape(6.dp),
                                                                modifier = Modifier.height(42.dp)
                                                            ) {
                                                                Text(if (upiVerified) "✓ Verified" else "Verify", fontSize = 11.sp, color = Color.White)
                                                            }
                                                        }
                                                        
                                                        if (upiVerified) {
                                                            Spacer(modifier = Modifier.height(6.dp))
                                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Verified", tint = Color(0xFF4A7C59), modifier = Modifier.size(12.dp))
                                                                Text("Verified: Aarav Sharma (Secure Payment Ready)", fontSize = 10.sp, color = Color(0xFF4A7C59), fontWeight = FontWeight.SemiBold)
                                                            }
                                                        }
                                                    }
                                                }
                                                "Credit Card", "Debit Card" -> {
                                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        // Saved Cards List
                                                        Text("Saved Cards", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                                        savedCards.forEach { card ->
                                                            val isCardSelected = selectedSavedCardId == card.id
                                                            Box(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .clip(RoundedCornerShape(8.dp))
                                                                    .background(if (isCardSelected) Color(0xFFFCF4E9) else Color(0xFFF9F7F4))
                                                                    .border(1.dp, if (isCardSelected) Color(0xFFBD4B2A) else Color(0xFFEFECE6), RoundedCornerShape(8.dp))
                                                                    .clickable { 
                                                                        selectedSavedCardId = card.id
                                                                        cardNo = ""
                                                                        cardExpiry = ""
                                                                        cardHolderName = ""
                                                                    }
                                                                    .padding(10.dp)
                                                            ) {
                                                                Row(
                                                                    modifier = Modifier.fillMaxWidth(),
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                                ) {
                                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                                        RadioButton(
                                                                            selected = isCardSelected,
                                                                            onClick = { 
                                                                                selectedSavedCardId = card.id
                                                                                cardNo = ""
                                                                                cardExpiry = ""
                                                                                cardHolderName = ""
                                                                            },
                                                                            colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFBD4B2A))
                                                                        )
                                                                        Spacer(modifier = Modifier.width(6.dp))
                                                                        Column {
                                                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                                                Text(card.cardName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723))
                                                                                Spacer(modifier = Modifier.width(6.dp))
                                                                                Box(
                                                                                    modifier = Modifier
                                                                                        .background(Color(0xFFE0F2F1), RoundedCornerShape(4.dp))
                                                                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                                                                ) {
                                                                                    Text(card.cardType, fontSize = 7.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00796B))
                                                                                }
                                                                            }
                                                                            Text(card.cardNumberMasked, fontSize = 10.sp, color = Color.DarkGray)
                                                                            Text("Holder: ${card.cardHolder}", fontSize = 9.sp, color = Color.Gray)
                                                                        }
                                                                    }
                                                                    
                                                                    if (isCardSelected) {
                                                                        OutlinedTextField(
                                                                            value = cardCvv,
                                                                            onValueChange = { if (it.length <= 3 && it.all { c -> c.isDigit() }) cardCvv = it },
                                                                            label = { Text("CVV", fontSize = 8.sp) },
                                                                            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                                                                            modifier = Modifier.width(64.dp).height(46.dp),
                                                                            singleLine = true,
                                                                            shape = RoundedCornerShape(6.dp),
                                                                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFBD4B2A))
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        }

                                                        // Option to Add New Card
                                                        val isAddNewSelected = selectedSavedCardId == null
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .background(if (isAddNewSelected) Color(0xFFFCF4E9) else Color(0xFFF9F7F4))
                                                                .border(1.dp, if (isAddNewSelected) Color(0xFFBD4B2A) else Color(0xFFEFECE6), RoundedCornerShape(8.dp))
                                                                .clickable { 
                                                                    selectedSavedCardId = null
                                                                    cardCvv = ""
                                                                }
                                                                .padding(10.dp)
                                                        ) {
                                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                                RadioButton(
                                                                    selected = isAddNewSelected,
                                                                    onClick = { 
                                                                        selectedSavedCardId = null
                                                                        cardCvv = ""
                                                                    },
                                                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFBD4B2A))
                                                                )
                                                                Spacer(modifier = Modifier.width(6.dp))
                                                                Text("Add New Card", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723))
                                                            }
                                                        }

                                                        if (selectedSavedCardId == null) {
                                                            Spacer(modifier = Modifier.height(4.dp))
                                                            OutlinedTextField(
                                                                value = cardNo,
                                                                onValueChange = { input ->
                                                                    val digits = input.filter { it.isDigit() }
                                                                    if (digits.length <= 16) {
                                                                        cardNo = digits.chunked(4).joinToString(" ")
                                                                    }
                                                                },
                                                                placeholder = { Text("Card Number (16-digits)", fontSize = 11.sp) },
                                                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                                                shape = RoundedCornerShape(6.dp),
                                                                singleLine = true,
                                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFBD4B2A))
                                                            )
                                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                                OutlinedTextField(
                                                                    value = cardExpiry,
                                                                    onValueChange = { input ->
                                                                        val cleaned = input.filter { it.isDigit() || it == '/' }
                                                                        if (cleaned.length <= 5) {
                                                                            var formatted = cleaned.replace("/", "")
                                                                            if (formatted.length >= 2) {
                                                                                formatted = formatted.substring(0, 2) + "/" + formatted.substring(2)
                                                                            }
                                                                            cardExpiry = formatted
                                                                        }
                                                                    },
                                                                    placeholder = { Text("MM/YY", fontSize = 11.sp) },
                                                                    modifier = Modifier.weight(1f).height(48.dp),
                                                                    shape = RoundedCornerShape(6.dp),
                                                                    singleLine = true,
                                                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFBD4B2A))
                                                                )
                                                                OutlinedTextField(
                                                                    value = cardCvv,
                                                                    onValueChange = { if (it.length <= 3 && it.all { c -> c.isDigit() }) cardCvv = it },
                                                                    placeholder = { Text("CVV", fontSize = 11.sp) },
                                                                    modifier = Modifier.weight(1f).height(48.dp),
                                                                    shape = RoundedCornerShape(6.dp),
                                                                    singleLine = true,
                                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFBD4B2A))
                                                                )
                                                            }
                                                            OutlinedTextField(
                                                                value = cardHolderName,
                                                                onValueChange = { cardHolderName = it },
                                                                placeholder = { Text("Card Holder Name", fontSize = 11.sp) },
                                                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                                                shape = RoundedCornerShape(6.dp),
                                                                singleLine = true,
                                                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFBD4B2A))
                                                            )
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                modifier = Modifier.fillMaxWidth()
                                                            ) {
                                                                Checkbox(
                                                                    checked = saveCardChecked,
                                                                    onCheckedChange = { saveCardChecked = it },
                                                                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFFBD4B2A))
                                                                )
                                                                Text("Save card securely for future transactions", fontSize = 9.5.sp, color = Color.Gray)
                                                            }
                                                        }
                                                    }
                                                }
                                                "Net Banking" -> {
                                                    Column(modifier = Modifier.padding(16.dp)) {
                                                        Text("Popular Banks", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                                        Spacer(modifier = Modifier.height(6.dp))
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            listOf("SBI", "HDFC", "ICICI", "AXIS").forEach { bank ->
                                                                val bankSelected = selectedBank == bank
                                                                Box(
                                                                    modifier = Modifier
                                                                        .weight(1f)
                                                                        .clip(RoundedCornerShape(8.dp))
                                                                        .background(if (bankSelected) Color(0xFFFCF4E9) else Color(0xFFF5F2EC))
                                                                        .border(1.2.dp, if (bankSelected) Color(0xFFBD4B2A) else Color.Transparent, RoundedCornerShape(8.dp))
                                                                        .clickable { selectedBank = bank }
                                                                        .padding(vertical = 8.dp),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Text(
                                                                        text = bank, 
                                                                        fontSize = 11.sp, 
                                                                        fontWeight = if (bankSelected) FontWeight.Bold else FontWeight.Normal, 
                                                                        color = if (bankSelected) Color(0xFFBD4B2A) else Color.Gray
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                                "Mobile Wallets" -> {
                                                    Column(modifier = Modifier.padding(16.dp)) {
                                                        Text("Popular Wallets", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                                        Spacer(modifier = Modifier.height(6.dp))
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            listOf("Paytm Wallet", "PhonePe Wallet", "Amazon Pay").forEach { wallet ->
                                                                val walletSelected = selectedWallet == wallet
                                                                Box(
                                                                    modifier = Modifier
                                                                        .weight(1f)
                                                                        .clip(RoundedCornerShape(8.dp))
                                                                        .background(if (walletSelected) Color(0xFFFCF4E9) else Color(0xFFF5F2EC))
                                                                        .border(1.2.dp, if (walletSelected) Color(0xFFBD4B2A) else Color.Transparent, RoundedCornerShape(8.dp))
                                                                        .clickable { selectedWallet = wallet }
                                                                        .padding(vertical = 8.dp),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Text(
                                                                        text = wallet, 
                                                                        fontSize = 10.sp, 
                                                                        fontWeight = if (walletSelected) FontWeight.Bold else FontWeight.Normal, 
                                                                        color = if (walletSelected) Color(0xFFBD4B2A) else Color.Gray,
                                                                        textAlign = TextAlign.Center
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                                "Cash on Delivery (COD)" -> {
                                                    Text(
                                                        text = "✓ Contactless COD available. Please keep exact change ready upon home delivery.",
                                                        fontSize = 11.sp,
                                                        color = Color(0xFF2E7D32),
                                                        fontWeight = FontWeight.SemiBold,
                                                        modifier = Modifier.padding(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))
                                    Divider(color = Color(0xFFF5EFEB))
                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Safety Badges
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceAround,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(imageVector = Icons.Default.Lock, contentDescription = "SSL Secure", tint = Color(0xFF4A7C59), modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text("256-Bit SSL Secure", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Return Policy", tint = Color(0xFFBD4B2A), modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text("7-Day Return/Refund", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "No Spill Gasket", tint = Color(0xFF4A7C59), modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text("Spill-Proof Jars", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Saved for Later Section
                    if (savedForLaterItems.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Saved for Later (${savedForLaterItems.size})",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF3E2723),
                                fontFamily = FontFamily.Serif
                            )
                            Text(
                                text = "These items are kept here to purchase later.",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }

                        items(savedForLaterItems) { itemWithDetails ->
                            SavedForLaterItemRow(
                                itemWithDetails = itemWithDetails,
                                onMoveToCart = { viewModel.setSaveForLater(itemWithDetails.item.id, false) },
                                onRemove = { viewModel.removeCartItem(itemWithDetails.item.id) }
                            )
                        }
                    }

                    // Recommended Products horizontal list
                    if (recommendedProducts.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Recommended for You",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF3E2723),
                                fontFamily = FontFamily.Serif
                            )
                            Text(
                                text = "Perfect traditional pairings with your pickle choices.",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(recommendedProducts) { product ->
                                    Card(
                                        modifier = Modifier
                                            .width(160.dp)
                                            .clickable {
                                                viewModel.addToCart(product, 1, product.weightOptions.first())
                                            }
                                            .testTag("recommended_${product.id}"),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        border = BorderStroke(1.dp, Color(0xFFF5EFEB)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            // Mini Drawing
                                            Box(
                                                modifier = Modifier
                                                    .size(60.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(Color(0xFFFCF9F2))
                                                    .padding(4.dp)
                                                    .align(Alignment.CenterHorizontally),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (product.id == "p_mango") {
                                                    MangoPickle900gJarDrawing(modifier = Modifier.fillMaxSize())
                                                } else if (product.category == "Pickles" || product.category == "Vinegar") {
                                                    val drawingColor = when {
                                                        product.id == "p_green_chilli" -> Color(0xFF4A7C59)
                                                        product.id == "p_lemon" -> Color(0xFFFFD54F)
                                                        product.id == "p_garlic" -> Color(0xFFD7CCC8)
                                                        product.category == "Vinegar" -> Color(0xFF7B1FA2)
                                                        else -> Color(0xFFE65100)
                                                    }
                                                    PickleJarDrawing(modifier = Modifier.fillMaxSize(), accentColor = drawingColor)
                                                } else {
                                                    GheePotDrawing(modifier = Modifier.fillMaxSize())
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = product.name,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF3E2723),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "₹${product.basePrice.toInt()}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFBD4B2A)
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Button(
                                                onClick = { viewModel.addToCart(product, 1, product.weightOptions.first()) },
                                                modifier = Modifier.fillMaxWidth().height(30.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A7C59)),
                                                contentPadding = PaddingValues(0.dp),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text("Quick Add", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Recently Viewed Section
                    if (recentlyViewed.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Recently Viewed",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF3E2723),
                                fontFamily = FontFamily.Serif
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(recentlyViewed) { product ->
                                    Card(
                                        modifier = Modifier
                                            .width(140.dp)
                                            .clickable {
                                                viewModel.addToCart(product, 1, product.weightOptions.first())
                                            }
                                            .testTag("recent_view_${product.id}"),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        border = BorderStroke(1.dp, Color(0xFFF5EFEB)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            // Mini Drawing
                                            Box(
                                                modifier = Modifier
                                                    .size(50.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(Color(0xFFFCF9F2))
                                                    .padding(4.dp)
                                                    .align(Alignment.CenterHorizontally),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (product.id == "p_mango") {
                                                    MangoPickle900gJarDrawing(modifier = Modifier.fillMaxSize())
                                                } else if (product.category == "Pickles" || product.category == "Vinegar") {
                                                    val drawingColor = when {
                                                        product.id == "p_green_chilli" -> Color(0xFF4A7C59)
                                                        product.id == "p_lemon" -> Color(0xFFFFD54F)
                                                        product.id == "p_garlic" -> Color(0xFFD7CCC8)
                                                        product.category == "Vinegar" -> Color(0xFF7B1FA2)
                                                        else -> Color(0xFFE65100)
                                                    }
                                                    PickleJarDrawing(modifier = Modifier.fillMaxSize(), accentColor = drawingColor)
                                                } else {
                                                    GheePotDrawing(modifier = Modifier.fillMaxSize())
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = product.name,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF3E2723),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "₹${product.basePrice.toInt()}",
                                                fontSize = 10.sp,
                                                color = Color(0xFFBD4B2A),
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Button(
                                                onClick = { viewModel.addToCart(product, 1, product.weightOptions.first()) },
                                                modifier = Modifier.fillMaxWidth().height(26.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD4B2A)),
                                                contentPadding = PaddingValues(0.dp),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text("Quick Add", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Sticky Bottom Checkout Button Row
            if (activeCartItems.isNotEmpty()) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                    tonalElevation = 8.dp,
                    shadowElevation = 8.dp,
                    color = Color.White
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Total to Pay", fontSize = 11.sp, color = Color.Gray)
                                Text("₹${finalTotal.toInt()}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color(0xFFBD4B2A))
                            }

                            Button(
                                onClick = {
                                    if (isFormValid) {
                                        focusManager.clearFocus()
                                        viewModel.executeCheckout()
                                    } else {
                                        coroutineScope.launch {
                                            // Scroll to delivery address section item
                                            listState.animateScrollToItem(6)
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .height(46.dp)
                                    .testTag("sticky_checkout_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isFormValid) Color(0xFFBD4B2A) else Color(0xFF4A7C59)
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = if (isFormValid) "Place Order • ₹${finalTotal.toInt()}" else "Fill Delivery Info ⬇",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CartItemRow(
    cartWithDetails: CartItemWithDetails,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit,
    onSaveForLater: () -> Unit
) {
    val product = cartWithDetails.product
    val cartItem = cartWithDetails.item

    Card(
        modifier = Modifier.fillMaxWidth().testTag("cart_item_${product.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFCF9F2))
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (product.id == "p_mango" && cartItem.weightOption == "900g") {
                        MangoPickle900gJarDrawing(modifier = Modifier.fillMaxSize())
                    } else if (product.category == "Pickles" || product.category == "Vinegar") {
                        val drawingColor = when {
                            product.id == "p_green_chilli" -> Color(0xFF4A7C59)
                            product.id == "p_lemon" -> Color(0xFFFFD54F)
                            product.id == "p_garlic" -> Color(0xFFD7CCC8)
                            product.category == "Vinegar" -> Color(0xFF7B1FA2)
                            else -> Color(0xFFE65100)
                        }
                        PickleJarDrawing(modifier = Modifier.fillMaxSize(), accentColor = drawingColor)
                    } else {
                        GheePotDrawing(modifier = Modifier.fillMaxSize())
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Pack: ${cartItem.weightOption}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "₹${cartWithDetails.itemPrice.toInt()}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFBD4B2A)
                    )
                }

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(36.dp).testTag("remove_item_${product.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remove",
                        tint = Color(0xFFBD4B2A),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Divider(color = Color(0xFFF5EFEB), thickness = 1.dp)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .border(1.dp, Color(0xFFE0D9D0), RoundedCornerShape(8.dp))
                        .background(Color(0xFFFCF9F2))
                ) {
                    IconButton(
                        onClick = onDecrease,
                        modifier = Modifier.size(36.dp).testTag("qty_decrease_${product.id}")
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = Color.DarkGray, modifier = Modifier.size(16.dp))
                    }
                    Text(
                        text = cartItem.quantity.toString(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723),
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    IconButton(
                        onClick = onIncrease,
                        modifier = Modifier.size(36.dp).testTag("qty_increase_${product.id}")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase", tint = Color.DarkGray, modifier = Modifier.size(16.dp))
                    }
                }

                TextButton(
                    onClick = onSaveForLater,
                    modifier = Modifier.testTag("save_for_later_${product.id}"),
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF4A7C59))
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Save for Later",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Save for Later",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun SavedForLaterItemRow(
    itemWithDetails: CartItemWithDetails,
    onMoveToCart: () -> Unit,
    onRemove: () -> Unit
) {
    val product = itemWithDetails.product
    val cartItem = itemWithDetails.item

    Card(
        modifier = Modifier.fillMaxWidth().testTag("saved_item_${product.id}"),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFBF9F6)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFEDE8E2))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.White)
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (product.id == "p_mango" && cartItem.weightOption == "900g") {
                        MangoPickle900gJarDrawing(modifier = Modifier.fillMaxSize())
                    } else if (product.category == "Pickles" || product.category == "Vinegar") {
                        val drawingColor = when {
                            product.id == "p_green_chilli" -> Color(0xFF4A7C59)
                            product.id == "p_lemon" -> Color(0xFFFFD54F)
                            product.id == "p_garlic" -> Color(0xFFD7CCC8)
                            product.category == "Vinegar" -> Color(0xFF7B1FA2)
                            else -> Color(0xFFE65100)
                        }
                        PickleJarDrawing(modifier = Modifier.fillMaxSize(), accentColor = drawingColor)
                    } else {
                        GheePotDrawing(modifier = Modifier.fillMaxSize())
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF5D4037),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Pack: ${cartItem.weightOption} • Qty: ${cartItem.quantity}",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "₹${itemWithDetails.itemPrice.toInt()}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFBD4B2A)
                    )
                }

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(32.dp).testTag("delete_saved_${product.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onMoveToCart,
                modifier = Modifier.fillMaxWidth().height(36.dp).testTag("move_to_cart_${product.id}"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A7C59)),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.Default.ShoppingCart, contentDescription = "Move to Cart", tint = Color.White, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Move to Active Cart", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
