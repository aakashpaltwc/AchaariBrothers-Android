package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.OrderEntity
import com.example.data.Product
import com.example.data.ProductCatalog
import com.example.ui.AchaariViewModel
import com.example.ui.CartItemWithDetails
import com.example.ui.components.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchaariAppContent(
    viewModel: AchaariViewModel,
    modifier: Modifier = Modifier
) {
    var currentTab by remember { mutableStateOf(AchaariTab.SHOP) }
    val selectedProduct by viewModel.selectedProduct.collectAsState()
    val showSuccessDialog by viewModel.showOrderSuccessDialog.collectAsState()
    val lastOrderId by viewModel.lastPlacedOrderId.collectAsState()
    var showAccountDialog by remember { mutableStateOf(false) }
    var showCategoriesMenu by remember { mutableStateOf(false) }
    val loggedInUser by viewModel.loggedInUser.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    AchaariHorizontalLogo(
                        modifier = Modifier.padding(start = 4.dp),
                        showSubtitle = true
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFFFFDF9)
                ),
                actions = {
                    Box {
                        IconButton(
                            onClick = { showCategoriesMenu = true },
                            modifier = Modifier.testTag("categories_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Category,
                                contentDescription = "Product Categories",
                                tint = Color(0xFF4A7C59)
                            )
                        }
                        DropdownMenu(
                            expanded = showCategoriesMenu,
                            onDismissRequest = { showCategoriesMenu = false },
                            modifier = Modifier.background(Color(0xFFFFFDF9))
                        ) {
                            DropdownMenuItem(
                                text = { Text("All Categories", fontWeight = FontWeight.Bold, color = Color(0xFF3E2723)) },
                                onClick = {
                                    viewModel.selectCategory("All")
                                    currentTab = AchaariTab.SHOP
                                    showCategoriesMenu = false
                                }
                            )
                            Divider(color = Color(0xFFE0D9D0))
                            listOf("Pickles", "Ghee", "Jaggery", "Vinegar").forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category, color = Color(0xFF3E2723)) },
                                    onClick = {
                                        viewModel.selectCategory(category)
                                        currentTab = AchaariTab.SHOP
                                        showCategoriesMenu = false
                                    }
                                )
                            }
                        }
                    }
                    IconButton(onClick = { currentTab = AchaariTab.SUPPORT }) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "About us",
                            tint = Color(0xFF4A7C59)
                        )
                    }
                    IconButton(onClick = { showAccountDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "My Account",
                            tint = if (loggedInUser != null) Color(0xFF4A7C59) else Color(0xFFBD4B2A)
                        )
                    }
                }
            )
        },
        bottomBar = {
            AchaariBottomNavigation(
                currentTab = currentTab,
                onTabSelected = { currentTab = it }
            )
        },
        containerColor = Color(0xFFFCF9F2) // Warm cream background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Screen switching
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "TabTransition"
            ) { tab ->
                when (tab) {
                    AchaariTab.SHOP -> ShopTabContent(viewModel = viewModel, onProductClick = { viewModel.selectProduct(it) })
                    AchaariTab.FAVORITES -> FavoritesTabContent(viewModel = viewModel, onProductClick = { viewModel.selectProduct(it) })
                    AchaariTab.CART -> CartTabContent(viewModel = viewModel, onShopNowClick = { currentTab = AchaariTab.SHOP })
                    AchaariTab.COUPONS -> CouponsTabContent(viewModel = viewModel, onShopClick = { currentTab = AchaariTab.SHOP })
                    AchaariTab.ORDERS -> OrdersTabContent(
                        viewModel = viewModel,
                        onLoginClick = { showAccountDialog = true },
                        onShopClick = { currentTab = AchaariTab.SHOP }
                    )
                    AchaariTab.SUPPORT -> SupportTabContent(viewModel = viewModel)
                }
            }

            // Product Detail Overlay
            selectedProduct?.let { product ->
                ProductDetailOverlay(
                    product = product,
                    viewModel = viewModel,
                    onDismiss = { viewModel.selectProduct(null) }
                )
            }

            // Account Dialog Overlay
            if (showAccountDialog) {
                AccountAuthDialog(
                    viewModel = viewModel,
                    onDismiss = { showAccountDialog = false }
                )
            }

            // Order Success Dialog Overlay
            if (showSuccessDialog && lastOrderId != null) {
                OrderSuccessDialog(
                    orderId = lastOrderId!!,
                    onDismiss = {
                        viewModel.dismissSuccessDialog()
                        currentTab = AchaariTab.ORDERS
                    }
                )
            }
        }
    }
}

enum class AchaariTab(val title: String, val iconSelected: ImageVector, val iconUnselected: ImageVector) {
    SHOP("Shop", Icons.Default.Home, Icons.Outlined.Home),
    FAVORITES("Favorites", Icons.Default.Favorite, Icons.Default.FavoriteBorder),
    CART("Cart", Icons.Default.ShoppingCart, Icons.Default.ShoppingCart),
    COUPONS("Coupons", Icons.Default.Star, Icons.Outlined.Star),
    ORDERS("Orders", Icons.Default.Receipt, Icons.Default.Receipt),
    SUPPORT("Support", Icons.Default.Info, Icons.Default.Info)
}

@Composable
fun AchaariBottomNavigation(
    currentTab: AchaariTab,
    onTabSelected: (AchaariTab) -> Unit
) {
    NavigationBar(
        containerColor = Color(0xFFFFFDF9),
        tonalElevation = 8.dp
    ) {
        AchaariTab.values().forEach { tab ->
            val isSelected = currentTab == tab
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) tab.iconSelected else tab.iconUnselected,
                        contentDescription = tab.title,
                        tint = if (isSelected) Color(0xFFBD4B2A) else Color(0xFF8D6E63)
                    )
                },
                label = {
                    Text(
                        text = tab.title,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color(0xFFBD4B2A) else Color(0xFF8D6E63)
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color(0xFFFCF4E9)
                )
            )
        }
    }
}

// --- SHOP TAB SCREEN ---

@Composable
fun ShopTabContent(
    viewModel: AchaariViewModel,
    onProductClick: (Product) -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val favorites by viewModel.favorites.collectAsState()

    val filteredProducts = remember(searchQuery, selectedCategory) {
        ProductCatalog.products.filter { product ->
            val matchesSearch = product.name.contains(searchQuery, ignoreCase = true) ||
                    product.description.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategory == "All" || product.category == selectedCategory
            matchesSearch && matchesCategory
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Banner Slider / Promo Header
        PromoBanner()

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text("Search delicious pickles & pure ghee...", color = Color.Gray, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color(0xFFBD4B2A)) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = Color.Gray)
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFBD4B2A),
                unfocusedBorderColor = Color(0xFFE0D9D0),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        // Categories Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All", "Pickles", "Ghee", "Jaggery", "Vinegar").forEach { category ->
                val isSelected = selectedCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectCategory(category) },
                    label = {
                        Text(
                            text = category,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else Color(0xFF5D4037)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFFBD4B2A),
                        containerColor = Color(0xFFFFFDF9)
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = Color(0xFFE0D9D0),
                        selectedBorderColor = Color(0xFFBD4B2A)
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
            }
        }

        // Product Catalog Grid
        if (filteredProducts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "No products found",
                        tint = Color.Gray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No products found for '$searchQuery'",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Gray
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredProducts) { product ->
                    val isFav = favorites.any { it.id == product.id }
                    ProductCard(
                        product = product,
                        isFavorite = isFav,
                        onProductClick = { onProductClick(product) },
                        onFavoriteToggle = { viewModel.toggleFavorite(product) },
                        onAddToCartDirect = { viewModel.addToCart(product, 1, product.weightOptions.first()) }
                    )
                }
            }
        }
    }
}

@Composable
fun PromoBanner() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .height(110.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFBD4B2A))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF8B1E04), Color(0xFFBD4B2A), Color(0xFFE65100))
                    )
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFFFD54F))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "100% NATURAL",
                        color = Color(0xFF3E2723),
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Aged Under the Sun",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    fontFamily = FontFamily.Serif
                )
                Text(
                    text = "Free Shipping on Orders above ₹500",
                    color = Color(0xFFFFCC80),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            // Cute custom tiny drawing on banner
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color(0x22FFFFFF))
                    .padding(8.dp)
            ) {
                PickleJarDrawing(modifier = Modifier.fillMaxSize(), accentColor = Color(0xFFFFD54F))
            }
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    isFavorite: Boolean,
    onProductClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onAddToCartDirect: () -> Unit,
    isOutOfStock: Boolean = (product.id == "p_carrot" || product.id == "p_redish")
) {
    val mrpPrice = (product.basePrice * 1.25).toInt()
    val discountedPrice = product.basePrice.toInt()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (!isOutOfStock) {
                    Modifier.clickable { onProductClick() }
                } else {
                    Modifier
                }
            )
            .shadow(AchaariElevation.Level1, AchaariShapes.Medium)
            .border(1.dp, AchaariDesign.border(), AchaariShapes.Medium),
        colors = CardDefaults.cardColors(
            containerColor = AchaariDesign.surface()
        ),
        shape = AchaariShapes.Medium
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Product Drawing Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    AchaariDesign.primaryColor().copy(alpha = 0.05f),
                                    AchaariDesign.background().copy(alpha = 0.1f)
                                )
                            )
                        )
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Actual Custom Drawings
                    if (product.category == "Pickles" || product.category == "Vinegar") {
                        val drawingColor = when {
                            product.id == "p_green_chilli" -> Color(0xFF3B7A57)
                            product.id == "p_lemon" -> Color(0xFFFFC107)
                            product.id == "p_garlic" -> Color(0xFFD7CCC8)
                            product.category == "Vinegar" -> Color(0xFF7B1FA2)
                            else -> AchaariDesign.primaryColor()
                        }
                        PickleJarDrawing(modifier = Modifier.fillMaxSize(), accentColor = drawingColor)
                    } else {
                        GheePotDrawing(modifier = Modifier.fillMaxSize())
                    }

                    // Semi-transparent overlay and "SOLD OUT" badge if out of stock
                    if (isOutOfStock) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.White.copy(alpha = 0.6f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFE53935), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "SOLD OUT",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                }

                // Description and details
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                        .alpha(if (isOutOfStock) 0.5f else 1.0f)
                ) {
                    // Brand Name
                    Text(
                        text = "ACHAARI BROTHERS",
                        style = AchaariTypography.metadata,
                        color = AchaariDesign.secondaryColor(),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    // Product Name
                    Text(
                        text = product.name,
                        style = AchaariTypography.componentHeading,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Weight Label
                    Text(
                        text = "Pack of ${product.weightOptions.firstOrNull() ?: "75g"}",
                        style = AchaariTypography.metadata,
                        color = AchaariDesign.darkBrown().copy(alpha = 0.6f)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Rating & Reviews
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Rating",
                                tint = Color(0xFFFFB300),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = product.rating.toString(),
                                style = AchaariTypography.metadata,
                                fontWeight = FontWeight.Bold,
                                color = AchaariDesign.darkBrown()
                            )
                        }
                        Text(
                            text = "(${product.reviewsCount})",
                            style = AchaariTypography.metadata,
                            color = AchaariDesign.darkBrown().copy(alpha = 0.5f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Prices and Add button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Prices
                        Column {
                            Text(
                                text = "₹$discountedPrice",
                                style = AchaariTypography.componentHeading,
                                color = AchaariDesign.primaryColor(),
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "₹$mrpPrice MRP",
                                style = AchaariTypography.metadata,
                                textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough,
                                color = AchaariDesign.darkBrown().copy(alpha = 0.4f)
                            )
                        }

                        // Add to Cart / Disabled button
                        if (isOutOfStock) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(AchaariDesign.border(), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Block,
                                    contentDescription = "Out of Stock",
                                    tint = AchaariDesign.darkBrown().copy(alpha = 0.3f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else {
                            IconButton(
                                onClick = onAddToCartDirect,
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(AchaariDesign.primaryColor(), RoundedCornerShape(10.dp))
                                    .testTag("add_to_cart_direct")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add to Cart",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Discount Badge (e.g., "20% OFF") on Top Left
            Box(
                modifier = Modifier
                    .padding(8.dp)
                    .background(
                        color = if (isOutOfStock) Color.Gray else AchaariDesign.successGreen(),
                        shape = RoundedCornerShape(4.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .align(Alignment.TopStart)
            ) {
                Text(
                    text = "20% OFF",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Wishlist Toggle Heart Button on Top Right
            IconButton(
                onClick = onFavoriteToggle,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(32.dp)
                    .background(Color.White.copy(alpha = 0.85f), CircleShape)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Add to Wishlist",
                    tint = if (isFavorite) AchaariDesign.primaryColor() else Color.Gray,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// --- PRODUCT DETAIL OVERLAY SCREEN ---

@Composable
fun ProductDetailOverlay(
    product: Product,
    viewModel: AchaariViewModel,
    onDismiss: () -> Unit
) {
    val favorites by viewModel.favorites.collectAsState()
    val isFav = favorites.any { it.id == product.id }

    var selectedWeight by remember(product.id) { mutableStateOf(product.weightOptions.first()) }
    var quantity by remember(product.id) { mutableStateOf(1) }

    val selectedWeightIndex = product.weightOptions.indexOf(selectedWeight).coerceAtLeast(0)
    val multiplier = product.priceMultipliers.getOrNull(selectedWeightIndex) ?: 1.0
    val singlePrice = product.basePrice * multiplier
    val totalPrice = singlePrice * quantity

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(top = 24.dp)
                .shadow(16.dp, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header details
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFFFCF9F2), Color(0xFFF5EFEB))
                            )
                        )
                ) {
                    // Back button
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(16.dp)
                            .size(40.dp)
                            .background(Color.White, CircleShape)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFFBD4B2A))
                    }

                    // Wishlist button
                    IconButton(
                        onClick = { viewModel.toggleFavorite(product) },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                            .size(40.dp)
                            .background(Color.White, CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = if (isFav) Color(0xFFBD4B2A) else Color.Gray
                        )
                    }

                    // Drawing inside detail header
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 40.dp, bottom = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (product.id == "p_mango" && selectedWeight == "900g") {
                            MangoPickle900gJarDrawing(modifier = Modifier.size(180.dp))
                        } else if (product.category == "Pickles" || product.category == "Vinegar") {
                            val drawingColor = when {
                                product.id == "p_green_chilli" -> Color(0xFF4A7C59)
                                product.id == "p_lemon" -> Color(0xFFFFD54F)
                                product.id == "p_garlic" -> Color(0xFFD7CCC8)
                                product.category == "Vinegar" -> Color(0xFF7B1FA2)
                                else -> Color(0xFFE65100)
                            }
                            PickleJarDrawing(modifier = Modifier.size(180.dp), accentColor = drawingColor)
                        } else {
                            GheePotDrawing(modifier = Modifier.size(180.dp))
                        }
                    }
                }

                // Body content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                ) {
                    // Badges and title
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFE8F5E9))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Veg symbol representation (green circle inside square border)
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .border(1.dp, Color(0xFF4A7C59))
                                        .padding(2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(Color(0xFF4A7C59))
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "100% VEGETARIAN",
                                    color = Color(0xFF4A7C59),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Star",
                                tint = Color(0xFFFFB300),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${product.rating} (${product.reviewsCount} reviews)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = product.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF3E2723),
                        fontFamily = FontFamily.Serif
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    val processingMethod = when (product.category) {
                        "Pickles" -> "Traditionally Matured"
                        "Ghee" -> "Vedic Bilona Method Churned"
                        "Vinegar" -> "Naturally Fermented"
                        "Jaggery" -> "Organic & Unrefined"
                        else -> "Traditionally Prepared"
                    }
                    Text(
                        text = "${product.texture} | $processingMethod",
                        fontSize = 12.sp,
                        color = Color(0xFFBD4B2A),
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "About this item",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = product.description,
                        fontSize = 13.sp,
                        color = Color.DarkGray,
                        lineHeight = 20.sp
                    )

                    // Ingredients Horizontal chips
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Authentic Ingredients",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        product.ingredients.forEach { ing ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFFCF9F2))
                                    .border(1.dp, Color(0xFFE0D9D0), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = ing,
                                    fontSize = 11.sp,
                                    color = Color(0xFF5D4037),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Select Size Options
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Choose Size / Quantity",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        product.weightOptions.forEach { weight ->
                            val isSelected = selectedWeight == weight
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Color(0xFFBD4B2A) else Color.White)
                                    .border(
                                        width = 1.5.dp,
                                        color = if (isSelected) Color(0xFFBD4B2A) else Color(0xFFE0D9D0),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedWeight = weight }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = weight,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else Color(0xFF3E2723)
                                    )
                                    // Calculate relative price for this option
                                    val optIdx = product.weightOptions.indexOf(weight)
                                    val multi = product.priceMultipliers.getOrNull(optIdx) ?: 1.0
                                    Text(
                                        text = "₹${(product.basePrice * multi).toInt()}",
                                        fontSize = 11.sp,
                                        color = if (isSelected) Color(0xFFFFD54F) else Color.Gray,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    // Highlights Checklist
                    Spacer(modifier = Modifier.height(20.dp))
                    product.highlights.forEach { highlight ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Promise",
                                tint = Color(0xFF4A7C59),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = highlight,
                                fontSize = 12.sp,
                                color = Color.DarkGray,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Bottom buy panel
                Surface(
                    tonalElevation = 12.dp,
                    color = Color(0xFFFFFDF9),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Quantity selector
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .border(1.dp, Color(0xFFE0D9D0), RoundedCornerShape(8.dp))
                                .padding(horizontal = 4.dp)
                        ) {
                            IconButton(
                                onClick = { if (quantity > 1) quantity-- },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = Color.Gray)
                            }
                            Text(
                                text = quantity.toString(),
                                modifier = Modifier.padding(horizontal = 12.dp),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF3E2723)
                            )
                            IconButton(
                                onClick = { quantity++ },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase", tint = Color.Gray)
                            }
                        }

                        // Total and Add Button
                        Button(
                            onClick = {
                                viewModel.addToCart(product, quantity, selectedWeight)
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A7C59)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .weight(1f)
                                .padding(start = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = "Add", tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Add • ₹${totalPrice.toInt()}",
                                    fontSize = 14.sp,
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

// --- FAVORITES TAB SCREEN ---

@Composable
fun FavoritesTabContent(
    viewModel: AchaariViewModel,
    onProductClick: (Product) -> Unit
) {
    val favorites by viewModel.favorites.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Your Wishlist",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF3E2723),
            fontFamily = FontFamily.Serif
        )
        Text(
            text = "Save items to buy them later.",
            fontSize = 12.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (favorites.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = "Empty Wishlist",
                        tint = Color.LightGray,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Your Wishlist is empty",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Heart products to save them here.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(favorites) { product ->
                    ProductCard(
                        product = product,
                        isFavorite = true,
                        onProductClick = { onProductClick(product) },
                        onFavoriteToggle = { viewModel.toggleFavorite(product) },
                        onAddToCartDirect = { viewModel.addToCart(product, 1, product.weightOptions.first()) }
                    )
                }
            }
        }
    }
}

// --- CART TAB SCREEN ---

@Composable
fun CartTabContent(
    viewModel: AchaariViewModel,
    onShopNowClick: () -> Unit
) {
    val cartItems by viewModel.cartWithDetails.collectAsState()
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

    if (cartItems.isEmpty()) {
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
                    text = "Fill your cart with homemade pickles & premium ghee.",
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
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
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

            // Cart list
            items(cartItems) { itemWithDetails ->
                CartItemRow(
                    cartWithDetails = itemWithDetails,
                    onIncrease = { viewModel.updateCartQuantity(itemWithDetails.item.id, itemWithDetails.item.quantity + 1) },
                    onDecrease = { viewModel.updateCartQuantity(itemWithDetails.item.id, itemWithDetails.item.quantity - 1) },
                    onRemove = { viewModel.removeCartItem(itemWithDetails.item.id) }
                )
            }

            // Billing Breakdown Card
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
                            Text("Basket Subtotal", fontSize = 13.sp, color = Color.Gray)
                            Text("₹${subtotal.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.DarkGray)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("GST (Food - 5%)", fontSize = 13.sp, color = Color.Gray)
                            Text("₹${gstAmount.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.DarkGray)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Delivery Fee", fontSize = 13.sp, color = Color.Gray)
                            val deliveryText = if (deliveryFee == 0.0) "FREE" else "₹${deliveryFee.toInt()}"
                            Text(
                                text = deliveryText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (deliveryFee == 0.0) Color(0xFF4A7C59) else Color.DarkGray
                            )
                        }

                        if (couponDiscount > 0.0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Coupon Discount (${appliedCoupon})", fontSize = 13.sp, color = Color(0xFFBD4B2A), fontWeight = FontWeight.Bold)
                                Text("-₹${couponDiscount.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBD4B2A))
                            }
                        }

                        if (deliveryFee > 0.0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFFFF3E0))
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = "💡 Add ₹${(500 - subtotal).toInt()} more to get FREE Delivery!",
                                    fontSize = 11.sp,
                                    color = Color(0xFFE65100),
                                    fontWeight = FontWeight.SemiBold
                                )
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
                    modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Delivery Address & Contact",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF3E2723)
                        )
                        Text(
                            text = "Fill in details to place your cash/delivery order.",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )

                        val loggedInUserForCheckout by viewModel.loggedInUser.collectAsState()
                        var showLocalAuthDialog by remember { mutableStateOf(false) }

                        if (showLocalAuthDialog) {
                            AccountAuthDialog(
                                viewModel = viewModel,
                                onDismiss = { showLocalAuthDialog = false }
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (loggedInUserForCheckout == null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFFCF9F2))
                                    .border(1.dp, Color(0xFFE0D9D0), RoundedCornerShape(8.dp))
                                    .clickable { showLocalAuthDialog = true }
                                    .padding(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("🔑", fontSize = 18.sp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Sign in to pre-fill details",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFBD4B2A)
                                        )
                                        Text(
                                            text = "Keep your shipping profile and order history synced.",
                                            fontSize = 10.sp,
                                            color = Color.Gray
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.ArrowForward,
                                        contentDescription = "Login",
                                        tint = Color(0xFFBD4B2A),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFE8F5E9))
                                    .padding(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("✅", fontSize = 18.sp)
                                    Column {
                                        Text(
                                            text = "Logged in as ${loggedInUserForCheckout?.name}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1B4D3E)
                                        )
                                        Text(
                                            text = "Your saved shipping address has been automatically pre-filled.",
                                            fontSize = 10.sp,
                                            color = Color(0xFF3E2723)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Customer Name
                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { viewModel.updateCheckoutName(it) },
                            label = { Text("Your Name", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFBD4B2A),
                                unfocusedBorderColor = Color(0xFFE0D9D0)
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Customer Phone
                        OutlinedTextField(
                            value = customerPhone,
                            onValueChange = { if (it.length <= 10 && it.all { char -> char.isDigit() }) viewModel.updateCheckoutPhone(it) },
                            label = { Text("Mobile Number (10 digits)", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFBD4B2A),
                                unfocusedBorderColor = Color(0xFFE0D9D0)
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Location helpers
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // GPS button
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

                            // PIN Code button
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

                        Spacer(modifier = Modifier.height(8.dp))

                        // Customer Address
                        OutlinedTextField(
                            value = customerAddress,
                            onValueChange = { viewModel.updateCheckoutAddress(it) },
                            label = { Text("Full Shipping Address", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth().height(90.dp),
                            singleLine = false,
                            maxLines = 3,
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFBD4B2A),
                                unfocusedBorderColor = Color(0xFFE0D9D0)
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Payment Methods Title
                        Text(
                            text = "Choose Payment Option",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF3E2723)
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        val paymentOptions = listOf(
                            "Cash on Delivery (COD)",
                            "UPI ID Payment",
                            "UPI Apps (GPay, PhonePe, Paytm)",
                            "Credit & Debit Card",
                            "Net Banking"
                        )
                        paymentOptions.forEach { method ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.updatePaymentMethod(method) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = paymentMethod == method,
                                    onClick = { viewModel.updatePaymentMethod(method) },
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFBD4B2A))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = method, fontSize = 13.sp, color = Color.DarkGray)
                            }

                            // Sub-fields based on method selection
                            if (paymentMethod == method) {
                                when (method) {
                                    "UPI ID Payment" -> {
                                        Column(modifier = Modifier.padding(start = 36.dp, end = 8.dp, bottom = 8.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedTextField(
                                                    value = upiIdInput,
                                                    onValueChange = { upiIdInput = it; upiVerified = false },
                                                    placeholder = { Text("e.g. user@upi", fontSize = 11.sp) },
                                                    modifier = Modifier.weight(1f).height(48.dp),
                                                    shape = RoundedCornerShape(6.dp),
                                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFBD4B2A))
                                                )
                                                Button(
                                                    onClick = { if (upiIdInput.contains("@")) upiVerified = true },
                                                    colors = ButtonDefaults.buttonColors(containerColor = if (upiVerified) Color(0xFF4A7C59) else Color(0xFFBD4B2A)),
                                                    shape = RoundedCornerShape(6.dp),
                                                    modifier = Modifier.height(40.dp)
                                                ) {
                                                    Text(if (upiVerified) "✓ Verified" else "Verify", fontSize = 11.sp, color = Color.White)
                                                }
                                            }
                                        }
                                    }
                                    "UPI Apps (GPay, PhonePe, Paytm)" -> {
                                        Row(
                                            modifier = Modifier.padding(start = 36.dp, bottom = 12.dp, top = 4.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            listOf("Google Pay", "PhonePe", "Paytm").forEach { app ->
                                                val appSelected = selectedUpiApp == app
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(if (appSelected) Color(0xFFFCF4E9) else Color(0xFFF5F2EC))
                                                        .border(1.2.dp, if (appSelected) Color(0xFFBD4B2A) else Color.Transparent, RoundedCornerShape(8.dp))
                                                        .clickable { selectedUpiApp = app }
                                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                                ) {
                                                    Text(app, fontSize = 11.sp, fontWeight = if (appSelected) FontWeight.Bold else FontWeight.Normal, color = if (appSelected) Color(0xFFBD4B2A) else Color.Gray)
                                                }
                                            }
                                        }
                                    }
                                    "Credit & Debit Card" -> {
                                        Column(
                                            modifier = Modifier.padding(start = 36.dp, end = 8.dp, bottom = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = cardNo,
                                                onValueChange = { if (it.length <= 16 && it.all { c -> c.isDigit() }) cardNo = it },
                                                placeholder = { Text("Card Number (16-digits)", fontSize = 11.sp) },
                                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                                shape = RoundedCornerShape(6.dp),
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFBD4B2A))
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedTextField(
                                                    value = cardExpiry,
                                                    onValueChange = { if (it.length <= 5) cardExpiry = it },
                                                    placeholder = { Text("MM/YY", fontSize = 11.sp) },
                                                    modifier = Modifier.weight(1f).height(48.dp),
                                                    shape = RoundedCornerShape(6.dp),
                                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFBD4B2A))
                                                )
                                                OutlinedTextField(
                                                    value = cardCvv,
                                                    onValueChange = { if (it.length <= 3 && it.all { c -> c.isDigit() }) cardCvv = it },
                                                    placeholder = { Text("CVV", fontSize = 11.sp) },
                                                    modifier = Modifier.weight(1f).height(48.dp),
                                                    shape = RoundedCornerShape(6.dp),
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFBD4B2A))
                                                )
                                            }
                                        }
                                    }
                                    "Net Banking" -> {
                                        Row(
                                            modifier = Modifier.padding(start = 36.dp, bottom = 12.dp, top = 4.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            listOf("SBI", "HDFC", "ICICI", "AXIS").forEach { bank ->
                                                val bankSelected = selectedBank == bank
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(if (bankSelected) Color(0xFFFCF4E9) else Color(0xFFF5F2EC))
                                                        .border(1.2.dp, if (bankSelected) Color(0xFFBD4B2A) else Color.Transparent, RoundedCornerShape(8.dp))
                                                        .clickable { selectedBank = bank }
                                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                                ) {
                                                    Text(bank, fontSize = 11.sp, fontWeight = if (bankSelected) FontWeight.Bold else FontWeight.Normal, color = if (bankSelected) Color(0xFFBD4B2A) else Color.Gray)
                                                }
                                            }
                                        }
                                    }
                                    "Cash on Delivery (COD)" -> {
                                        Text(
                                            text = "✓ Please keep exact change ready. Safe & contactless COD option.",
                                            fontSize = 10.5.sp,
                                            color = Color(0xFF4A7C59),
                                            modifier = Modifier.padding(start = 36.dp, bottom = 8.dp),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Big checkout execution button
            item {
                val isFormValid = customerName.isNotBlank() && customerPhone.length == 10 && customerAddress.isNotBlank()

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.executeCheckout()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(bottom = 8.dp),
                    enabled = isFormValid,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFBD4B2A),
                        disabledContainerColor = Color(0xFFE0D9D0)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Place Order • ₹${finalTotal.toInt()}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isFormValid) Color.White else Color.Gray
                    )
                }

                if (!isFormValid) {
                    Text(
                        text = "⚠️ Please fill in Name, 10-digit Phone, and Address to place your order.",
                        fontSize = 11.sp,
                        color = Color(0xFFC84B31),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    )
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
    onRemove: () -> Unit
) {
    val product = cartWithDetails.product
    val cartItem = cartWithDetails.item

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mini Icon Drawing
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

            // Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3E2723),
                    maxLines = 1,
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

            // Quantity adjusters + remove button
            Column(horizontalAlignment = Alignment.End) {
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remove",
                        tint = Color.LightGray,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .border(1.dp, Color(0xFFE0D9D0), RoundedCornerShape(6.dp))
                        .padding(horizontal = 2.dp)
                ) {
                    IconButton(onClick = onDecrease, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = Color.Gray, modifier = Modifier.size(14.dp))
                    }
                    Text(
                        text = cartItem.quantity.toString(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723),
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                    IconButton(onClick = onIncrease, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Default.Add, contentDescription = "Increase", tint = Color.Gray, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

// --- ORDERS SCREEN (HISTORY & TRACKING) ---

@Composable
fun OrdersTabContent(
    viewModel: AchaariViewModel,
    onLoginClick: () -> Unit,
    onShopClick: () -> Unit
) {
    val orders by viewModel.orders.collectAsState()
    val loggedInUser by viewModel.loggedInUser.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Your Orders & Shipment",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF3E2723),
            fontFamily = FontFamily.Serif
        )
        Text(
            text = "Monitor and track your traditional hand-made pickles.",
            fontSize = 12.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (loggedInUser == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFE0D9D0))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFCF4E9)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Security",
                                tint = Color(0xFFBD4B2A),
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Authenticated Order History",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF3E2723)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Log in to your account to view past purchases, manage shipping addresses, track shipping details, and get loyalty benefits.",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = onLoginClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD4B2A)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Sign In / Create Account",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                val guestOrders = orders.filter { it.userEmail == null }
                if (guestOrders.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Recent Guest Checkout Orders",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723),
                        fontFamily = FontFamily.Serif
                    )
                    Text(
                        text = "Orders placed as guest on this device. Sign in with the same email to link them permanently.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    guestOrders.forEach { order ->
                        OrderHistoryCard(
                            order = order,
                            onAdvanceStatus = { id, status -> viewModel.updateOrderStatus(id, status) }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        } else {
            val user = loggedInUser!!
            val userOrders = orders.filter { it.userEmail == user.email }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFF4A7C59), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user.name.take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Account: ${user.name}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B4D3E)
                        )
                        Text(
                            text = "Securely viewing purchases for: ${user.email}",
                            fontSize = 11.sp,
                            color = Color(0xFF3E2723)
                        )
                    }
                }
            }

            if (userOrders.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Receipt,
                            contentDescription = "No orders",
                            tint = Color.LightGray,
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No orders under this account",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Start exploring our collection to place your first order!",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onShopClick,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A7C59)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Browse Pickles & Ghee", color = Color.White)
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(userOrders) { order ->
                        OrderHistoryCard(
                            order = order,
                            onAdvanceStatus = { id, status -> viewModel.updateOrderStatus(id, status) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OrderHistoryCard(
    order: OrderEntity,
    onAdvanceStatus: (String, String) -> Unit
) {
    val sdf = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    val formattedDate = remember(order.timestamp) { sdf.format(Date(order.timestamp)) }

    Card(
        modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // ID and Status header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ID: ${order.orderId}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFBD4B2A)
                    )
                    Text(
                        text = formattedDate,
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFE8F5E9))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = order.status,
                        color = Color(0xFF4A7C59),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color(0xFFF5EFEB))
            Spacer(modifier = Modifier.height(12.dp))

            // Items summary
            Text(
                text = "Items Ordered",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
            Text(
                text = order.itemsSummary,
                fontSize = 13.sp,
                color = Color(0xFF3E2723),
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Total amount & Address info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Deliver To",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                    Text(
                        text = order.customerName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Total Paid",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "₹${order.totalAmount.toInt()}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFBD4B2A)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Simple Timeline Tracker
            Text(
                text = "Shipment Progress",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val stages = listOf("Placed", "Packed", "Shipped", "Delivered")
                val activeStageIndex = when (order.status) {
                    "Order Placed" -> 0
                    "Packed" -> 1
                    "Shipped" -> 2
                    "Out for Delivery" -> 2
                    "Delivered" -> 3
                    else -> 0
                }

                stages.forEachIndexed { idx, stage ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(if (idx <= activeStageIndex) Color(0xFF4A7C59) else Color.LightGray),
                            contentAlignment = Alignment.Center
                        ) {
                            if (idx <= activeStageIndex) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Active",
                                    tint = Color.White,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stage,
                            fontSize = 10.sp,
                            color = if (idx <= activeStageIndex) Color(0xFF4A7C59) else Color.Gray,
                            fontWeight = if (idx <= activeStageIndex) FontWeight.Bold else FontWeight.Normal
                        )
                    }

                    if (idx < stages.lastIndex) {
                        Divider(
                            color = if (idx < activeStageIndex) Color(0xFF4A7C59) else Color.LightGray,
                            modifier = Modifier.weight(1f).padding(horizontal = 4.dp).height(2.dp)
                        )
                    }
                }
            }

            // Interactive simulation button for shipment tracking status
            val nextStatus = when (order.status) {
                "Order Placed" -> "Packed"
                "Packed" -> "Shipped"
                "Shipped" -> "Delivered"
                else -> null
            }

            if (nextStatus != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = Color(0xFFF5EFEB))
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Shipment Testing:",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    OutlinedButton(
                        onClick = { onAdvanceStatus(order.orderId, nextStatus) },
                        modifier = Modifier.height(28.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF4A7C59)),
                        border = BorderStroke(1.dp, Color(0xFF4A7C59).copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "Advance to '$nextStatus'",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// --- ABOUT & SUPPORT TAB SCREEN (OUR STORY) ---

@Composable
fun SupportTabContent(
    viewModel: AchaariViewModel
) {
    val supportName by viewModel.supportName.collectAsState()
    val supportEmail by viewModel.supportEmail.collectAsState()
    val supportInquiryType by viewModel.supportInquiryType.collectAsState()
    val supportMessage by viewModel.supportMessage.collectAsState()
    val successMsg by viewModel.supportSuccessMessage.collectAsState()

    val focusManager = LocalFocusManager.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Big Brand Logo Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                AchaariLogo(modifier = Modifier.size(110.dp))
            }
        }

        // Hero Story Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF4A7C59)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "OUR STORY",
                        color = Color(0xFFFFD54F),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Akky & Paul's Heritage",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Growing up, our house was always filled with the heavy aroma of boiling butter and raw mangoes curing in the courtyard. Guided by recipes handed down from our grandmother, we started Achaari Brothers to bring back authentic, chemical-free, sun-aged Indian pickles and pure grass-fed ghee back into modern Indian kitchens.\n\nEvery jar we seal is a piece of our home.",
                        color = Color(0xFFE8F5E9),
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // Quality Commitments
        item {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "The Achaari Promise",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val promises = listOf(
                        "☀️ Aged Under Sun" to "We cure our pickles in traditional ceramic jars (Barnis) under direct sunlight for up to 45 days. No shortcut acids.",
                        "🫗 Pure Mustard Oil" to "We only use cold-pressed premium mustard oil which acts as a completely natural preservative.",
                        "🪵 Vedic Bilona Churned" to "Our A2 Ghee is hand-churned from curd, then slowly boiled over wood-fire wood for rich graininess (Danedar).",
                        "🧪 Zero Preservatives" to "Absolutely no synthetic colors, artificial vinegar, or chemical preservatives. Ever."
                    )

                    promises.forEach { (title, desc) ->
                        Row(modifier = Modifier.padding(vertical = 6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFBD4B2A))
                                    .align(Alignment.Top)
                                    .padding(top = 4.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBD4B2A))
                                Text(text = desc, fontSize = 11.sp, color = Color.Gray, lineHeight = 16.sp)
                            }
                        }
                    }
                }
            }
        }

        // Support & Inquiries form
        item {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Wholesale & Custom Orders",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723)
                    )
                    Text(
                        text = "Interested in bulk orders, weddings, or corporate gifts? Drop us a line directly!",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (successMsg != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE8F5E9))
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(
                                    text = successMsg!!,
                                    fontSize = 12.sp,
                                    color = Color(0xFF4A7C59),
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Send another inquiry",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFBD4B2A),
                                    modifier = Modifier.clickable { viewModel.clearSupportSuccess() }
                                )
                            }
                        }
                    } else {
                        // Support fields
                        OutlinedTextField(
                            value = supportName,
                            onValueChange = { viewModel.updateSupportName(it) },
                            label = { Text("Your Name", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFBD4B2A),
                                unfocusedBorderColor = Color(0xFFE0D9D0)
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = supportEmail,
                            onValueChange = { viewModel.updateSupportEmail(it) },
                            label = { Text("Your Email Address", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFBD4B2A),
                                unfocusedBorderColor = Color(0xFFE0D9D0)
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Inquiry Type",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF3E2723)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("General Inquiry", "Bulk/Wholesale", "Custom Gifting", "Feedback").forEach { type ->
                                val isSelected = supportInquiryType == type
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { viewModel.updateSupportInquiryType(type) },
                                    label = { Text(type, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFFBD4B2A),
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = supportMessage,
                            onValueChange = { viewModel.updateSupportMessage(it) },
                            label = { Text("Describe what you need...", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth().height(100.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFBD4B2A),
                                unfocusedBorderColor = Color(0xFFE0D9D0)
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        val isFormValid = supportName.isNotBlank() && supportMessage.isNotBlank()
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                viewModel.submitSupportInquiry()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = isFormValid,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4A7C59),
                                disabledContainerColor = Color(0xFFE0D9D0)
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Submit Inquiry", color = Color.White)
                        }
                    }
                }
            }
        }

        // --- HELP CENTER & COMPLIANCE POLICIES ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📖 Help Center & Policies",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723)
                    )
                    Text(
                        text = "Everything you need to know about cancellations, refunds, shipping, and quality assurance.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    val policies = listOf(
                        "Terms and Conditions" to "By using the Achaari Platform, you agree to buy fresh natural products cured under hygienic sunlight conditions. Any commercial misuse or automated scraping of the platform is strictly prohibited.",
                        "Refund and Cancellation Policy" to "This Refund and Cancellation Policy outlines how you can cancel or seek a refund for a product/service that you have purchased through the Platform.",
                        "Cancellation Policy" to "Cancellations will only be considered if the request is made on the same day of placing the order. However, cancellation requests may not be entertained if the orders have already been communicated to the sellers/merchants listed on the Platform and they have initiated the shipping process, or if the product is already out for delivery. In such cases, you may choose to reject the product at the time of delivery.",
                        "Perishable Products" to "9990337779 / Achaari does not accept returns or refunds for perishable products such as fresh oil pickles once unsealed, unless arrived in a completely damaged condition.",
                        "Damaged or Defective Products" to "Any physical damage to glass jars, oil leakage, or seal tampering at the time of transit must be reported with an unboxing video to 9990337779 or orders@achaaribrothers.com within 24 hours for instant replacements.",
                        "Product Not as Expected" to "If you feel the taste differs from home aging expectations, please note our products are 100% natural and variations may occur based on sun intensity and seasonal crop variety. No chemical acidizers are used.",
                        "Manufacturer Warranty Products" to "For artisanal serving ladles or clay storage jars sold on our platform, any manufacture defects are covered for up to 6 months.",
                        "Refund Processing" to "Once approved, refund payments will be credited back via the original payment source (UPI, Credit Card, Net Banking) within 5-7 working business days.",
                        "Privacy Policy" to "We safeguard your contact details, GPS location data, and order history with bank-grade local Room encryption. Your personal identity is never shared or sold to third parties.",
                        "Shipping Policy" to "We ship fresh batches every Monday & Thursday. Standard transit takes 2-4 days across tier-1 cities and 5-7 days for regional locations.",
                        "Return Policy" to "Non-perishable items can be returned within 7 days of delivery. Pickles and ghee can only be replaced or refunded if arrived broken or defective."
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        policies.forEach { (title, content) ->
                            ExpandablePolicyRow(title = title, content = content)
                        }
                    }
                }
            }
        }

        // Contact footer info
        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Phone, contentDescription = "Phone", tint = Color.Gray, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Support: +91 98765 43210", fontSize = 11.sp, color = Color.Gray)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Email, contentDescription = "Email", tint = Color.Gray, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Email: orders@achaaribrothers.com", fontSize = 11.sp, color = Color.Gray)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = "Location", tint = Color.Gray, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Shed 4, Spice Industrial Estate, Banaras, UP", fontSize = 11.sp, color = Color.Gray)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "© 2026 Achaari Brothers. All Rights Reserved.",
                    fontSize = 10.sp,
                    color = Color.LightGray
                )
            }
        }
    }
}

@Composable
fun ExpandablePolicyRow(
    title: String,
    content: String
) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFDFBF7)),
        border = BorderStroke(1.dp, Color(0xFFEFE6D5)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3E2723),
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = Color(0xFFBD4B2A),
                    modifier = Modifier.size(24.dp)
                )
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = content,
                    fontSize = 11.sp,
                    color = Color.DarkGray,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

// --- CONFETTI & ORDER SUCCESS OVERLAY ---

@Composable
fun OrderSuccessDialog(
    orderId: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .shadow(12.dp, RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Pulsating green check icon
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE8F5E9)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Success",
                        tint = Color(0xFF4A7C59),
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Order Placed Successfully!",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF3E2723),
                    fontFamily = FontFamily.Serif,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Your pickles and ghee are being hand-packed with care.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFCF9F2))
                        .border(1.dp, Color(0xFFE0D9D0), RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "ASSIGNED ORDER ID",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = orderId,
                            fontSize = 16.sp,
                            color = Color(0xFFBD4B2A),
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "🚚 Expected Delivery within 3-5 Business Days. Pay via cash or UPI upon delivery.",
                    fontSize = 11.sp,
                    color = Color(0xFF4A7C59),
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD4B2A)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Text("Track Order Progress", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AccountAuthDialog(
    viewModel: AchaariViewModel,
    onDismiss: () -> Unit
) {
    val loggedInUser by viewModel.loggedInUser.collectAsState()
    
    // Form States
    val loginEmail by viewModel.loginEmail.collectAsState()
    val loginPassword by viewModel.loginPassword.collectAsState()
    val loginError by viewModel.loginError.collectAsState()
    
    val signupName by viewModel.signupName.collectAsState()
    val signupEmail by viewModel.signupEmail.collectAsState()
    val signupPhone by viewModel.signupPhone.collectAsState()
    val signupAddress by viewModel.signupAddress.collectAsState()
    val signupPassword by viewModel.signupPassword.collectAsState()
    val signupError by viewModel.signupError.collectAsState()
    
    // Internal state to toggle Login vs Signup
    var isSignUpMode by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }

    // Enhanced Profile Settings States
    var showAvatarPicker by remember { mutableStateOf(false) }
    var editPhoneMode by remember { mutableStateOf(false) }
    var editAddressMode by remember { mutableStateOf(false) }
    var changePasswordMode by remember { mutableStateOf(false) }
    
    var phoneInput by remember { mutableStateOf("") }
    var addressInput by remember { mutableStateOf("") }
    
    var oldPasswordInput by remember { mutableStateOf("") }
    var newPasswordInput by remember { mutableStateOf("") }
    var confirmPasswordInput by remember { mutableStateOf("") }
    
    var statusMessage by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    val avatars = listOf("🌶️", "🧈", "🌿", "🏺", "🍛", "👵", "👨‍🍳", "📦")
    
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(16.dp)
                .shadow(16.dp, RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Color(0xFFE0D9D0))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                // Top Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (loggedInUser != null) Icons.Default.AccountCircle else Icons.Default.Lock,
                            contentDescription = "Auth Icon",
                            tint = Color(0xFFBD4B2A),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (loggedInUser != null) "My Account" else if (isSignUpMode) "Create Account" else "Customer Login",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = Color(0xFF3E2723)
                        )
                    }
                    
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color(0xFFFCF9F2), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = Color(0xFFF5EFEB))
                Spacer(modifier = Modifier.height(16.dp))
                
                // Content area
                Box(modifier = Modifier.weight(1f)) {
                    if (loggedInUser != null) {
                        // PROFILE STATE
                        val user = loggedInUser!!
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Welcome Banner with Profile Pic selection
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFFCF9F2))
                                    .border(1.dp, Color(0xFFE0D9D0), RoundedCornerShape(12.dp))
                                    .padding(16.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFFCF4E9))
                                            .border(1.5.dp, Color(0xFFBD4B2A), CircleShape)
                                            .clickable { showAvatarPicker = !showAvatarPicker },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (user.profilePicUrl != null) {
                                            Text(
                                                text = user.profilePicUrl!!,
                                                fontSize = 28.sp
                                            )
                                        } else {
                                            Text(
                                                text = user.name.take(1).uppercase(),
                                                color = Color(0xFFBD4B2A),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 22.sp
                                            )
                                        }
                                        
                                        // Edit indicator badge
                                        Box(
                                            modifier = Modifier
                                                .size(18.dp)
                                                .background(Color(0xFFBD4B2A), CircleShape)
                                                .align(Alignment.BottomEnd),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Change Pic",
                                                tint = Color.White,
                                                modifier = Modifier.size(10.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = "Namaste, ${user.name}!",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF3E2723)
                                        )
                                        Text(
                                            text = "Achaari Brothers Club Member",
                                            fontSize = 11.sp,
                                            color = Color(0xFF4A7C59),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                            
                            // Avatar Picker Row
                            if (showAvatarPicker) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF6EE)),
                                    border = BorderStroke(1.dp, Color(0xFFBD4B2A).copy(alpha = 0.2f)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "Choose Your Foodie Avatar:",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF3E2723)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            avatars.forEach { av ->
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(CircleShape)
                                                        .background(if (user.profilePicUrl == av) Color(0xFFBD4B2A).copy(alpha = 0.2f) else Color.Transparent)
                                                        .clickable {
                                                            viewModel.updateProfilePicture(av)
                                                            showAvatarPicker = false
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(text = av, fontSize = 20.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Status message banner
                            statusMessage?.let { (success, msg) ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (success) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (success) Icons.Default.Check else Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = if (success) Color(0xFF2E7D32) else Color(0xFFC62828),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = msg,
                                            color = if (success) Color(0xFF1B5E20) else Color(0xFFB71C1C),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                            
                            Text(
                                text = "Account Details",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF3E2723)
                            )
                            
                            // Profile fields list
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White, RoundedCornerShape(12.dp))
                                    .border(1.dp, Color(0xFFF0EAE1), RoundedCornerShape(12.dp))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ProfileDetailRow(
                                    label = "EMAIL ADDRESS",
                                    value = user.email,
                                    icon = Icons.Default.Email
                                )
                                Divider(color = Color(0xFFF9F7F2))
                                
                                // Phone Row with Edit option
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(modifier = Modifier.weight(1f)) {
                                            ProfileDetailRow(
                                                label = "MOBILE NUMBER",
                                                value = user.phone,
                                                icon = Icons.Default.Phone
                                            )
                                        }
                                        TextButton(
                                            onClick = {
                                                phoneInput = user.phone
                                                editPhoneMode = !editPhoneMode
                                                editAddressMode = false
                                                changePasswordMode = false
                                                statusMessage = null
                                            }
                                        ) {
                                            Text(
                                                text = if (editPhoneMode) "Cancel" else "Change",
                                                color = Color(0xFFBD4B2A),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    
                                    if (editPhoneMode) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = phoneInput,
                                                onValueChange = { if (it.length <= 10 && it.all { c -> c.isDigit() }) phoneInput = it },
                                                label = { Text("New Phone Number", fontSize = 10.sp) },
                                                modifier = Modifier.weight(1f),
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = Color(0xFFBD4B2A),
                                                    unfocusedBorderColor = Color(0xFFE0D9D0)
                                                )
                                            )
                                            Button(
                                                onClick = {
                                                    viewModel.updatePhoneNumber(phoneInput) { success, msg ->
                                                        statusMessage = Pair(success, msg)
                                                        if (success) editPhoneMode = false
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A7C59)),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text("Save", fontSize = 11.sp, color = Color.White)
                                            }
                                        }
                                    }
                                }
                                
                                Divider(color = Color(0xFFF9F7F2))
                                
                                // Address Row with Edit option
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(modifier = Modifier.weight(1f)) {
                                            ProfileDetailRow(
                                                label = "DEFAULT SHIPPING ADDRESS",
                                                value = user.address,
                                                icon = Icons.Default.Home
                                            )
                                        }
                                        TextButton(
                                            onClick = {
                                                addressInput = user.address
                                                editAddressMode = !editAddressMode
                                                editPhoneMode = false
                                                changePasswordMode = false
                                                statusMessage = null
                                            }
                                        ) {
                                            Text(
                                                text = if (editAddressMode) "Cancel" else "Change",
                                                color = Color(0xFFBD4B2A),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    
                                    if (editAddressMode) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = addressInput,
                                                onValueChange = { addressInput = it },
                                                label = { Text("Update Shipping Address", fontSize = 10.sp) },
                                                modifier = Modifier.weight(1f),
                                                maxLines = 2,
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = Color(0xFFBD4B2A),
                                                    unfocusedBorderColor = Color(0xFFE0D9D0)
                                                )
                                            )
                                            Button(
                                                onClick = {
                                                    viewModel.updateProfileAddress(addressInput) { success, msg ->
                                                        statusMessage = Pair(success, msg)
                                                        if (success) editAddressMode = false
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A7C59)),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text("Save", fontSize = 11.sp, color = Color.White)
                                            }
                                        }
                                    }
                                }
                            }

                            // Change Password Card
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, Color(0xFFF0EAE1)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clickable {
                                            changePasswordMode = !changePasswordMode
                                            editPhoneMode = false
                                            editAddressMode = false
                                            statusMessage = null
                                            oldPasswordInput = ""
                                            newPasswordInput = ""
                                            confirmPasswordInput = ""
                                        },
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = null,
                                                tint = Color(0xFFBD4B2A),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Change Password",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF3E2723)
                                            )
                                        }
                                        Icon(
                                            imageVector = if (changePasswordMode) Icons.Default.Close else Icons.Default.ArrowForward,
                                            contentDescription = null,
                                            tint = Color.Gray,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    
                                    if (changePasswordMode) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedTextField(
                                                value = oldPasswordInput,
                                                onValueChange = { oldPasswordInput = it },
                                                label = { Text("Current Password", fontSize = 11.sp) },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true,
                                                visualTransformation = PasswordVisualTransformation(),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = Color(0xFFBD4B2A),
                                                    unfocusedBorderColor = Color(0xFFE0D9D0)
                                                )
                                            )
                                            OutlinedTextField(
                                                value = newPasswordInput,
                                                onValueChange = { newPasswordInput = it },
                                                label = { Text("New Password (min 4 chars)", fontSize = 11.sp) },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true,
                                                visualTransformation = PasswordVisualTransformation(),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = Color(0xFFBD4B2A),
                                                    unfocusedBorderColor = Color(0xFFE0D9D0)
                                                )
                                            )
                                            OutlinedTextField(
                                                value = confirmPasswordInput,
                                                onValueChange = { confirmPasswordInput = it },
                                                label = { Text("Confirm New Password", fontSize = 11.sp) },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true,
                                                visualTransformation = PasswordVisualTransformation(),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = Color(0xFFBD4B2A),
                                                    unfocusedBorderColor = Color(0xFFE0D9D0)
                                                )
                                            )
                                            
                                            Button(
                                                onClick = {
                                                    if (newPasswordInput != confirmPasswordInput) {
                                                        statusMessage = Pair(false, "New passwords do not match.")
                                                        return@Button
                                                    }
                                                    viewModel.changePassword(oldPasswordInput, newPasswordInput) { success, msg ->
                                                        statusMessage = Pair(success, msg)
                                                        if (success) {
                                                            changePasswordMode = false
                                                            oldPasswordInput = ""
                                                            newPasswordInput = ""
                                                            confirmPasswordInput = ""
                                                        }
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth().height(38.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD4B2A)),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("Update Password", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                            
                            // Cute club banner
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFE8F5E9))
                                    .padding(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🎁", fontSize = 24.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Free Delivery Active!",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1B4D3E)
                                        )
                                        Text(
                                            text = "You get exclusive discounts on your next authentic sun-dried pickle order.",
                                            fontSize = 10.sp,
                                            color = Color(0xFF3E2723)
                                        )
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Button(
                                onClick = {
                                    viewModel.logout()
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD4B2A)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Logout")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sign Out of Account", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    } else {
                        // LOGIN / SIGNUP VIEW
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            if (!isSignUpMode) {
                                // LOGIN FIELDS
                                Text(
                                    text = "Welcome back! Login to quickly pre-fill your shipping addresses, check order progress, and unlock club rewards.",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )
                                
                                loginError?.let {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 12.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFFFEBEE))
                                            .border(1.dp, Color(0xFFEF9A9A), RoundedCornerShape(8.dp))
                                            .padding(8.dp)
                                    ) {
                                        Text(text = it, color = Color(0xFFC62828), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                
                                OutlinedTextField(
                                    value = loginEmail,
                                    onValueChange = {
                                        viewModel.updateLoginEmail(it)
                                        viewModel.clearLoginError()
                                    },
                                    label = { Text("Email Address", fontSize = 12.sp) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color.Gray) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFFBD4B2A),
                                        unfocusedBorderColor = Color(0xFFE0D9D0)
                                    )
                                )
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                OutlinedTextField(
                                    value = loginPassword,
                                    onValueChange = {
                                        viewModel.updateLoginPassword(it)
                                        viewModel.clearLoginError()
                                    },
                                    label = { Text("Password", fontSize = 12.sp) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Gray) },
                                    trailingIcon = {
                                        IconButton(onClick = { showPassword = !showPassword }) {
                                            Icon(
                                                imageVector = if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                contentDescription = "Toggle password",
                                                tint = Color.Gray
                                            )
                                        }
                                    },
                                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFFBD4B2A),
                                        unfocusedBorderColor = Color(0xFFE0D9D0)
                                    )
                                )
                                
                                Spacer(modifier = Modifier.height(24.dp))
                                
                                Button(
                                    onClick = {
                                        viewModel.login()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A7C59)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Sign In Safely", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("New to Achaari Brothers?", fontSize = 12.sp, color = Color.Gray)
                                    TextButton(onClick = { 
                                        isSignUpMode = true 
                                        viewModel.clearLoginError()
                                        viewModel.clearSignupError()
                                    }) {
                                        Text("Register Now", color = Color(0xFFBD4B2A), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            } else {
                                // SIGNUP FIELDS
                                Text(
                                    text = "Join us to save favorite pickles, enjoy Vedic benefits, and keep delivery profiles saved.",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )
                                
                                signupError?.let {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 12.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFFFEBEE))
                                            .border(1.dp, Color(0xFFEF9A9A), RoundedCornerShape(8.dp))
                                            .padding(8.dp)
                                    ) {
                                        Text(text = it, color = Color(0xFFC62828), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                
                                OutlinedTextField(
                                    value = signupName,
                                    onValueChange = {
                                        viewModel.updateSignupName(it)
                                        viewModel.clearSignupError()
                                    },
                                    label = { Text("Full Name", fontSize = 12.sp) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFFBD4B2A),
                                        unfocusedBorderColor = Color(0xFFE0D9D0)
                                    )
                                )
                                
                                Spacer(modifier = Modifier.height(10.dp))
                                
                                OutlinedTextField(
                                    value = signupEmail,
                                    onValueChange = {
                                        viewModel.updateSignupEmail(it)
                                        viewModel.clearSignupError()
                                    },
                                    label = { Text("Email Address", fontSize = 12.sp) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color.Gray) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFFBD4B2A),
                                        unfocusedBorderColor = Color(0xFFE0D9D0)
                                    )
                                )
                                
                                Spacer(modifier = Modifier.height(10.dp))
                                
                                OutlinedTextField(
                                    value = signupPhone,
                                    onValueChange = {
                                        if (it.length <= 10 && it.all { char -> char.isDigit() }) {
                                            viewModel.updateSignupPhone(it)
                                            viewModel.clearSignupError()
                                        }
                                    },
                                    label = { Text("Mobile Number (10 digits)", fontSize = 12.sp) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = Color.Gray) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFFBD4B2A),
                                        unfocusedBorderColor = Color(0xFFE0D9D0)
                                    )
                                )
                                
                                Spacer(modifier = Modifier.height(10.dp))
                                
                                OutlinedTextField(
                                    value = signupAddress,
                                    onValueChange = {
                                        viewModel.updateSignupAddress(it)
                                        viewModel.clearSignupError()
                                    },
                                    label = { Text("Full Shipping Address", fontSize = 12.sp) },
                                    modifier = Modifier.fillMaxWidth().height(80.dp),
                                    singleLine = false,
                                    maxLines = 3,
                                    leadingIcon = { Icon(Icons.Default.Home, contentDescription = null, tint = Color.Gray) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFFBD4B2A),
                                        unfocusedBorderColor = Color(0xFFE0D9D0)
                                    )
                                )
                                
                                Spacer(modifier = Modifier.height(10.dp))
                                
                                OutlinedTextField(
                                    value = signupPassword,
                                    onValueChange = {
                                        viewModel.updateSignupPassword(it)
                                        viewModel.clearSignupError()
                                    },
                                    label = { Text("Password (for subsequent logins)", fontSize = 12.sp) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Gray) },
                                    trailingIcon = {
                                        IconButton(onClick = { showPassword = !showPassword }) {
                                            Icon(
                                                imageVector = if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                contentDescription = "Toggle password",
                                                tint = Color.Gray
                                            )
                                        }
                                    },
                                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFFBD4B2A),
                                        unfocusedBorderColor = Color(0xFFE0D9D0)
                                    )
                                )
                                
                                Spacer(modifier = Modifier.height(20.dp))
                                
                                Button(
                                    onClick = {
                                        viewModel.signup()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A7C59)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Register & Log In", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Already registered?", fontSize = 12.sp, color = Color.Gray)
                                    TextButton(onClick = { 
                                        isSignUpMode = false 
                                        viewModel.clearLoginError()
                                        viewModel.clearSignupError()
                                    }) {
                                        Text("Login Here", color = Color(0xFFBD4B2A), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileDetailRow(
    label: String,
    value: String,
    icon: ImageVector
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF4A7C59),
            modifier = Modifier.size(20.dp).padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                letterSpacing = 0.5.sp
            )
            Text(
                text = value,
                fontSize = 13.sp,
                color = Color(0xFF3E2723),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun CouponsTabContent(
    viewModel: AchaariViewModel,
    onShopClick: () -> Unit
) {
    val appliedCoupon by viewModel.appliedCoupon.collectAsState()
    val subtotal by viewModel.subtotal.collectAsState()
    
    val coupons = listOf(
        Triple("ACHAARI10", "10% OFF on all gourmet pickles", "Treat yourself to hand-cut raw mango, lime, or green chili pickles with an extra 10% off. No min order."),
        Triple("FESTIVE25", "Mega 25% OFF on your entire order", "Special family festive offer! Valid on our signature sun-dried pickles and grass-fed Vedic Ghee."),
        Triple("FREEGHEE", "FREE Delivery on any order total", "Save ₹49 on shipping fee instantly. Get your favorite Danedar Bilona churned ghee delivered free."),
        Triple("NAMASTE50", "Flat ₹50 OFF on orders above ₹150", "Welcome discount for authentic taste seekers. Applies to all natural pure delicacies.")
    )

    var copyMessage by remember { mutableStateOf<String?>(null) }
    
    LaunchedEffect(copyMessage) {
        if (copyMessage != null) {
            kotlinx.coroutines.delay(2000)
            copyMessage = null
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Gold / Yellow Coupon Header Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFBD4B2A)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "✨ ACHAARI TREASURE BOX ✨",
                        color = Color(0xFFFFD54F),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Unlock Authentic Discounts",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Apply organic discount codes to experience granny's sun-aged pickles at a sweet price.",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        if (copyMessage != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFF81C784))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = copyMessage!!,
                            color = Color(0xFF1B5E20),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        items(coupons) { (code, title, desc) ->
            val isApplied = appliedCoupon?.uppercase() == code.uppercase()
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(2.dp, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.2.dp, if (isApplied) Color(0xFF4A7C59) else Color(0xFFF0EAE1))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF3E2723)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = desc,
                                fontSize = 11.sp,
                                color = Color.Gray,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    
                    // Code block
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Dashed visual code box
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFCF4E9))
                                .border(1.dp, Color(0xFFBD4B2A).copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = code,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFBD4B2A),
                                letterSpacing = 1.sp
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Copy button
                            OutlinedButton(
                                onClick = {
                                    copyMessage = "Code '$code' copied! Apply at checkout."
                                },
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, Color(0xFFBD4B2A)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Copy", fontSize = 11.sp, color = Color(0xFFBD4B2A), fontWeight = FontWeight.Bold)
                            }

                            // Apply button
                            Button(
                                onClick = {
                                    if (isApplied) {
                                        viewModel.removeCoupon()
                                        copyMessage = "Coupon removed!"
                                    } else {
                                        viewModel.applyCoupon(code)
                                        copyMessage = "Coupon '$code' applied successfully!"
                                    }
                                },
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isApplied) Color(0xFFBD4B2A) else Color(0xFF4A7C59)
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text(
                                    text = if (isApplied) "Remove" else "Apply",
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Cute disclaimer / active state
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFFCF9F2))
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("💡", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Smart Tip!",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF3E2723)
                        )
                        Text(
                            text = "Only one coupon can be applied per order. Apply a coupon here, and it will automatically reflect in your Cart & Checkout total!",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }
    }
}
