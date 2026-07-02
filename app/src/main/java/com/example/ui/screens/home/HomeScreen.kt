package com.example.ui.screens.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Product
import com.example.data.ProductCatalog
import com.example.ui.AchaariViewModel
import com.example.ui.components.*
import kotlinx.coroutines.launch
import android.widget.Toast
import androidx.compose.ui.text.style.TextDecoration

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

    val context = LocalContext.current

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
                                        Toast.makeText(context, "Voice input: '$voiceTerm'", Toast.LENGTH_SHORT).show()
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
                                Toast.makeText(context, "${product.name} added to cart!", Toast.LENGTH_SHORT).show()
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
    val context = LocalContext.current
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
                    Toast.makeText(context, "Welcome to Monsoon Pickle Fest! Coupon ACHAARI10 copied.", Toast.LENGTH_LONG).show()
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
                    Toast.makeText(context, "Pure Handcrafted Vedic Bilona Ghee. Free Delivery activated!", Toast.LENGTH_LONG).show()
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
                    Toast.makeText(context, "Traditional Royal Banarasi Stuffed Chilli selected!", Toast.LENGTH_LONG).show()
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

    val context = LocalContext.current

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
                            Toast.makeText(context, "${product.name} added to cart!", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ComboPacksSection(viewModel: AchaariViewModel) {
    val context = LocalContext.current
    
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
                                        textDecoration = TextDecoration.LineThrough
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
                                    Toast.makeText(context, "Added entire combo to cart!", Toast.LENGTH_SHORT).show()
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

    val context = LocalContext.current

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
                            Toast.makeText(context, "${product.name} added to cart!", Toast.LENGTH_SHORT).show()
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
    val context = LocalContext.current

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
                                Toast.makeText(context, "Welcome to the family!", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            Toast.makeText(context, "Please enter a valid email", Toast.LENGTH_SHORT).show()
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
                                textDecoration = TextDecoration.LineThrough,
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
