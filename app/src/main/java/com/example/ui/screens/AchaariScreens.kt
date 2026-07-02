package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.animation.core.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.compose.ui.text.style.TextDecoration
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
import com.example.ui.screens.cart.*
import com.example.ui.screens.product.*
import kotlinx.coroutines.launch
import com.example.ui.components.*
import coil.compose.AsyncImage
import androidx.compose.ui.graphics.StrokeCap
import com.example.data.CustomerReview
import kotlinx.coroutines.delay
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
                    onDismiss = { viewModel.selectProduct(null) },
                    onBuyNowClick = {
                        viewModel.selectProduct(null)
                        currentTab = AchaariTab.CART
                    }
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
    val cartSubtotal by viewModel.subtotal.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    val filteredProducts = remember(searchQuery, selectedCategory) {
        ProductCatalog.products.filter { product ->
            val matchesSearch = product.name.contains(searchQuery, ignoreCase = true) ||
                    product.description.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategory == "All" || product.category == selectedCategory
            matchesSearch && matchesCategory
        }
    }

    // Recent Searches State for SearchBar Component
    var recentSearches by remember { 
        mutableStateOf(listOf("Mango Pickle", "Bilona Ghee", "Sirka", "Jamun sirka", "Jaggery")) 
    }

    var isSearchActive by remember { mutableStateOf(false) }
    var isVoiceSearchActive by remember { mutableStateOf(false) }

    val trendingSearches = remember {
        listOf("Sirka Jamun", "Organic Bilona Ghee", "Stuffed Red Chilli", "Garlic Immunity", "Masala Jaggery")
    }

    val popularKeywords = remember {
        listOf("Mango", "Ghee", "Jaggery", "Vinegar", "Chilli", "Lemon", "Garlic", "Aonla")
    }

    // Calculate real-time search suggestions based on the catalog
    val searchSuggestions = remember(searchQuery) {
        if (searchQuery.trim().length < 2) {
            emptyList()
        } else {
            ProductCatalog.products.filter { product ->
                product.name.contains(searchQuery, ignoreCase = true) ||
                product.category.contains(searchQuery, ignoreCase = true) ||
                product.description.contains(searchQuery, ignoreCase = true)
            }.map { product ->
                val name = product.name
                if (name.contains("(")) name.substringBefore("(").trim() else name
            }.distinct().take(5)
        }
    }

    val context = androidx.compose.ui.platform.LocalContext.current

    // Voice Search Placeholder Dialog (styled beautifully with Achaari's brand identity)
    if (isVoiceSearchActive) {
        Dialog(
            onDismissRequest = { isVoiceSearchActive = false }
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFFDF9)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "VOICE SEARCH",
                            style = AchaariTypography.metadata,
                            color = Color(0xFF8B1E04),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        IconButton(
                            onClick = { isVoiceSearchActive = false },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color(0xFF5D4037)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Pulse animation variables
                    val infiniteTransition = rememberInfiniteTransition(label = "voicePulse")
                    val pulseScale by infiniteTransition.animateFloat(
                        initialValue = 1.0f,
                        targetValue = 1.4f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1200, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "pulseScale"
                    )
                    val pulseAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.6f,
                        targetValue = 0.0f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1200, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "pulseAlpha"
                    )

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(100.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .scale(pulseScale)
                                .alpha(pulseAlpha)
                                .background(Color(0xFFBD4B2A).copy(alpha = 0.4f), CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .background(Color(0xFFBD4B2A).copy(alpha = 0.15f), CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(Color(0xFFBD4B2A), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Listening icon",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Listening...",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF5D4037)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Try speaking a product name clearly",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                    Divider(color = Color(0xFFE0D9D0), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "SIMULATE VOICE MATCH",
                        style = AchaariTypography.metadata,
                        color = Color(0xFF5D4037),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Mango Pickle", "Bilona Ghee", "Chilli Pickle").forEach { voiceTerm ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFFFFD54F).copy(alpha = 0.15f))
                                    .border(1.dp, Color(0xFFFFD54F), RoundedCornerShape(16.dp))
                                    .clickable {
                                        viewModel.updateSearchQuery(voiceTerm)
                                        isVoiceSearchActive = false
                                        isSearchActive = false
                                        if (!recentSearches.contains(voiceTerm)) {
                                            recentSearches = (listOf(voiceTerm) + recentSearches).take(5)
                                        }
                                        android.widget.Toast.makeText(context, "Voice input: '$voiceTerm'", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Say \"$voiceTerm\"",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF8B1E04)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFDF9)) // Premium authentic cream background
    ) {
        // Sticky Top Header Section: Search and Categories
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFFFFDF9))
                .padding(bottom = 4.dp)
        ) {
            // Achaari Premium Header Logo
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AchaariLogo(modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Achaari Brothers",
                        style = AchaariTypography.brandTitle.copy(fontSize = 22.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF8B1E04)
                    )
                }
                
                // Traditional premium badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFD54F).copy(alpha = 0.2f))
                        .border(1.dp, Color(0xFFFFD54F), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Vedic Recipes",
                        style = AchaariTypography.metadata,
                        color = Color(0xFF5D4037),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Upgraded premium AchaariSearchBar
            AchaariSearchBar(
                query = searchQuery,
                onQueryChange = { viewModel.updateSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                placeholder = "Search pickles, bilona ghee, sirka...",
                onClear = { 
                    viewModel.updateSearchQuery("") 
                    isSearchActive = false
                },
                recentSearches = recentSearches,
                onRecentSearchSelect = { term -> 
                    viewModel.updateSearchQuery(term)
                    isSearchActive = false
                    if (!recentSearches.contains(term)) {
                        recentSearches = (listOf(term) + recentSearches).take(5)
                    }
                },
                onClearRecentSearches = { recentSearches = emptyList() },
                onVoiceSearchClick = {
                    isVoiceSearchActive = true
                },
                onFocusChanged = { focused ->
                    if (focused) {
                        isSearchActive = true
                    }
                }
            )

            // Shop by Category Row (as horizontal LazyRow of AchaariCategoryChips)
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val categories = listOf("All", "Pickles", "Ghee", "Jaggery", "Vinegar")
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    val count = if (category == "All") {
                        ProductCatalog.products.size
                    } else {
                        ProductCatalog.products.count { it.category.equals(category, ignoreCase = true) }
                    }
                    AchaariCategoryChip(
                        category = category,
                        isSelected = isSelected,
                        count = count,
                        onClick = { viewModel.selectCategory(category) }
                    )
                }
            }
        }

        // Main Content Area (displays Search Overlay OR Search Results OR Default Landing Page)
        if (isSearchActive) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFFFFFDF9))
            ) {
                if (searchQuery.isEmpty()) {
                    // --- SEARCH HELPER EXPERIENCE (Recent, Popular, Trending) ---
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        // 1. Recent Searches
                        if (recentSearches.isNotEmpty()) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "RECENT SEARCHES",
                                        style = AchaariTypography.metadata,
                                        color = Color(0xFF5D4037),
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                    Text(
                                        text = "Clear All",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFBD4B2A),
                                        modifier = Modifier
                                            .clickable { recentSearches = emptyList() }
                                            .padding(4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                recentSearches.take(5).forEach { search ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                viewModel.updateSearchQuery(search)
                                                isSearchActive = false
                                                if (!recentSearches.contains(search)) {
                                                    recentSearches = (listOf(search) + recentSearches).take(5)
                                                }
                                            }
                                            .padding(vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "History",
                                            tint = Color.Gray,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = search,
                                            fontSize = 14.sp,
                                            color = Color(0xFF5D4037),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = Icons.Default.ArrowForward,
                                            contentDescription = "Search",
                                            tint = Color.Gray.copy(alpha = 0.5f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Divider(color = Color(0xFFE0D9D0).copy(alpha = 0.5f), thickness = 1.dp)
                                }
                            }
                        }

                        // 2. Popular Searches (Keywords)
                        Column {
                            Text(
                                text = "POPULAR SEARCHES",
                                style = AchaariTypography.metadata,
                                color = Color(0xFF5D4037),
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                popularKeywords.forEach { keyword ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color(0xFFBD4B2A).copy(alpha = 0.05f))
                                            .border(1.dp, Color(0xFFBD4B2A).copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                                            .clickable {
                                                viewModel.updateSearchQuery(keyword)
                                                isSearchActive = false
                                                if (!recentSearches.contains(keyword)) {
                                                    recentSearches = (listOf(keyword) + recentSearches).take(5)
                                                }
                                            }
                                            .padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = keyword,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFBD4B2A)
                                        )
                                    }
                                }
                            }
                        }

                        // 3. Trending Searches
                        Column {
                            Text(
                                text = "TRENDING NOW",
                                style = AchaariTypography.metadata,
                                color = Color(0xFF5D4037),
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            trendingSearches.forEachIndexed { index, trend ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.updateSearchQuery(trend)
                                            isSearchActive = false
                                            if (!recentSearches.contains(trend)) {
                                                recentSearches = (listOf(trend) + recentSearches).take(5)
                                            }
                                        }
                                        .padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFBD4B2A),
                                        modifier = Modifier.width(24.dp)
                                    )
                                    Text(
                                        text = trend,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF5D4037),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFFFFD54F).copy(alpha = 0.3f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "HOT",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF8B1E04)
                                        )
                                    }
                                }
                                Divider(color = Color(0xFFE0D9D0).copy(alpha = 0.5f), thickness = 1.dp)
                            }
                        }
                    }
                } else {
                    // --- REAL-TIME SEARCH SUGGESTIONS ---
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "SEARCH SUGGESTIONS",
                            style = AchaariTypography.metadata,
                            color = Color(0xFF5D4037),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        if (searchSuggestions.isEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        isSearchActive = false
                                        if (!recentSearches.contains(searchQuery)) {
                                            recentSearches = (listOf(searchQuery) + recentSearches).take(5)
                                        }
                                    }
                                    .padding(vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Search for \"$searchQuery\"",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFFBD4B2A)
                                )
                            }
                        } else {
                            searchSuggestions.forEach { suggestion ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.updateSearchQuery(suggestion)
                                            isSearchActive = false
                                            if (!recentSearches.contains(suggestion)) {
                                                recentSearches = (listOf(suggestion) + recentSearches).take(5)
                                            }
                                        }
                                        .padding(vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Suggestion",
                                        tint = Color.Gray,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = suggestion,
                                        fontSize = 14.sp,
                                        color = Color(0xFF5D4037),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowForward,
                                        contentDescription = "Apply suggestion",
                                        tint = Color.Gray.copy(alpha = 0.5f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Divider(color = Color(0xFFE0D9D0).copy(alpha = 0.5f), thickness = 1.dp)
                            }
                        }
                    }
                }
            }
        } else if (searchQuery.isNotEmpty() || selectedCategory != "All") {
            // --- SEARCH RESULTS OR EMPTY SEARCH STATE ---
            if (filteredProducts.isEmpty()) {
                // PREMIUM CUSTOM EMPTY SEARCH STATE
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFFFFDF9))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(140.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .background(Color(0xFFFFD54F).copy(alpha = 0.15f), CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(Color(0xFFBD4B2A).copy(alpha = 0.1f), CircleShape)
                        )
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Empty Search icon",
                            tint = Color(0xFFBD4B2A),
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "No Spiced Treasures Found",
                        style = AchaariTypography.brandTitle.copy(fontSize = 20.sp),
                        color = Color(0xFF8B1E04),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "We couldn't find any traditional recipes matching '$searchQuery'. Try checking spelling or explore our popular items below!",
                        fontSize = 14.sp,
                        color = Color(0xFF5D4037).copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { 
                            viewModel.updateSearchQuery("") 
                            viewModel.selectCategory("All")
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFBD4B2A)
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.testTag("clear_search_empty_state_button")
                    ) {
                        Text(
                            text = "Clear All Filters",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                    Divider(color = Color(0xFFE0D9D0), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "TRY THESE POPULAR RECIPES",
                        style = AchaariTypography.metadata,
                        color = Color(0xFF5D4037),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Mango", "Lemon", "Garlic", "Ghee", "Vinegar").forEach { recKeyword ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White)
                                    .border(1.dp, Color(0xFFE0D9D0), RoundedCornerShape(16.dp))
                                    .clickable {
                                        viewModel.updateSearchQuery(recKeyword)
                                        viewModel.selectCategory("All")
                                    }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = recKeyword,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF5D4037)
                                )
                            }
                        }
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
                            onAddToCartDirect = { 
                                viewModel.addToCart(product, 1, product.weightOptions.first())
                                android.widget.Toast.makeText(context, "${product.name} added to cart!", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        } else {
            // Default Premium 15-Section Landing Page Experience!
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFFFFFDF9)),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                
                // 1. Hero Promotional Banner
                item {
                    HeroPromotionalBanner { cat -> viewModel.selectCategory(cat) }
                }

                // 2. Shop by Category Section (Horizontal circular category cards)
                item {
                    ShopByCategorySection { cat -> viewModel.selectCategory(cat) }
                }

                // 3. Best Sellers Row
                item {
                    val bestSellers = remember {
                        ProductCatalog.products.filter { it.rating >= 4.9 && it.reviewsCount >= 1000 }
                    }
                    ProductCarouselSection(
                        title = "Best Sellers",
                        subtitle = "Most Loved by Indian Households",
                        icon = Icons.Default.Star,
                        products = bestSellers,
                        favorites = favorites,
                        viewModel = viewModel,
                        onProductClick = onProductClick
                    )
                }

                // 4. New Arrivals Row
                item {
                    val newArrivals = remember {
                        listOfNotNull(
                            ProductCatalog.getProductById("p_jaggery_masala"),
                            ProductCatalog.getProductById("p_green_chilli"),
                            ProductCatalog.getProductById("p_vinegar_jamun")
                        )
                    }
                    ProductCarouselSection(
                        title = "New Arrivals",
                        subtitle = "Freshly Aged Traditional Batches",
                        icon = Icons.Default.Add,
                        products = newArrivals,
                        favorites = favorites,
                        viewModel = viewModel,
                        onProductClick = onProductClick
                    )
                }

                // 5. Traditional Favorites Row
                item {
                    val traditionalFavorites = remember {
                        listOfNotNull(
                            ProductCatalog.getProductById("p_mango"),
                            ProductCatalog.getProductById("p_lemon"),
                            ProductCatalog.getProductById("p_mix_veg")
                        )
                    }
                    ProductCarouselSection(
                        title = "Traditional Favorites",
                        subtitle = "Generations of Uncompromising Taste",
                        icon = Icons.Default.Favorite,
                        products = traditionalFavorites,
                        favorites = favorites,
                        viewModel = viewModel,
                        onProductClick = onProductClick
                    )
                }

                // 6. Combo Packs Section
                item {
                    ComboPacksSection(viewModel)
                }

                // 7. Seasonal Specials Row
                item {
                    val seasonalSpecials = remember {
                        listOfNotNull(
                            ProductCatalog.getProductById("p_carrot"),
                            ProductCatalog.getProductById("p_redish"),
                            ProductCatalog.getProductById("p_karela")
                        )
                    }
                    ProductCarouselSection(
                        title = "Seasonal Specials",
                        subtitle = "Fresh Crops Cured in Sunlight",
                        icon = Icons.Default.Category,
                        products = seasonalSpecials,
                        favorites = favorites,
                        viewModel = viewModel,
                        onProductClick = onProductClick
                    )
                }

                // 8. Pure Ghee Collection Row (Mustard-Gold Theme)
                item {
                    PureGheeCollectionSection(
                        favorites = favorites,
                        viewModel = viewModel,
                        onProductClick = onProductClick
                    )
                }

                // 9. Handmade Promise Section
                item {
                    HandmadePromiseSection()
                }

                // 10. Customer Reviews Preview Carousel
                item {
                    CustomerReviewsPreviewSection()
                }

                // 11. Recently Viewed Section
                item {
                    val recentlyViewed = remember {
                        listOfNotNull(
                            ProductCatalog.getProductById("p_garlic"),
                            ProductCatalog.getProductById("p_karela"),
                            ProductCatalog.getProductById("p_jaggery_masala")
                        )
                    }
                    ProductCarouselSection(
                        title = "Recently Viewed",
                        subtitle = "Pick up where you left off",
                        icon = Icons.Default.Receipt,
                        products = recentlyViewed,
                        favorites = favorites,
                        viewModel = viewModel,
                        onProductClick = onProductClick
                    )
                }

                // 12. Recommended For You Row
                item {
                    val recommended = remember {
                        listOfNotNull(
                            ProductCatalog.getProductById("p_red_chilli"),
                            ProductCatalog.getProductById("p_gaon_ghee"),
                            ProductCatalog.getProductById("p_vinegar_jamun")
                        )
                    }
                    ProductCarouselSection(
                        title = "Recommended For You",
                        subtitle = "Handpicked Based on Your Taste",
                        icon = Icons.Default.Favorite,
                        products = recommended,
                        favorites = favorites,
                        viewModel = viewModel,
                        onProductClick = onProductClick
                    )
                }

                // 13. Why Choose Achaari Brothers Section
                item {
                    WhyChooseAchaariSection()
                }

                // 14. Free Shipping Banner (Interactive & Dynamic!)
                item {
                    FreeShippingBannerSection(cartSubtotal)
                }

                // 15. Newsletter & Community CTA Section
                item {
                    NewsletterCommunityCTASection()
                }
            }
        }
    }
}

@Composable
fun HeroPromotionalBanner(
    onCategorySelect: (String) -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val campaigns = remember {
        listOf(
            AchaariPromoCampaign(
                id = "monsoon_fest",
                tag = "SPECIAL FESTIVAL OFFER",
                title = "Monsoon Pickle Fest",
                subtitle = "Aged Under the Sun - Raw Ramkela Mangoes. Use code ACHAARI10 to get 10% Off!",
                code = "ACHAARI10",
                ctaText = "Shop Pickles",
                primaryColor = Color(0xFF8B1E04),
                drawingType = "pickle",
                onClick = {
                    onCategorySelect("Pickles")
                    android.widget.Toast.makeText(context, "Welcome to Monsoon Pickle Fest! Coupon ACHAARI10 copied.", android.widget.Toast.LENGTH_LONG).show()
                }
            ),
            AchaariPromoCampaign(
                id = "vedic_ghee",
                tag = "PREMIUM VEDIC GHEE",
                title = "Pure Vedic Bilona Ghee",
                subtitle = "Slow firewood-clarified butter from cow curd. Free Delivery on orders above ₹500!",
                ctaText = "Shop Ghee",
                primaryColor = Color(0xFF8C6D15),
                drawingType = "ghee",
                onClick = {
                    onCategorySelect("Ghee")
                    android.widget.Toast.makeText(context, "Pure Handcrafted Vedic Bilona Ghee. Free Delivery activated!", android.widget.Toast.LENGTH_LONG).show()
                }
            ),
            AchaariPromoCampaign(
                id = "stuffed_chilli",
                tag = "ROYAL BANARASI",
                title = "Royal Banarasi Chilli",
                subtitle = "Premium hot red chillies stuffed by hand. Traditional sun-cured savory bombs",
                ctaText = "Shop Pickles",
                primaryColor = Color(0xFFBD4B2A),
                drawingType = "mango_jar",
                onClick = {
                    onCategorySelect("Pickles")
                    android.widget.Toast.makeText(context, "Traditional Royal Banarasi Stuffed Chilli selected!", android.widget.Toast.LENGTH_LONG).show()
                }
            )
        )
    }

    AchaariPromoBannerPager(
        campaigns = campaigns,
        modifier = Modifier
            .padding(horizontal = 16.dp)
    )
}

@Composable
fun ShopByCategorySection(onCategorySelect: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Shop by Category",
                style = AchaariTypography.screenHeader.copy(fontSize = 18.sp),
                color = Color(0xFF3E2723),
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val categories = listOf(
                Pair("Pickles", "Traditional Pickles"),
                Pair("Ghee", "Vedic Desi Ghee"),
                Pair("Jaggery", "Organic Sweeteners"),
                Pair("Vinegar", "Natural Sirka")
            )

            categories.forEach { (cat, desc) ->
                Card(
                    modifier = Modifier
                        .width(130.dp)
                        .clickable { onCategorySelect(cat) },
                    shape = AchaariShapes.Medium,
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE0D9D0).copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFF8E1)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (cat == "Pickles") {
                                PickleJarDrawing(modifier = Modifier.size(45.dp), accentColor = Color(0xFFBD4B2A))
                            } else if (cat == "Ghee") {
                                GheePotDrawing(modifier = Modifier.size(45.dp))
                            } else {
                                // Draw basic jar
                                AchaariJar(modifier = Modifier.size(45.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = cat,
                            style = AchaariTypography.componentHeading.copy(fontSize = 14.sp),
                            color = Color(0xFF3E2723),
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = desc,
                            style = AchaariTypography.metadata,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProductCarouselSection(
    title: String,
    subtitle: String,
    icon: ImageVector,
    products: List<Product>,
    favorites: List<Product>,
    viewModel: AchaariViewModel,
    onProductClick: (Product) -> Unit
) {
    if (products.isEmpty()) return

    val context = androidx.compose.ui.platform.LocalContext.current

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFBD4B2A).copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFFBD4B2A),
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = AchaariTypography.screenHeader.copy(fontSize = 18.sp),
                    color = Color(0xFF3E2723),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = AchaariTypography.metadata,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(products) { product ->
                Box(modifier = Modifier.width(180.dp)) {
                    val isFav = favorites.any { it.id == product.id }
                    ProductCard(
                        product = product,
                        isFavorite = isFav,
                        onProductClick = { onProductClick(product) },
                        onFavoriteToggle = { viewModel.toggleFavorite(product) },
                        onAddToCartDirect = {
                            viewModel.addToCart(product, 1, product.weightOptions.first())
                            android.widget.Toast.makeText(context, "${product.name} added to cart!", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ComboPacksSection(viewModel: AchaariViewModel) {
    val context = androidx.compose.ui.platform.LocalContext.current
    
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFBD4B2A).copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = null,
                    tint = Color(0xFFBD4B2A),
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Achaari Combo Packs",
                    style = AchaariTypography.screenHeader.copy(fontSize = 18.sp),
                    color = Color(0xFF3E2723),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Handpicked combinations at discounted prices",
                    style = AchaariTypography.metadata,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val combos = listOf(
                Triple(
                    "The Royal Pickle Trio",
                    listOf("p_mango", "p_lemon", "p_garlic"),
                    499.0 to 597.0
                ),
                Triple(
                    "Vedic Health & Sweetness",
                    listOf("p_gaon_ghee", "p_jaggery_organic"),
                    449.0 to 548.0
                ),
                Triple(
                    "Spicy Feast Trio",
                    listOf("p_green_chilli", "p_red_chilli", "p_mix_veg"),
                    499.0 to 597.0
                )
            )

            items(combos) { (name, productIds, prices) ->
                val (promoPrice, originalPrice) = prices
                
                Card(
                    modifier = Modifier
                        .width(280.dp)
                        .border(1.dp, Color(0xFFE0D9D0).copy(alpha = 0.7f), AchaariShapes.Medium),
                    shape = AchaariShapes.Medium,
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        // Badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFBD4B2A))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "SAVE ${((originalPrice - promoPrice) / originalPrice * 100).toInt()}%",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            
                            Row {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFFB300),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "4.9",
                                    style = AchaariTypography.metadata,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF3E2723)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = name,
                            style = AchaariTypography.componentHeading.copy(fontSize = 15.sp),
                            color = Color(0xFF3E2723),
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        // Item list preview
                        productIds.forEach { pid ->
                            val product = ProductCatalog.getProductById(pid)
                            if (product != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFFFB300))
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = product.name.substringBefore("(").trim(),
                                        style = AchaariTypography.metadata,
                                        color = Color.DarkGray,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Price and CTA
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "₹${promoPrice.toInt()}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF8B1E04)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "₹${originalPrice.toInt()}",
                                        fontSize = 13.sp,
                                        color = Color.Gray,
                                        textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                                    )
                                }
                                Text(
                                    text = "Free shipping",
                                    style = AchaariTypography.metadata,
                                    color = Color(0xFF4CAF50),
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Button(
                                onClick = {
                                    productIds.forEach { pid ->
                                        val product = ProductCatalog.getProductById(pid)
                                        if (product != null) {
                                            viewModel.addToCart(product, 1, product.weightOptions.first())
                                        }
                                    }
                                    android.widget.Toast.makeText(context, "Added entire combo to cart!", android.widget.Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD4B2A)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("Add Combo", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PureGheeCollectionSection(
    favorites: List<Product>,
    viewModel: AchaariViewModel,
    onProductClick: (Product) -> Unit
) {
    val gheeProducts = remember {
        ProductCatalog.products.filter { it.category == "Ghee" }
    }
    if (gheeProducts.isEmpty()) return

    val context = androidx.compose.ui.platform.LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF9C4).copy(alpha = 0.3f), Color.Transparent)
                )
            )
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE65100).copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                GheePotDrawing(modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Pure Desi Ghee Collection",
                    style = AchaariTypography.screenHeader.copy(fontSize = 18.sp),
                    color = Color(0xFF3E2723),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Traditional Bilona Churned & Slowly Hand-Clarified",
                    style = AchaariTypography.metadata,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(gheeProducts) { product ->
                Box(
                    modifier = Modifier
                        .width(190.dp)
                        .background(Color(0xFFFFFDE7).copy(alpha = 0.4f), AchaariShapes.Medium)
                ) {
                    val isFav = favorites.any { it.id == product.id }
                    ProductCard(
                        product = product,
                        isFavorite = isFav,
                        onProductClick = { onProductClick(product) },
                        onFavoriteToggle = { viewModel.toggleFavorite(product) },
                        onAddToCartDirect = {
                            viewModel.addToCart(product, 1, product.weightOptions.first())
                            android.widget.Toast.makeText(context, "${product.name} added to cart!", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun HandmadePromiseSection() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = AchaariShapes.Medium,
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
        border = BorderStroke(1.dp, Color(0xFFFFB74D).copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFB74D).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color(0xFFE65100),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Our Handmade Promise",
                    style = AchaariTypography.componentHeading.copy(fontSize = 15.sp),
                    color = Color(0xFF5D4037),
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val promises = listOf(
                "Aged Under Warm Sun" to "Our pickles cure slowly for up to 45 days in traditional glass containers baked under direct sunlight.",
                "Hand-Stuffed & Ground" to "Every Banarasi chilli is hollowed and filled individually by hand. Spices are coarsely hand-pounded.",
                "Cold-Pressed Mustard Oil" to "No refined oils. We use cold-pressed oil that naturally acts as a heart-healthy preserver.",
                "100% Chemical & Sulfur Free" to "No added vinegar or sulfur chemicals. Our sweetness is derived from raw, organic country jaggery."
            )

            promises.forEach { (title, desc) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFB300),
                        modifier = Modifier
                            .size(16.dp)
                            .padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = title,
                            style = AchaariTypography.bodyPrimary.copy(fontSize = 13.sp),
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF3E2723)
                        )
                        Text(
                            text = desc,
                            style = AchaariTypography.metadata.copy(fontSize = 11.sp),
                            color = Color.DarkGray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerReviewsPreviewSection() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFBD4B2A).copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFBD4B2A),
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Achaari Family Testimonials",
                    style = AchaariTypography.screenHeader.copy(fontSize = 18.sp),
                    color = Color(0xFF3E2723),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Hear from thousands of our verified buyers",
                    style = AchaariTypography.metadata,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val reviews = listOf(
                Triple(
                    "Rajesh Kumar",
                    "The Mango Pickle took me straight back to my childhood courtyard! The mustard oil flavor is robust and authentic.",
                    "Verified Buyer, Delhi"
                ),
                Triple(
                    "Sunita Mishra",
                    "The Gaon ka Ghee is absolutely grainy and possesses that lovely firewood-clarified aroma. Highly recommended!",
                    "Verified Buyer, Mumbai"
                ),
                Triple(
                    "Devendra Patil",
                    "Unbelievable stuffed red chillies! Handcrafted perfection. Excellent balance of spices and tangy amchur.",
                    "Verified Buyer, Pune"
                )
            )

            items(reviews) { (name, text, badge) ->
                Card(
                    modifier = Modifier
                        .width(260.dp)
                        .height(130.dp),
                    shape = AchaariShapes.Medium,
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE0D9D0).copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = name,
                                    style = AchaariTypography.componentHeading.copy(fontSize = 13.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF3E2723)
                                )
                                Row {
                                    repeat(5) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = Color(0xFFFFB300),
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "\"$text\"",
                                style = AchaariTypography.metadata.copy(fontSize = 11.sp),
                                color = Color.DarkGray,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color(0xFF388E3C),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = badge,
                                style = AchaariTypography.metadata.copy(fontSize = 9.sp),
                                color = Color(0xFF388E3C),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WhyChooseAchaariSection() {
    AchaariTrustSection(modifier = Modifier.padding(horizontal = 16.dp))
}

@Composable
fun AchaariTrustSection(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
    ) {
        // Section Header
        Text(
            text = "TRUST & PURITY ASSURANCE",
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            color = Color(0xFFBD4B2A),
            letterSpacing = 1.2.sp,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "The Achaari Promise",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF3E2723),
            fontFamily = FontFamily.Serif,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        val trustItems = listOf(
            TrustItem("100% Natural", "Cured purely under direct sunlight.", Icons.Default.Check, Color(0xFF2E7D32)),
            TrustItem("Handmade", "Handcrafted in traditional small batches.", Icons.Default.Edit, Color(0xFFBD4B2A)),
            TrustItem("No Artificial Preservatives", "Zero chemicals or synthetic acids added.", Icons.Default.Block, Color(0xFFC62828)),
            TrustItem("Traditional Recipe", "Centuries-old authentic grandmother secrets.", Icons.Default.Home, Color(0xFF5D4037)),
            TrustItem("Premium Ingredients", "Sourced directly from native origin crops.", Icons.Default.Star, Color(0xFFFFB300)),
            TrustItem("Secure Packaging", "Hermetically sealed food-safe glass jars.", Icons.Default.Lock, Color(0xFF4A7C59)),
            TrustItem("Fast Shipping", "Dispatched in 24 hours with care tracking.", Icons.Default.ArrowForward, Color(0xFFE65100)),
            TrustItem("Return Policy", "Love the authentic taste or easy refund.", Icons.Default.Refresh, Color(0xFF00796B))
        )

        trustItems.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { item ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .shadow(1.dp, RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFE5DDD3).copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(item.color.copy(alpha = 0.08f))
                                    .border(BorderStroke(1.dp, item.color.copy(alpha = 0.2f)), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = item.color,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = item.title,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF3E2723)
                                )
                                Spacer(modifier = Modifier.height(1.dp))
                                Text(
                                    text = item.description,
                                    fontSize = 9.sp,
                                    color = Color.Gray,
                                    lineHeight = 12.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                if (pair.size < 2) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

data class TrustItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val color: Color
)

@Composable
fun FreeShippingBannerSection(subtotal: Double) {
    val freeShippingLimit = 500.0
    val progress = (subtotal / freeShippingLimit).coerceAtMost(1.0).toFloat()
    val remainder = freeShippingLimit - subtotal

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = AchaariShapes.Medium,
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDE7)),
        border = BorderStroke(1.dp, Color(0xFFFFD54F).copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = null,
                    tint = Color(0xFFE65100),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (progress >= 1.0f) "🎉 Free Shipping Unlocked!" else "Free Shipping Progress",
                    style = AchaariTypography.componentHeading.copy(fontSize = 15.sp),
                    color = Color(0xFFE65100),
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (progress >= 1.0f) {
                Text(
                    text = "Congratulations! You saved ₹49.0 on shipping fees.",
                    style = AchaariTypography.bodyPrimary.copy(fontSize = 13.sp),
                    color = Color(0xFF3E2723),
                    textAlign = TextAlign.Center
                )
            } else {
                Text(
                    text = "Add only ₹${remainder.toInt()} more worth of pickles/ghee to qualify!",
                    style = AchaariTypography.bodyPrimary.copy(fontSize = 13.sp),
                    color = Color(0xFF3E2723),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = Color(0xFFFFB300),
                trackColor = Color(0xFFFFE082).copy(alpha = 0.4f)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "₹0", style = AchaariTypography.metadata)
                Text(text = "₹${subtotal.toInt()} (Current)", style = AchaariTypography.metadata, fontWeight = FontWeight.Bold)
                Text(text = "₹500 (Free)", style = AchaariTypography.metadata)
            }
        }
    }
}

@Composable
fun NewsletterCommunityCTASection() {
    var emailAddress by remember { mutableStateOf("") }
    var isSubscribed by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = AchaariShapes.Medium,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF8B1E04))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Join the Achaari Family",
                style = AchaariTypography.screenHeader.copy(fontSize = 20.sp),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Subscribe to receive traditional recipes, pickling secrets, and early-access festive discounts.",
                style = AchaariTypography.metadata.copy(fontSize = 11.sp, lineHeight = 15.sp),
                color = Color(0xFFFFCC80),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isSubscribed) {
                Text(
                    text = "🎉 Welcome to the family! Check your inbox for pickling secrets.",
                    style = AchaariTypography.bodyPrimary.copy(fontSize = 13.sp),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            } else {
                OutlinedTextField(
                    value = emailAddress,
                    onValueChange = { emailAddress = it },
                    placeholder = { Text("Enter your email address...", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFFFB300),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                        focusedContainerColor = Color(0x11FFFFFF),
                        unfocusedContainerColor = Color(0x11FFFFFF),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (emailAddress.isNotBlank() && emailAddress.contains("@")) {
                            isLoading = true
                            coroutineScope.launch {
                                kotlinx.coroutines.delay(1200)
                                isLoading = false
                                isSubscribed = true
                                android.widget.Toast.makeText(context, "Welcome to the family!", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            android.widget.Toast.makeText(context, "Please enter a valid email", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB300)),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color(0xFF8B1E04), strokeWidth = 2.dp)
                    } else {
                        Text(
                            text = "Subscribe to secrets",
                            color = Color(0xFF3E2723),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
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

// --- PRODUCT GALLERY INTERACTIVE DRAWINGS & COMPONENTS ---

enum class AchaariGallerySlideType {
    MAIN_JAR,
    INGREDIENTS_CLOSEUP,
    SUN_CURED_STORY
}

data class AchaariGallerySlide(
    val title: String,
    val subtitle: String,
    val type: AchaariGallerySlideType
)

@Composable
fun IngredientsCloseupDrawing(
    modifier: Modifier = Modifier,
    category: String = "Pickles"
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val minDim = w.coerceAtMost(h)
        val center = androidx.compose.ui.geometry.Offset(w / 2f, h / 2f)

        // Draw wood container background / spice plate
        drawCircle(
            color = Color(0xFFEFE6DD),
            radius = minDim * 0.44f,
            center = center
        )
        drawCircle(
            color = Color(0xFFD7CCC8),
            radius = minDim * 0.44f,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = minDim * 0.03f)
        )

        // Draw dividers inside plate (elegant lines)
        val p = androidx.compose.ui.graphics.Path().apply {
            moveTo(center.x - minDim * 0.4f, center.y)
            lineTo(center.x + minDim * 0.4f, center.y)
            moveTo(center.x, center.y - minDim * 0.4f)
            lineTo(center.x, center.y + minDim * 0.4f)
        }
        drawPath(path = p, color = Color(0xFFBCAAA4).copy(alpha = 0.5f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))

        // Draw Spice piles in quadrants
        // 1. Mustard Seeds (top left)
        val topLeftCenter = androidx.compose.ui.geometry.Offset(center.x - minDim * 0.18f, center.y - minDim * 0.18f)
        drawCircle(color = Color(0xFF3E2723).copy(alpha = 0.15f), radius = minDim * 0.14f, center = topLeftCenter)
        // Draw little seed dots
        val seedOffsets = listOf(
            androidx.compose.ui.geometry.Offset(-15f, -10f), androidx.compose.ui.geometry.Offset(10f, 15f), androidx.compose.ui.geometry.Offset(-5f, 20f), androidx.compose.ui.geometry.Offset(20f, -15f),
            androidx.compose.ui.geometry.Offset(-20f, -25f), androidx.compose.ui.geometry.Offset(5f, -5f), androidx.compose.ui.geometry.Offset(-25f, 5f), androidx.compose.ui.geometry.Offset(25f, 15f),
            androidx.compose.ui.geometry.Offset(0f, -20f), androidx.compose.ui.geometry.Offset(-10f, 10f), androidx.compose.ui.geometry.Offset(15f, -10f), androidx.compose.ui.geometry.Offset(-12f, -15f)
        )
        seedOffsets.forEach { offset ->
            drawCircle(
                color = Color(0xFF1E100C),
                radius = minDim * 0.015f,
                center = topLeftCenter + (offset * (minDim / 200f))
            )
        }

        // 2. Fennel/Cumin (top right)
        val topRightCenter = androidx.compose.ui.geometry.Offset(center.x + minDim * 0.18f, center.y - minDim * 0.18f)
        drawCircle(color = Color(0xFFD4E157).copy(alpha = 0.25f), radius = minDim * 0.14f, center = topRightCenter)
        // Draw seed oval dashes
        for (i in 0 until 12) {
            val angle = i * 30f
            val rad = Math.toRadians(angle.toDouble())
            val px = topRightCenter.x + (Math.cos(rad) * minDim * 0.08f).toFloat()
            val py = topRightCenter.y + (Math.sin(rad) * minDim * 0.08f).toFloat()
            drawOval(
                color = Color(0xFF827717),
                topLeft = androidx.compose.ui.geometry.Offset(px - minDim * 0.01f, py - minDim * 0.02f),
                size = androidx.compose.ui.geometry.Size(minDim * 0.02f, minDim * 0.04f)
            )
        }

        // 3. Whole Red Chillies or Golden Ghee (bottom left)
        val bottomLeftCenter = androidx.compose.ui.geometry.Offset(center.x - minDim * 0.18f, center.y + minDim * 0.18f)
        if (category == "Ghee") {
            // Vedic cow butter curd drawing
            drawCircle(color = Color(0xFFFFD54F), radius = minDim * 0.14f, center = bottomLeftCenter)
            drawCircle(color = Color(0xFFF57F17), radius = minDim * 0.14f, center = bottomLeftCenter, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))
        } else {
            // Red Chilli drawing
            drawCircle(color = Color(0xFFFFEBEE), radius = minDim * 0.14f, center = bottomLeftCenter)
            val chilliPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(bottomLeftCenter.x - minDim * 0.1f, bottomLeftCenter.y + minDim * 0.08f)
                quadraticTo(
                    bottomLeftCenter.x + minDim * 0.08f, bottomLeftCenter.y - minDim * 0.08f,
                    bottomLeftCenter.x + minDim * 0.1f, bottomLeftCenter.y - minDim * 0.1f
                )
                quadraticTo(
                    bottomLeftCenter.x - minDim * 0.02f, bottomLeftCenter.y + minDim * 0.02f,
                    bottomLeftCenter.x - minDim * 0.1f, bottomLeftCenter.y + minDim * 0.08f
                )
            }
            drawPath(path = chilliPath, color = Color(0xFFC62828))
            // green stem
            drawLine(
                color = Color(0xFF2E7D32),
                start = androidx.compose.ui.geometry.Offset(bottomLeftCenter.x + minDim * 0.09f, bottomLeftCenter.y - Math.abs(minDim * 0.09f).toFloat()),
                end = androidx.compose.ui.geometry.Offset(bottomLeftCenter.x + minDim * 0.14f, bottomLeftCenter.y - Math.abs(minDim * 0.14f).toFloat()),
                strokeWidth = minDim * 0.015f
            )
        }

        // 4. Fenugreek Seeds / Rock Salt / Asafoetida (bottom right)
        val bottomRightCenter = androidx.compose.ui.geometry.Offset(center.x + minDim * 0.18f, center.y + minDim * 0.18f)
        drawCircle(color = Color(0xFFFFECB3).copy(alpha = 0.4f), radius = minDim * 0.14f, center = bottomRightCenter)
        // Little golden/amber square-ish seeds
        for (i in 0..8) {
            val offset = androidx.compose.ui.geometry.Offset(((i % 3) - 1) * 22f, ((i / 3) - 1) * 22f)
            drawRoundRect(
                color = Color(0xFFFF8F00),
                topLeft = bottomRightCenter + (offset * (minDim / 200f)) - androidx.compose.ui.geometry.Offset(minDim * 0.015f, minDim * 0.015f),
                size = androidx.compose.ui.geometry.Size(minDim * 0.03f, minDim * 0.03f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(minDim * 0.005f)
            )
        }
    }
}

@Composable
fun SunCuredStoryDrawing(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val minDim = w.coerceAtMost(h)

        // 1. Warm Glowing Sun (top-right area)
        val sunCenter = androidx.compose.ui.geometry.Offset(w * 0.75f, h * 0.28f)
        drawCircle(
            color = Color(0xFFFFF9C4).copy(alpha = 0.5f),
            radius = minDim * 0.35f,
            center = sunCenter
        )
        drawCircle(
            color = Color(0xFFFFE082).copy(alpha = 0.8f),
            radius = minDim * 0.22f,
            center = sunCenter
        )
        drawCircle(
            color = Color(0xFFFFCA28),
            radius = minDim * 0.14f,
            center = sunCenter
        )

        // Radiant Sunbeams / rays
        for (i in 0 until 8) {
            val angle = i * 45f
            val rad = Math.toRadians(angle.toDouble())
            val startX = sunCenter.x + (Math.cos(rad) * minDim * 0.18f).toFloat()
            val startY = sunCenter.y + (Math.sin(rad) * minDim * 0.18f).toFloat()
            val endX = sunCenter.x + (Math.cos(rad) * minDim * 0.38f).toFloat()
            val endY = sunCenter.y + (Math.sin(rad) * minDim * 0.38f).toFloat()
            drawLine(
                color = Color(0xFFFFD54F).copy(alpha = 0.6f),
                start = androidx.compose.ui.geometry.Offset(startX, startY),
                end = androidx.compose.ui.geometry.Offset(endX, endY),
                strokeWidth = minDim * 0.015f
            )
        }

        // 2. Traditional earthen curing shelf / platform
        val shelfPath = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.1f, h * 0.85f)
            lineTo(w * 0.9f, h * 0.85f)
            lineTo(w * 0.85f, h * 0.94f)
            lineTo(w * 0.15f, h * 0.94f)
            close()
        }
        drawPath(path = shelfPath, color = Color(0xFFD7CCC8))
        drawPath(path = shelfPath, color = Color(0xFF8D6E63), style = androidx.compose.ui.graphics.drawscope.Stroke(width = minDim * 0.015f))

        // 3. Earthen glass jar baking in sun heat (outline drawing)
        val jarLeft = w * 0.28f
        val jarTop = h * 0.44f
        val jarW = minDim * 0.28f
        val jarH = minDim * 0.40f

        // Draw Jar outline on platform
        drawRoundRect(
            color = Color(0x228D6E63),
            topLeft = androidx.compose.ui.geometry.Offset(jarLeft, jarTop),
            size = androidx.compose.ui.geometry.Size(jarW, jarH),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(jarW * 0.15f)
        )
        drawRoundRect(
            color = Color(0xFFBD4B2A),
            topLeft = androidx.compose.ui.geometry.Offset(jarLeft, jarTop),
            size = androidx.compose.ui.geometry.Size(jarW, jarH),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(jarW * 0.15f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = minDim * 0.02f)
        )

        // lid
        drawRoundRect(
            color = Color(0xFF3E2723),
            topLeft = androidx.compose.ui.geometry.Offset(jarLeft + jarW * 0.15f, jarTop - jarH * 0.15f),
            size = androidx.compose.ui.geometry.Size(jarW * 0.70f, jarH * 0.15f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(jarW * 0.05f)
        )

        // Heat waves rising from jar
        val wavePath = androidx.compose.ui.graphics.Path().apply {
            moveTo(jarLeft + jarW * 0.3f, jarTop - jarH * 0.2f)
            quadraticTo(jarLeft + jarW * 0.2f, jarTop - jarH * 0.32f, jarLeft + jarW * 0.32f, jarTop - jarH * 0.44f)
            
            moveTo(jarLeft + jarW * 0.7f, jarTop - jarH * 0.2f)
            quadraticTo(jarLeft + jarW * 0.6f, jarTop - jarH * 0.32f, jarLeft + jarW * 0.72f, jarTop - jarH * 0.44f)
        }
        drawPath(path = wavePath, color = Color(0xFFFFB74D).copy(alpha = 0.8f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = minDim * 0.015f))
    }
}

/**
 * Zoomable Wrapper component that supports dual-axis pinch, double tap to zoom, and drag/pan.
 */
@Composable
fun ZoomableContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Transparent)
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(1f, 4f)
                    if (scale == 1f) {
                        offset = androidx.compose.ui.geometry.Offset.Zero
                    } else {
                        offset = androidx.compose.ui.geometry.Offset(
                            x = offset.x + pan.x * scale,
                            y = offset.y + pan.y * scale
                        )
                    }
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        if (scale > 1f) {
                            scale = 1f
                            offset = androidx.compose.ui.geometry.Offset.Zero
                        } else {
                            scale = 2.5f
                        }
                    }
                )
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                ),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

/**
 * Immersive Full Screen Gallery Dialog with premium controls, Zoom gestures,
 * and seamless slide indicators.
 */
@Composable
fun FullScreenImagePreview(
    product: Product,
    selectedWeight: String,
    initialPage: Int,
    slides: List<AchaariGallerySlide>,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { slides.size })

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFC110907)) // Very dark premium chocolate/black background
        ) {
            // Close Button
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(24.dp)
                    .size(44.dp)
                    .background(Color.White.copy(alpha = 0.15f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close Preview",
                    tint = Color.White
                )
            }

            // Slide Counter (top center)
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 32.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.4f))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${pagerState.currentPage + 1} / ${slides.size}",
                    color = Color(0xFFFFD54F),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            // Interactive Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.75f)
                    .align(Alignment.Center)
            ) { page ->
                val slide = slides[page]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    ZoomableContainer(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        when (slide.type) {
                            AchaariGallerySlideType.MAIN_JAR -> {
                                Box(
                                    modifier = Modifier.size(240.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (product.id == "p_mango" && selectedWeight == "900g") {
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
                            }
                            AchaariGallerySlideType.INGREDIENTS_CLOSEUP -> {
                                IngredientsCloseupDrawing(
                                    modifier = Modifier.size(240.dp),
                                    category = product.category
                                )
                            }
                            AchaariGallerySlideType.SUN_CURED_STORY -> {
                                SunCuredStoryDrawing(
                                    modifier = Modifier.size(250.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Text Story details for Slide
                    Text(
                        text = slide.title,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = slide.subtitle,
                        color = Color(0xFFFFE0B2),
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Indicator Dots at bottom
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 40.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                slides.forEachIndexed { index, _ ->
                    val isSelected = index == pagerState.currentPage
                    val width by animateDpAsState(
                        targetValue = if (isSelected) 24.dp else 8.dp,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "dotWidth"
                    )
                    val color by animateColorAsState(
                        targetValue = if (isSelected) Color(0xFFFFD54F) else Color.White.copy(alpha = 0.3f),
                        animationSpec = tween(150),
                        label = "dotColor"
                    )
                    Box(
                        modifier = Modifier
                            .size(width = width, height = 8.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }
        }
    }
}

/**
 * Main Premium Product Image Gallery Component featuring a smooth auto/manual Horizontal Pager,
 * full page indicators, immersive gestures, and beautiful hand-crafted illustration pages.
 */
@Composable
fun AchaariProductImageGallery(
    product: Product,
    selectedWeight: String,
    modifier: Modifier = Modifier
) {
    val slides = remember(product.id, selectedWeight) {
        listOf(
            AchaariGallerySlide(
                title = product.name.split("(").firstOrNull()?.trim() ?: product.name,
                subtitle = "Handcrafted with love in small batches. Premium traditional jar layout.",
                type = AchaariGallerySlideType.MAIN_JAR
            ),
            AchaariGallerySlide(
                title = "Hand-Selected Spice Ingredients",
                subtitle = "Pure cold-pressed mustard oil, whole spices roasted over dry firewood, and farm-fresh ingredients.",
                type = AchaariGallerySlideType.INGREDIENTS_CLOSEUP
            ),
            AchaariGallerySlide(
                title = "Traditional Solar Cured Story",
                subtitle = "Aged naturally under the morning sun in traditional glass jars to develop robust authentic ferments.",
                type = AchaariGallerySlideType.SUN_CURED_STORY
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { slides.size })
    var showFullscreenDialog by remember { mutableStateOf(false) }
    var selectedFullscreenPage by remember { mutableStateOf(0) }

    if (showFullscreenDialog) {
        FullScreenImagePreview(
            product = product,
            selectedWeight = selectedWeight,
            initialPage = selectedFullscreenPage,
            slides = slides,
            onDismiss = { showFullscreenDialog = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFCF9F2), Color(0xFFF5EFEB))
                )
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Slider Content
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val slide = slides[page]
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable {
                            selectedFullscreenPage = page
                            showFullscreenDialog = true
                        }
                        .padding(top = 45.dp, bottom = 25.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (slide.type) {
                        AchaariGallerySlideType.MAIN_JAR -> {
                            Box(
                                modifier = Modifier.size(160.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (product.id == "p_mango" && selectedWeight == "900g") {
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
                        }
                        AchaariGallerySlideType.INGREDIENTS_CLOSEUP -> {
                            IngredientsCloseupDrawing(
                                modifier = Modifier.size(160.dp),
                                category = product.category
                            )
                        }
                        AchaariGallerySlideType.SUN_CURED_STORY -> {
                            SunCuredStoryDrawing(
                                modifier = Modifier.size(170.dp)
                            )
                        }
                    }
                }
            }

            // Hint badge: "Tap to Zoom"
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x8D1E100C))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ZoomIn,
                        contentDescription = "Tap to zoom",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "TAP TO ZOOM",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }

        // Indicator dots at bottom of pager
        Row(
            modifier = Modifier.padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            slides.forEachIndexed { index, _ ->
                val isSelected = index == pagerState.currentPage
                val width by animateDpAsState(
                    targetValue = if (isSelected) 14.dp else 6.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    label = "dotWidth"
                )
                val alpha by animateFloatAsState(
                    targetValue = if (isSelected) 1.0f else 0.4f,
                    animationSpec = tween(150),
                    label = "dotAlpha"
                )
                Box(
                    modifier = Modifier
                        .size(width = width, height = 6.dp)
                        .clip(CircleShape)
                        .background(
                            color = Color(0xFFBD4B2A).copy(alpha = alpha)
                        )
                )
            }
        }
    }
}

@Composable
fun SizeJarIcon(
    sizeMultiplier: Float,
    tint: Color,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.Canvas(modifier = modifier.size((22 * sizeMultiplier).dp)) {
        val w = size.width
        val h = size.height
        val jarPath = androidx.compose.ui.graphics.Path().apply {
            // Jar mouth/lid
            moveTo(w * 0.25f, h * 0.12f)
            lineTo(w * 0.75f, h * 0.12f)
            lineTo(w * 0.75f, h * 0.24f)
            lineTo(w * 0.25f, h * 0.24f)
            close()
            
            // Jar neck
            moveTo(w * 0.32f, h * 0.24f)
            lineTo(w * 0.68f, h * 0.24f)
            
            // Jar body
            lineTo(w * 0.82f, h * 0.45f)
            lineTo(w * 0.82f, h * 0.88f)
            quadraticTo(w * 0.82f, h * 0.95f, w * 0.72f, h * 0.95f)
            lineTo(w * 0.28f, h * 0.95f)
            quadraticTo(w * 0.18f, h * 0.95f, w * 0.18f, h * 0.88f)
            lineTo(w * 0.18f, h * 0.45f)
            close()
        }
        drawPath(
            path = jarPath,
            color = tint,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
        )
    }
}

fun getWeightVisualMultiplier(weight: String): Float {
    return when {
        weight.contains("75") -> 0.75f
        weight.contains("175") -> 0.9f
        weight.contains("250") -> 0.95f
        weight.contains("450") -> 1.05f
        weight.contains("500") -> 1.1f
        weight.contains("900") -> 1.25f
        weight.contains("1L") || weight.contains("1kg") -> 1.3f
        else -> 1.0f
    }
}

fun getStockStatusForWeight(weight: String, productId: String): Pair<String, Color> {
    return when {
        weight.contains("900") || weight.contains("1L") || weight.contains("1kg") -> {
            if (productId == "p_mango") {
                Pair("Only 3 Left", Color(0xFFC62828))
            } else {
                Pair("Only 8 Left", Color(0xFFE65100))
            }
        }
        weight.contains("450") || weight.contains("500") -> {
            Pair("Low Stock", Color(0xFFE65100))
        }
        else -> {
            Pair("In Stock", Color(0xFF2E7D32))
        }
    }
}

// --- PRODUCT DETAIL OVERLAY SCREEN ---

@Composable
fun ProductDetailOverlay(
    product: Product,
    viewModel: AchaariViewModel,
    onDismiss: () -> Unit,
    onBuyNowClick: () -> Unit = {}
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
                ) {
                    AchaariProductImageGallery(
                        product = product,
                        selectedWeight = selectedWeight,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Back button
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(16.dp)
                            .size(40.dp)
                            .background(Color.White.copy(alpha = 0.85f), CircleShape)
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
                            .background(Color.White.copy(alpha = 0.85f), CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = if (isFav) Color(0xFFBD4B2A) else Color.Gray
                        )
                    }
                }

                // Body content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                ) {
                    // --- PREMIUM BRAND HEADER ---
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Brand and SKU
                        Column {
                            Text(
                                text = "ACHAARI BROTHERS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFBD4B2A),
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            val sku = "AB-${product.category.take(3).uppercase()}-${product.id.substringAfter("p_").uppercase()}-${selectedWeight.uppercase()}"
                            Text(
                                text = "SKU: $sku",
                                fontSize = 10.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        // Veg Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFE8F5E9))
                                .border(BorderStroke(1.dp, Color(0xFFC8E6C9)), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .border(BorderStroke(1.dp, Color(0xFF4A7C59)))
                                        .padding(1.5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(Color(0xFF4A7C59))
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "100% VEG",
                                    color = Color(0xFF4A7C59),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // --- PRODUCT NAME ---
                    Text(
                        text = product.name,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF3E2723),
                        fontFamily = FontFamily.Serif,
                        lineHeight = 28.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // --- SUBTITLE & DESCRIPTION SUBTITLE ---
                    val processingMethod = when (product.category) {
                        "Pickles" -> "Traditionally Matured in Sunlight"
                        "Ghee" -> "Vedic Bilona Hand-Churned Method"
                        "Vinegar" -> "Naturally Fermented & Aged"
                        "Jaggery" -> "Organic, Unrefined & Chemical-Free"
                        else -> "Traditionally Prepared Gourmet Selection"
                    }
                    Text(
                        text = "${product.texture} • $processingMethod",
                        fontSize = 12.sp,
                        color = Color(0xFFBD4B2A),
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // --- RATING & STOCK STATUS ROW ---
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Rating & reviews
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFFFDF9))
                                .border(BorderStroke(1.dp, Color(0xFFF5EFEB)), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Star",
                                tint = Color(0xFFFFB300),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${product.rating}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF3E2723)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "•",
                                fontSize = 12.sp,
                                color = Color.LightGray
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${product.reviewsCount} Reviews",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Gray
                            )
                        }

                        // Stock Status Badge
                        val isLowStock = product.id == "p_mango"
                        val stockText = if (isLowStock) "Only 8 Jars Left!" else "In Stock"
                        val stockBg = if (isLowStock) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)
                        val stockColor = if (isLowStock) Color(0xFFC62828) else Color(0xFF2E7D32)
                        
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(stockBg)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(stockColor)
                                )
                                Text(
                                    text = stockText.uppercase(),
                                    color = stockColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // --- PRICING CARD SECTION ---
                    val mrpPrice = (singlePrice * 1.25).toInt()
                    val discountPct = 20

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFCF9F2)),
                        border = BorderStroke(1.dp, Color(0xFFE5DDD3))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "₹${singlePrice.toInt()}",
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFFBD4B2A)
                                    )
                                    Text(
                                        text = "MRP ₹$mrpPrice",
                                        fontSize = 14.sp,
                                        color = Color.Gray,
                                        textDecoration = TextDecoration.LineThrough,
                                        modifier = Modifier.padding(bottom = 3.dp)
                                    )
                                }
                                Text(
                                    text = "Inclusive of all taxes • Pack size: $selectedWeight",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            // Discount Percentage Badge
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFBD4B2A))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "$discountPct% OFF",
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // --- INTERACTION BUTTONS (SHARE & WISHLIST) ---
                    val context = LocalContext.current
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Share Button
                        OutlinedButton(
                            onClick = {
                                Toast.makeText(
                                    context,
                                    "Product link for ${product.name} copied! Share the authentic taste.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            border = BorderStroke(1.dp, Color(0xFFBD4B2A)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFBD4B2A)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Share",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Wishlist Button inside the layout
                        Button(
                            onClick = { viewModel.toggleFavorite(product) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFav) Color(0xFF3E2723) else Color(0xFFFCF9F2),
                                contentColor = if (isFav) Color.White else Color(0xFF3E2723)
                            ),
                            border = if (!isFav) BorderStroke(1.dp, Color(0xFFE5DDD3)) else null,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Wishlist",
                                tint = if (isFav) Color(0xFFBD4B2A) else Color.Gray,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isFav) "Wishlisted" else "Wishlist",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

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
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        product.weightOptions.forEach { weight ->
                            val isSelected = selectedWeight == weight
                            
                            val bgAnimate by animateColorAsState(
                                targetValue = if (isSelected) Color(0xFFBD4B2A) else Color.White,
                                label = "bg"
                            )
                            val borderAnimate by animateColorAsState(
                                targetValue = if (isSelected) Color(0xFFBD4B2A) else Color(0xFFE5DDD3),
                                label = "border"
                            )
                            val titleColorAnimate by animateColorAsState(
                                targetValue = if (isSelected) Color.White else Color(0xFF3E2723),
                                label = "title"
                            )
                            val priceColorAnimate by animateColorAsState(
                                targetValue = if (isSelected) Color(0xFFFFD54F) else Color(0xFFBD4B2A),
                                label = "price"
                            )
                            val scaleAnimate by animateFloatAsState(
                                targetValue = if (isSelected) 1.05f else 1.0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow
                                ),
                                label = "scale"
                            )
                            
                            val stockStatus = getStockStatusForWeight(weight, product.id)
                            val stockColorAnimate by animateColorAsState(
                                targetValue = if (isSelected) Color.White.copy(alpha = 0.85f) else stockStatus.second,
                                label = "stockColor"
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .graphicsLayer(
                                        scaleX = scaleAnimate,
                                        scaleY = scaleAnimate
                                    )
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bgAnimate)
                                    .border(
                                        width = 1.5.dp,
                                        color = borderAnimate,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedWeight = weight }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    // Visual Jar Icon scales by weight capacity
                                    SizeJarIcon(
                                        sizeMultiplier = getWeightVisualMultiplier(weight),
                                        tint = titleColorAnimate,
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    )
                                    
                                    Text(
                                        text = weight,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        color = titleColorAnimate
                                    )
                                    
                                    // Calculate relative price for this option
                                    val optIdx = product.weightOptions.indexOf(weight)
                                    val multi = product.priceMultipliers.getOrNull(optIdx) ?: 1.0
                                    Text(
                                        text = "₹${(product.basePrice * multi).toInt()}",
                                        fontSize = 11.sp,
                                        color = priceColorAnimate,
                                        fontWeight = FontWeight.Bold
                                    )

                                    // Dynamic Stock Availability Status
                                    Text(
                                        text = stockStatus.first,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black,
                                        color = stockColorAnimate,
                                        letterSpacing = 0.2.sp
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

                    Spacer(modifier = Modifier.height(24.dp))
                    AchaariTrustSection(modifier = Modifier.fillMaxWidth())

                    Spacer(modifier = Modifier.height(24.dp))
                    Divider(color = Color(0xFFE5DDD3).copy(alpha = 0.5f), thickness = 1.dp)

                    Spacer(modifier = Modifier.height(16.dp))
                    AchaariDeliveryAvailabilitySection(
                        product = product,
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                    Divider(color = Color(0xFFE5DDD3).copy(alpha = 0.5f), thickness = 1.dp)

                    AchaariCustomerReviewsSection(
                        product = product,
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                    Divider(color = Color(0xFFE5DDD3).copy(alpha = 0.5f), thickness = 1.dp)

                    AchaariRecommendationsContainer(
                        product = product,
                        viewModel = viewModel,
                        onProductClick = { newProduct ->
                            viewModel.selectProduct(newProduct)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Bottom buy/purchase panel (Improved & Highly Polished)
                Surface(
                    tonalElevation = 12.dp,
                    color = Color(0xFFFFFDF9),
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, Color(0xFFF5EFEB)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        // Top Row: Price info & Quantity Selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Elegant Price & Savings Display
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Total Price:",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Gray
                                    )
                                    // Animated Price Ticker
                                    AnimatedContent(
                                        targetState = totalPrice.toInt(),
                                        transitionSpec = {
                                            slideInVertically { height -> height } + fadeIn() togetherWith
                                                    slideOutVertically { height -> -height } + fadeOut()
                                        },
                                        label = "totalPriceTicker"
                                    ) { targetPrice ->
                                        Text(
                                            text = "₹$targetPrice",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFFBD4B2A)
                                        )
                                    }
                                }

                                val savedAmount = ((singlePrice * 1.25 - singlePrice) * quantity).toInt()
                                if (savedAmount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFFE8F5E9))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "SAVED ₹$savedAmount",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF2E7D32)
                                        )
                                    }
                                }
                            }

                            // Capsule-Style Quantity Selector (Compact)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color(0xFFFCF9F2))
                                    .border(BorderStroke(1.dp, Color(0xFFE5DDD3)), RoundedCornerShape(20.dp))
                                    .padding(horizontal = 2.dp, vertical = 2.dp)
                            ) {
                                IconButton(
                                    onClick = { if (quantity > 1) quantity-- },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (quantity > 1) Color.White else Color.Transparent)
                                        .shadow(if (quantity > 1) 0.5.dp else 0.dp, CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "Decrease Quantity",
                                        tint = if (quantity > 1) Color(0xFFBD4B2A) else Color.LightGray,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                
                                AnimatedContent(
                                    targetState = quantity,
                                    transitionSpec = {
                                        if (targetState > initialState) {
                                            slideInVertically { height -> height } + fadeIn() togetherWith
                                                    slideOutVertically { height -> -height } + fadeOut()
                                        } else {
                                            slideInVertically { height -> -height } + fadeIn() togetherWith
                                                    slideOutVertically { height -> height } + fadeOut()
                                        }.using(
                                            SizeTransform(clip = false)
                                        )
                                    },
                                    label = "quantityTicker"
                                ) { targetQty ->
                                    Text(
                                        text = targetQty.toString(),
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF3E2723),
                                        textAlign = TextAlign.Center
                                    )
                                }
                                
                                IconButton(
                                    onClick = { quantity++ },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                        .shadow(0.5.dp, CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Increase Quantity",
                                        tint = Color(0xFFBD4B2A),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Bottom Row: Wishlist + Add to Cart + Buy Now
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Tactile Wishlist button with smooth spring/scale animation
                            var isWishlistPressed by remember { mutableStateOf(false) }
                            val scale by animateFloatAsState(
                                targetValue = if (isWishlistPressed) 0.85f else 1.0f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                                label = "wishlistScale"
                            )

                            IconButton(
                                onClick = {
                                    isWishlistPressed = true
                                    viewModel.toggleFavorite(product)
                                },
                                modifier = Modifier
                                    .graphicsLayer(scaleX = scale, scaleY = scale)
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isFav) Color(0xFFFCEBE6) else Color(0xFFFCF9F2))
                                    .border(
                                        BorderStroke(
                                            1.dp,
                                            if (isFav) Color(0xFFE57373) else Color(0xFFE5DDD3)
                                        ),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .testTag("purchase_wishlist_button")
                            ) {
                                LaunchedEffect(isWishlistPressed) {
                                    if (isWishlistPressed) {
                                        delay(150)
                                        isWishlistPressed = false
                                    }
                                }
                                Icon(
                                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Toggle Wishlist",
                                    tint = if (isFav) Color(0xFFD32F2F) else Color(0xFF5D4037),
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            // Add to Cart Button (Outlined/Slight Fill style)
                            var isAddingToCart by remember { mutableStateOf(false) }
                            val addToCartScale by animateFloatAsState(
                                targetValue = if (isAddingToCart) 0.95f else 1.0f,
                                label = "addToCartScale"
                            )

                            Button(
                                onClick = {
                                    isAddingToCart = true
                                    viewModel.addToCart(product, quantity, selectedWeight)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF4A7C59)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.5.dp, Color(0xFF4A7C59)),
                                modifier = Modifier
                                    .graphicsLayer(scaleX = addToCartScale, scaleY = addToCartScale)
                                    .height(48.dp)
                                    .weight(1f)
                                    .testTag("purchase_add_to_cart_button")
                            ) {
                                LaunchedEffect(isAddingToCart) {
                                    if (isAddingToCart) {
                                        delay(500)
                                        isAddingToCart = false
                                        // Dismiss overlay
                                        onDismiss()
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    if (isAddingToCart) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            color = Color(0xFF4A7C59),
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Adding...", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.AddShoppingCart,
                                            contentDescription = "Add to Cart",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Add to Cart", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // Buy Now Button (Premium, solid filled brand color)
                            var isBuyingNow by remember { mutableStateOf(false) }
                            val buyNowScale by animateFloatAsState(
                                targetValue = if (isBuyingNow) 0.95f else 1.0f,
                                label = "buyNowScale"
                            )

                            Button(
                                onClick = {
                                    isBuyingNow = true
                                    viewModel.addToCart(product, quantity, selectedWeight)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFBD4B2A),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .graphicsLayer(scaleX = buyNowScale, scaleY = buyNowScale)
                                    .height(48.dp)
                                    .weight(1f)
                                    .testTag("purchase_buy_now_button")
                            ) {
                                LaunchedEffect(isBuyingNow) {
                                    if (isBuyingNow) {
                                        delay(500)
                                        isBuyingNow = false
                                        // Navigate to checkout directly via callback
                                        onBuyNowClick()
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FlashOn,
                                        contentDescription = "Buy Now",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Buy Now", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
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

        // Trust Section
        item {
            AchaariTrustSection(modifier = Modifier.fillMaxWidth())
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

@Composable
fun AchaariReviewCard(
    review: CustomerReview,
    onImageClick: (String) -> Unit,
    onHelpfulClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(1.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFE5DDD3).copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Row: Avatar & Name + Verified Badge + Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Initials Avatar
                    val initials = review.userName.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString("").uppercase()
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFBD4B2A).copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (initials.isNotEmpty()) initials else "U",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFBD4B2A)
                        )
                    }
                    
                    Column {
                        Text(
                            text = review.userName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF3E2723)
                        )
                        if (review.verifiedPurchase) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Verified",
                                    tint = Color(0xFF4A7C59),
                                    modifier = Modifier.size(10.dp)
                                )
                                Text(
                                    text = "Verified Buyer",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF4A7C59)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = review.date,
                    fontSize = 10.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
            }

            // Rating Bar + Title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                    for (i in 1..5) {
                        val filled = i <= review.rating
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = if (filled) Color(0xFFFFB300) else Color(0xFFE5DDD3),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
                Text(
                    text = review.title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3E2723),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Review Description/Text
            Text(
                text = review.reviewText,
                fontSize = 11.sp,
                color = Color.DarkGray,
                lineHeight = 15.sp
            )

            // Review Images Row (if any)
            if (review.imageUrls.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(review.imageUrls) { url ->
                        Card(
                            modifier = Modifier
                                .size(56.dp)
                                .clickable { onImageClick(url) },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0xFFE5DDD3))
                        ) {
                            AsyncImage(
                                model = url,
                                contentDescription = "Review Photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }

            // Helpful feedback row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (review.isHelpfulClicked) Color(0xFFBD4B2A).copy(alpha = 0.08f) else Color.Transparent)
                        .clickable(onClick = onHelpfulClick)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (review.isHelpfulClicked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Helpful Button",
                        tint = if (review.isHelpfulClicked) Color(0xFFBD4B2A) else Color.Gray,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (review.helpfulCount > 0) "Helpful (${review.helpfulCount})" else "Helpful",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (review.isHelpfulClicked) Color(0xFFBD4B2A) else Color.Gray
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchaariWriteReviewDialog(
    productId: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (name: String, rating: Int, title: String, text: String, mockImage: String?) -> Unit
) {
    var rating by remember { mutableStateOf(5) }
    var name by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }
    
    // For supporting simulated customer image addition
    var selectedMockImage by remember { mutableStateOf<String?>(null) }

    val mockImages = listOf(
        "https://images.unsplash.com/photo-1596797038530-2c107229654b?auto=format&fit=crop&q=80&w=300",
        "https://images.unsplash.com/photo-1589135303604-b93b8c7a2849?auto=format&fit=crop&q=80&w=300",
        "https://images.unsplash.com/photo-1544816155-12df9643f363?auto=format&fit=crop&q=80&w=300"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 16.dp)
                .shadow(16.dp, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Share Your Experience",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723),
                        fontFamily = FontFamily.Serif
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                // Interactive Stars
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Your Rating",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        letterSpacing = 0.5.sp
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 1..5) {
                            val active = i <= rating
                            Icon(
                                imageVector = if (active) Icons.Filled.Star else Icons.Outlined.Star,
                                contentDescription = "Rate $i stars",
                                tint = if (active) Color(0xFFFFB300) else Color(0xFFE5DDD3),
                                modifier = Modifier
                                    .size(36.dp)
                                    .clickable { rating = i }
                            )
                        }
                    }
                    val ratingLabel = when (rating) {
                        1 -> "Disappointed"
                        2 -> "Could be better"
                        3 -> "Good & Authentic"
                        4 -> "Delighted!"
                        else -> "Absolute Perfection!"
                    }
                    Text(
                        text = ratingLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFBD4B2A)
                    )
                }

                // Name Input
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Your Name",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723)
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = { Text("e.g. Ramesh Kumar", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFBD4B2A),
                            unfocusedBorderColor = Color(0xFFE5DDD3),
                            focusedContainerColor = Color(0xFFFFFDF9)
                        ),
                        singleLine = true
                    )
                }

                // Title Input
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Review Title",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723)
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        placeholder = { Text("e.g. Absolute nostalgic flavor!", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFBD4B2A),
                            unfocusedBorderColor = Color(0xFFE5DDD3),
                            focusedContainerColor = Color(0xFFFFFDF9)
                        ),
                        singleLine = true
                    )
                }

                // Description Input
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Detailed Review",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723)
                    )
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = { Text("Write your detailed experience here...", fontSize = 12.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFBD4B2A),
                            unfocusedBorderColor = Color(0xFFE5DDD3),
                            focusedContainerColor = Color(0xFFFFFDF9)
                        ),
                        maxLines = 5
                    )
                }

                // Add Customer Image Section
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Add Review Photo (Optional)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723)
                    )
                    
                    if (selectedMockImage == null) {
                        Button(
                            onClick = {
                                // Pick a random gorgeous pickle mock photo from our list
                                selectedMockImage = mockImages.random()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFCF9F2)),
                            border = BorderStroke(1.dp, Color(0xFFE5DDD3)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AddCircle,
                                    contentDescription = "Add Photo",
                                    tint = Color(0xFFBD4B2A),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Simulate Adding Photo",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF3E2723)
                                )
                            }
                        }
                    } else {
                        // Display attached thumbnail
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFFCF9F2))
                                .border(BorderStroke(1.dp, Color(0xFFE5DDD3)), RoundedCornerShape(10.dp))
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Card(
                                    modifier = Modifier.size(44.dp),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    AsyncImage(
                                        model = selectedMockImage,
                                        contentDescription = "Selected Photo",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Text(
                                    text = "pickle_photo_attached.jpg",
                                    fontSize = 10.sp,
                                    color = Color.DarkGray,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            IconButton(onClick = { selectedMockImage = null }, modifier = Modifier.size(24.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Remove",
                                    tint = Color.Red,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Submit/Cancel buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, Color(0xFFE5DDD3))
                    ) {
                        Text(text = "Cancel", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            if (text.isNotBlank()) {
                                onSubmit(name, rating, title, text, selectedMockImage)
                            }
                        },
                        enabled = text.isNotBlank() && !isSubmitting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFBD4B2A),
                            disabledContainerColor = Color(0xFFE5DDD3)
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text(text = "Submit", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AchaariCustomerReviewsSection(
    product: Product,
    viewModel: AchaariViewModel,
    modifier: Modifier = Modifier
) {
    val reviewsMap by viewModel.productReviews.collectAsState()
    val isSubmitting by viewModel.isReviewSubmitting.collectAsState()
    val reviews = reviewsMap[product.id] ?: emptyList()

    var sortOption by remember { mutableStateOf("Most Relevant") }
    var isSortingLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    var showWriteReviewDialog by remember { mutableStateOf(false) }
    var selectedImageUrlForPreview by remember { mutableStateOf<String?>(null) }

    val totalReviews = reviews.size
    val averageRating = if (totalReviews > 0) reviews.map { it.rating }.average() else product.rating
    val displayReviewCount = if (totalReviews > 0) totalReviews else product.reviewsCount

    // Sort the reviews
    val sortedReviews = remember(reviews, sortOption) {
        when (sortOption) {
            "Highest Rated" -> reviews.sortedByDescending { it.rating }
            "Lowest Rated" -> reviews.sortedBy { it.rating }
            "Latest" -> reviews // Pre-populated are in latest order already
            else -> reviews.sortedByDescending { it.helpfulCount } // Most Relevant
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "CUSTOMER REVIEWS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFBD4B2A),
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = "What Our Family Says",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3E2723),
                    fontFamily = FontFamily.Serif
                )
            }

            Button(
                onClick = { showWriteReviewDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD4B2A)),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Write Review",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Write Review",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (totalReviews == 0) {
            // EMPTY STATE
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFCF9F2).copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFE5DDD3).copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "🍯",
                        fontSize = 36.sp
                    )
                    Text(
                        text = "No Reviews Yet",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723)
                    )
                    Text(
                        text = "Be the first to share your experience! Your honest feedback helps others discover authentic tastes.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        lineHeight = 15.sp,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    Button(
                        onClick = { showWriteReviewDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A7C59)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = "Share Your Feedback",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        } else {
            // RATING SUMMARY & BREAKDOWN CARD
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(1.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFE5DDD3).copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Column: Big Rating
                    Column(
                        modifier = Modifier.weight(0.4f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = String.format("%.1f", averageRating),
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF3E2723),
                            fontFamily = FontFamily.Serif
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (i in 1..5) {
                                val filled = i <= averageRating.toInt()
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = if (filled) Color(0xFFFFB300) else Color(0xFFE5DDD3),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Based on $displayReviewCount reviews",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Divider
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(80.dp)
                            .background(Color(0xFFE5DDD3).copy(alpha = 0.5f))
                            .padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    // Right Column: Breakdown bars
                    Column(
                        modifier = Modifier.weight(0.6f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (star in 5 downTo 1) {
                            val count = reviews.count { it.rating == star }
                            val pct = if (totalReviews > 0) {
                                count.toFloat() / totalReviews
                            } else {
                                // Fallback static breakdown for premium visual appeal if empty
                                when (star) {
                                    5 -> 0.85f
                                    4 -> 0.10f
                                    3 -> 0.03f
                                    2 -> 0.01f
                                    else -> 0.01f
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "$star ★",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF3E2723),
                                    modifier = Modifier.width(22.dp)
                                )
                                LinearProgressIndicator(
                                    progress = { pct },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = Color(0xFFFFB300),
                                    trackColor = Color(0xFFFCF9F2),
                                    strokeCap = StrokeCap.Round
                                )
                                Text(
                                    text = "${(pct * 100).toInt()}%",
                                    fontSize = 9.sp,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.width(24.dp),
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // SORTING BAR
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Sort:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3E2723)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val options = listOf("Most Relevant", "Latest", "Highest Rated", "Lowest Rated")
                    items(options) { opt ->
                        val isSelected = sortOption == opt
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) Color(0xFFBD4B2A) else Color(0xFFFCF9F2))
                                .border(
                                    BorderStroke(1.dp, if (isSelected) Color(0xFFBD4B2A) else Color(0xFFE5DDD3)),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    if (sortOption != opt) {
                                        coroutineScope.launch {
                                            isSortingLoading = true
                                            sortOption = opt
                                            delay(500) // Simulated quick sorting
                                            isSortingLoading = false
                                        }
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = opt,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else Color(0xFF3E2723)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // REVIEWS CARDS / LOADING SHIMMER
            if (isSortingLoading) {
                // LOADING STATE: Shimmer Placeholder Cards
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    repeat(2) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFE5DDD3).copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFFCF9F2)))
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(modifier = Modifier.width(80.dp).height(10.dp).background(Color(0xFFFCF9F2)))
                                        Box(modifier = Modifier.width(40.dp).height(8.dp).background(Color(0xFFFCF9F2)))
                                    }
                                }
                                Box(modifier = Modifier.fillMaxWidth().height(12.dp).background(Color(0xFFFCF9F2)))
                                Box(modifier = Modifier.fillMaxWidth(0.7f).height(12.dp).background(Color(0xFFFCF9F2)))
                            }
                        }
                    }
                }
            } else {
                // RENDER CARDS
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    sortedReviews.forEach { review ->
                        AchaariReviewCard(
                            review = review,
                            onImageClick = { selectedImageUrlForPreview = it },
                            onHelpfulClick = { viewModel.toggleHelpful(product.id, review.id) }
                        )
                    }
                }
            }
        }
    }

    // WRITE REVIEW DIALOG
    if (showWriteReviewDialog) {
        AchaariWriteReviewDialog(
            productId = product.id,
            isSubmitting = isSubmitting,
            onDismiss = { showWriteReviewDialog = false },
            onSubmit = { name, rating, title, text, mockImage ->
                viewModel.submitReview(
                    productId = product.id,
                    userName = name,
                    rating = rating,
                    title = title,
                    reviewText = text,
                    imageUrls = if (mockImage != null) listOf(mockImage) else emptyList()
                )
                showWriteReviewDialog = false
            }
        )
    }

    // IMAGE PREVIEW DIALOG
    if (selectedImageUrlForPreview != null) {
        Dialog(
            onDismissRequest = { selectedImageUrlForPreview = null }
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .wrapContentHeight()
                    .shadow(12.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Black)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = selectedImageUrlForPreview,
                        contentDescription = "Customer Review Photo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )

                    // Close button
                    IconButton(
                        onClick = { selectedImageUrlForPreview = null },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .size(32.dp)
                            .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Preview",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

// --- REUSABLE HORIZONTAL PRODUCT CARD ---
@Composable
fun HorizontalProductCard(
    product: Product,
    isFavorite: Boolean,
    onProductClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onAddToCartDirect: () -> Unit,
    modifier: Modifier = Modifier,
    isOutOfStock: Boolean = (product.id == "p_carrot" || product.id == "p_redish")
) {
    val mrpPrice = (product.basePrice * 1.25).toInt()
    val discountedPrice = product.basePrice.toInt()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (!isOutOfStock) {
                    Modifier.clickable { onProductClick() }
                } else {
                    Modifier
                }
            )
            .shadow(AchaariElevation.Level1, AchaariShapes.Medium)
            .border(1.dp, AchaariDesign.border().copy(alpha = 0.5f), AchaariShapes.Medium),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = AchaariShapes.Medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Column: Product Drawing
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(AchaariShapes.Small)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                AchaariDesign.primaryColor().copy(alpha = 0.05f),
                                AchaariDesign.background().copy(alpha = 0.1f)
                            )
                        )
                    )
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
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
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "SOLD OUT",
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Right Column: Description and details
            Column(
                modifier = Modifier
                    .weight(1f)
                    .alpha(if (isOutOfStock) 0.5f else 1.0f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ACHAARI BROTHERS",
                        style = AchaariTypography.metadata,
                        color = AchaariDesign.secondaryColor(),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )

                    IconButton(
                        onClick = onFavoriteToggle,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) AchaariDesign.primaryColor() else Color.LightGray,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = product.name,
                    style = AchaariTypography.componentHeading,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Pack of ${product.weightOptions.firstOrNull() ?: "175g"}",
                    style = AchaariTypography.metadata,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "₹$discountedPrice",
                            style = AchaariTypography.componentHeading,
                            color = AchaariDesign.primaryColor(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "₹$mrpPrice",
                            style = AchaariTypography.metadata,
                            color = Color.Gray,
                            textDecoration = TextDecoration.LineThrough,
                            fontSize = 10.sp
                        )
                    }

                    if (!isOutOfStock) {
                        Button(
                            onClick = onAddToCartDirect,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AchaariDesign.primaryColor()
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(24.dp)
                        ) {
                            Text(
                                text = "ADD",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- FREQUENTLY BOUGHT TOGETHER SECTION ---
@Composable
fun AchaariFrequentlyBoughtTogetherSection(
    product: Product,
    viewModel: AchaariViewModel,
    modifier: Modifier = Modifier
) {
    val complementaryProduct = remember(product.id) {
        if (product.category == "Pickles") {
            ProductCatalog.getProductById("p_gaon_ghee") ?: ProductCatalog.products.first { it.category == "Ghee" }
        } else {
            ProductCatalog.getProductById("p_mango") ?: ProductCatalog.products.first { it.category == "Pickles" }
        }
    }

    var isCurrentChecked by remember { mutableStateOf(true) }
    var isComplementaryChecked by remember { mutableStateOf(true) }
    val coroutineScope = rememberCoroutineScope()
    var showBundleAddedToast by remember { mutableStateOf(false) }

    val currentPrice = product.basePrice
    val compPrice = complementaryProduct.basePrice

    val originalTotal = (if (isCurrentChecked) currentPrice else 0.0) + (if (isComplementaryChecked) compPrice else 0.0)
    val bothSelected = isCurrentChecked && isComplementaryChecked
    val discountedTotal = if (bothSelected) originalTotal * 0.9 else originalTotal // 10% Combo savings!
    val totalSavings = originalTotal - discountedTotal

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        // Section Header
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "PERFECT PAIRINGS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = AchaariDesign.primaryColor(),
                letterSpacing = 1.2.sp
            )
            Text(
                text = "Frequently Bought Together",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3E2723),
                fontFamily = FontFamily.Serif
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(1.dp, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
            border = BorderStroke(1.dp, Color(0xFFE5DDD3).copy(alpha = 0.6f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Interactive Pair Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Item 1: Current Product
                    Column(
                        modifier = Modifier.weight(0.42f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFCF9F2))
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (product.category == "Pickles" || product.category == "Vinegar") {
                                PickleJarDrawing(modifier = Modifier.fillMaxSize(), accentColor = AchaariDesign.primaryColor())
                            } else {
                                GheePotDrawing(modifier = Modifier.fillMaxSize())
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = isCurrentChecked,
                                onCheckedChange = { isCurrentChecked = it },
                                colors = CheckboxDefaults.colors(checkedColor = AchaariDesign.primaryColor()),
                                modifier = Modifier.scale(0.8f)
                            )
                            Text(
                                text = product.name.substringBefore(" ("),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF3E2723),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "₹${currentPrice.toInt()}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AchaariDesign.primaryColor()
                        )
                    }

                    // Plus icon
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Plus",
                        tint = Color.Gray,
                        modifier = Modifier
                            .weight(0.16f)
                            .size(20.dp)
                    )

                    // Item 2: Complementary Product
                    Column(
                        modifier = Modifier.weight(0.42f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFCF9F2))
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (complementaryProduct.category == "Pickles" || complementaryProduct.category == "Vinegar") {
                                PickleJarDrawing(modifier = Modifier.fillMaxSize(), accentColor = Color(0xFFFFB300))
                            } else {
                                GheePotDrawing(modifier = Modifier.fillMaxSize())
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = isComplementaryChecked,
                                onCheckedChange = { isComplementaryChecked = it },
                                colors = CheckboxDefaults.colors(checkedColor = AchaariDesign.primaryColor()),
                                modifier = Modifier.scale(0.8f)
                            )
                            Text(
                                text = complementaryProduct.name.substringBefore(" ("),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF3E2723),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "₹${compPrice.toInt()}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AchaariDesign.primaryColor()
                        )
                    }
                }

                // Divider line
                Divider(color = Color(0xFFE5DDD3).copy(alpha = 0.5f), thickness = 1.dp)

                // Combo Pricing & Buy Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.Center) {
                        Text(
                            text = "Total Price:",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "₹${discountedTotal.toInt()}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF3E2723)
                            )
                            if (bothSelected) {
                                Text(
                                    text = "₹${originalTotal.toInt()}",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    textDecoration = TextDecoration.LineThrough
                                )
                            }
                        }
                        if (bothSelected) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFE8F5E9))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Combo Saved ₹${totalSavings.toInt()} (10% Off)",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF4A7C59)
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            coroutineScope.launch {
                                if (isCurrentChecked) {
                                    viewModel.addToCart(product, 1, product.weightOptions.first())
                                }
                                if (isComplementaryChecked) {
                                    viewModel.addToCart(complementaryProduct, 1, complementaryProduct.weightOptions.first())
                                }
                                showBundleAddedToast = true
                                delay(2000)
                                showBundleAddedToast = false
                            }
                        },
                        enabled = isCurrentChecked || isComplementaryChecked,
                        colors = ButtonDefaults.buttonColors(containerColor = AchaariDesign.primaryColor()),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Text(
                            text = if (showBundleAddedToast) "Added Pair!" else "Add Pair to Cart",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

// --- SIMILAR PRODUCTS SECTION ---
@Composable
fun AchaariSimilarProductsSection(
    product: Product,
    viewModel: AchaariViewModel,
    onProductClick: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val favorites by viewModel.favorites.collectAsState()
    val similarProducts = remember(product.id) {
        ProductCatalog.products.filter { it.category == product.category && it.id != product.id }
    }

    if (similarProducts.isEmpty()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "EXPLORE SIMILAR",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = AchaariDesign.primaryColor(),
                letterSpacing = 1.2.sp
            )
            Text(
                text = "Similar Products",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3E2723),
                fontFamily = FontFamily.Serif
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(similarProducts) { prod ->
                val isFav = favorites.any { it.id == prod.id }
                Box(modifier = Modifier.width(180.dp)) {
                    ProductCard(
                        product = prod,
                        isFavorite = isFav,
                        onProductClick = { onProductClick(prod) },
                        onFavoriteToggle = { viewModel.toggleFavorite(prod) },
                        onAddToCartDirect = { viewModel.addToCart(prod, 1, prod.weightOptions.first()) }
                    )
                }
            }
        }
    }
}

// --- RECENTLY VIEWED SECTION ---
@Composable
fun AchaariRecentlyViewedSection(
    currentProduct: Product,
    viewModel: AchaariViewModel,
    onProductClick: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val favorites by viewModel.favorites.collectAsState()
    val recentlyViewedRaw by viewModel.recentlyViewed.collectAsState()
    
    // Filter out current product
    val listToShow = remember(recentlyViewedRaw, currentProduct.id) {
        recentlyViewedRaw.filter { it.id != currentProduct.id }
    }

    if (listToShow.isEmpty()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "YOUR STAPLES",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = AchaariDesign.primaryColor(),
                letterSpacing = 1.2.sp
            )
            Text(
                text = "Recently Viewed",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3E2723),
                fontFamily = FontFamily.Serif
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(listToShow) { prod ->
                val isFav = favorites.any { it.id == prod.id }
                Box(modifier = Modifier.width(260.dp)) {
                    HorizontalProductCard(
                        product = prod,
                        isFavorite = isFav,
                        onProductClick = { onProductClick(prod) },
                        onFavoriteToggle = { viewModel.toggleFavorite(prod) },
                        onAddToCartDirect = { viewModel.addToCart(prod, 1, prod.weightOptions.first()) }
                    )
                }
            }
        }
    }
}

// --- CUSTOMERS ALSO BOUGHT SECTION ---
@Composable
fun AchaariCustomersAlsoBoughtSection(
    product: Product,
    viewModel: AchaariViewModel,
    onProductClick: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val favorites by viewModel.favorites.collectAsState()
    val customersAlsoBought = remember(product.id) {
        ProductCatalog.products.filter { it.category != product.category && it.id != product.id }.shuffled().take(4)
    }

    if (customersAlsoBought.isEmpty()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "DISCOVER POPULAR",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = AchaariDesign.primaryColor(),
                letterSpacing = 1.2.sp
            )
            Text(
                text = "Customers Also Bought",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3E2723),
                fontFamily = FontFamily.Serif
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(customersAlsoBought) { prod ->
                val isFav = favorites.any { it.id == prod.id }
                Box(modifier = Modifier.width(180.dp)) {
                    ProductCard(
                        product = prod,
                        isFavorite = isFav,
                        onProductClick = { onProductClick(prod) },
                        onFavoriteToggle = { viewModel.toggleFavorite(prod) },
                        onAddToCartDirect = { viewModel.addToCart(prod, 1, prod.weightOptions.first()) }
                    )
                }
            }
        }
    }
}

// --- RECOMMENDATIONS MASTER CONTAINER ---
@Composable
fun AchaariRecommendationsContainer(
    product: Product,
    viewModel: AchaariViewModel,
    onProductClick: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AchaariFrequentlyBoughtTogetherSection(
            product = product,
            viewModel = viewModel,
            modifier = Modifier.fillMaxWidth()
        )

        Divider(color = Color(0xFFE5DDD3).copy(alpha = 0.5f), thickness = 1.dp)

        AchaariSimilarProductsSection(
            product = product,
            viewModel = viewModel,
            onProductClick = onProductClick,
            modifier = Modifier.fillMaxWidth()
        )

        Divider(color = Color(0xFFE5DDD3).copy(alpha = 0.5f), thickness = 1.dp)

        AchaariRecentlyViewedSection(
            currentProduct = product,
            viewModel = viewModel,
            onProductClick = onProductClick,
            modifier = Modifier.fillMaxWidth()
        )

        Divider(color = Color(0xFFE5DDD3).copy(alpha = 0.5f), thickness = 1.dp)

        AchaariCustomersAlsoBoughtSection(
            product = product,
            viewModel = viewModel,
            onProductClick = onProductClick,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// --- REUSABLE DELIVERY AVAILABILITY SECTION ---
@Composable
fun AchaariDeliveryAvailabilitySection(
    product: Product,
    viewModel: AchaariViewModel,
    modifier: Modifier = Modifier
) {
    val pincode by viewModel.pincode.collectAsState()
    val deliveryInfo by viewModel.deliveryInfo.collectAsState()
    val isChecking by viewModel.isCheckingDelivery.collectAsState()
    val error by viewModel.deliveryError.collectAsState()

    var inputPincode by remember { mutableStateOf(pincode) }

    LaunchedEffect(pincode) {
        inputPincode = pincode
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(AchaariElevation.Level1, AchaariShapes.Medium)
            .border(1.dp, AchaariDesign.border().copy(alpha = 0.5f), AchaariShapes.Medium),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
        shape = AchaariShapes.Medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Delivery Location",
                    tint = AchaariDesign.primaryColor(),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Delivery Availability",
                    style = AchaariTypography.componentHeading,
                    color = Color(0xFF3E2723),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (deliveryInfo == null) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Enter PIN Code to check delivery dates & charges",
                        style = AchaariTypography.metadata,
                        color = Color.Gray
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = inputPincode,
                            onValueChange = { newValue: String ->
                                if (newValue.length <= 6 && newValue.all { it.isDigit() }) {
                                    inputPincode = newValue
                                }
                            },
                            placeholder = { Text("e.g. 400001", color = Color.LightGray, fontSize = 13.sp) },
                            singleLine = true,
                            textStyle = AchaariTypography.bodyPrimary.copy(fontSize = 14.sp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("pincode_input_field"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AchaariDesign.primaryColor(),
                                unfocusedBorderColor = Color.LightGray,
                                cursorColor = AchaariDesign.primaryColor()
                            ),
                            trailingIcon = {
                                if (inputPincode.isNotEmpty()) {
                                    IconButton(onClick = { inputPincode = "" }) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear",
                                            tint = Color.Gray,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )

                        Button(
                            onClick = {
                                viewModel.checkDeliveryAvailability(inputPincode)
                            },
                            enabled = inputPincode.length == 6 && !isChecking,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AchaariDesign.primaryColor(),
                                disabledContainerColor = Color.LightGray
                            ),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("pincode_check_button"),
                            contentPadding = PaddingValues(horizontal = 16.dp)
                        ) {
                            if (isChecking) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = "CHECK",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    if (error != null) {
                        Text(
                            text = error ?: "",
                            color = Color(0xFFE53935),
                            style = AchaariTypography.metadata,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(start = 2.dp)
                        )
                    }
                }
            } else {
                val info = deliveryInfo!!
                val sdf = SimpleDateFormat("EEE, MMM d", java.util.Locale.getDefault())
                val calendar = java.util.Calendar.getInstance()
                calendar.add(java.util.Calendar.DAY_OF_YEAR, info.estimatedDays)
                val deliveryDateStr = sdf.format(calendar.time)

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF5EFEB).copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (info.isAvailable) Color(0xFF4A7C59) else Color(0xFFE53935))
                            )
                            Text(
                                text = "PIN: ${info.pincode}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF3E2723)
                            )
                        }

                        Text(
                            text = "Change PIN",
                            style = AchaariTypography.metadata.copy(
                                color = AchaariDesign.primaryColor(),
                                fontWeight = FontWeight.Bold,
                                textDecoration = TextDecoration.Underline
                            ),
                            modifier = Modifier
                                .clickable { viewModel.clearDeliveryInfo() }
                                .testTag("change_pincode_button")
                        )
                    }

                    if (!info.isAvailable) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Unavailable",
                                tint = Color(0xFFE53935),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = info.message ?: "Delivery not available to this PIN code.",
                                fontSize = 12.sp,
                                color = Color(0xFFE53935),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    } else {
                        // 1. Delivery Estimate
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Check",
                                tint = Color(0xFF4A7C59),
                                modifier = Modifier.size(16.dp)
                            )
                            Column {
                                Text(
                                    text = "Delivered by $deliveryDateStr (${info.estimatedDays} days)",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32)
                                )
                                Text(
                                    text = info.message ?: "Standard Home Delivery",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        // 2. Cash on Delivery Status
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (info.codAvailable) Icons.Default.CheckCircle else Icons.Default.Info,
                                contentDescription = "COD Status",
                                tint = if (info.codAvailable) Color(0xFF4A7C59) else Color(0xFFFFB300),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (info.codAvailable) "Cash on Delivery (COD) Available" else "Prepaid Payment Only (COD not available)",
                                fontSize = 12.sp,
                                color = if (info.codAvailable) Color(0xFF3E2723) else Color(0xFF795548),
                                fontWeight = FontWeight.Medium
                            )
                        }

                        // 3. Shipping Charges & Free Shipping Eligibility
                        val subtotal = product.basePrice
                        val remainingForFree = info.freeShippingThreshold - subtotal
                        val isFree = subtotal >= info.freeShippingThreshold

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Shipping info",
                                tint = AchaariDesign.secondaryColor(),
                                modifier = Modifier.size(16.dp)
                            )
                            Column {
                                Text(
                                    text = if (isFree) "Shipping Charge: FREE" else "Shipping Charge: ₹${info.shippingCharge.toInt()}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF3E2723),
                                    fontWeight = FontWeight.Bold
                                )
                                if (isFree) {
                                    Text(
                                        text = "Congratulations! Eligible for FREE Shipping.",
                                        fontSize = 11.sp,
                                        color = Color(0xFF4A7C59),
                                        fontWeight = FontWeight.Medium
                                    )
                                } else {
                                    Text(
                                        text = "Add ₹${remainingForFree.toInt()} more worth of products for FREE Shipping! (Orders above ₹${info.freeShippingThreshold.toInt()})",
                                        fontSize = 11.sp,
                                        color = AchaariDesign.secondaryColor(),
                                        fontWeight = FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}



