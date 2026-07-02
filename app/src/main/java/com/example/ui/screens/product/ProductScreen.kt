package com.example.ui.screens.product

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Star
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.CustomerReview
import com.example.data.Product
import com.example.data.ProductCatalog
import com.example.ui.AchaariViewModel
import com.example.ui.components.*
import com.example.ui.screens.ProductCard
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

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

data class TrustItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class)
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
                    // Brand Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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

                    // Product Name
                    Text(
                        text = product.name,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF3E2723),
                        fontFamily = FontFamily.Serif,
                        lineHeight = 28.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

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

                    // Rating / Stock
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
                            Text(text = "•", fontSize = 12.sp, color = Color.LightGray)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${product.reviewsCount} Reviews",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Gray
                            )
                        }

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

                    // Pricing Card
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

                    val context = LocalContext.current
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
                            Text(text = "Share", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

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

                    Text(text = "About this item", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = product.description, fontSize = 13.sp, color = Color.DarkGray, lineHeight = 20.sp)

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Authentic Ingredients", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723))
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
                    Text(text = "Choose Size / Quantity", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723))
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        product.weightOptions.forEach { weight ->
                            val isSelected = selectedWeight == weight
                            val bgAnimate by animateColorAsState(targetValue = if (isSelected) Color(0xFFBD4B2A) else Color.White, label = "bg")
                            val borderAnimate by animateColorAsState(targetValue = if (isSelected) Color(0xFFBD4B2A) else Color(0xFFE5DDD3), label = "border")
                            val titleColorAnimate by animateColorAsState(targetValue = if (isSelected) Color.White else Color(0xFF3E2723), label = "title")
                            val priceColorAnimate by animateColorAsState(targetValue = if (isSelected) Color(0xFFFFD54F) else Color(0xFFBD4B2A), label = "price")
                            val scaleAnimate by animateFloatAsState(
                                targetValue = if (isSelected) 1.05f else 1.0f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                                label = "scale"
                            )
                            val stockStatus = getStockStatusForWeight(weight, product.id)
                            val stockColorAnimate by animateColorAsState(targetValue = if (isSelected) Color.White.copy(alpha = 0.85f) else stockStatus.second, label = "stockColor")

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .graphicsLayer(scaleX = scaleAnimate, scaleY = scaleAnimate)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bgAnimate)
                                    .border(width = 1.5.dp, color = borderAnimate, shape = RoundedCornerShape(12.dp))
                                    .clickable { selectedWeight = weight }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    SizeJarIcon(
                                        sizeMultiplier = getWeightVisualMultiplier(weight),
                                        tint = titleColorAnimate,
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    )
                                    Text(text = weight, fontSize = 12.sp, fontWeight = FontWeight.Black, color = titleColorAnimate)
                                    val optIdx = product.weightOptions.indexOf(weight)
                                    val multi = product.priceMultipliers.getOrNull(optIdx) ?: 1.0
                                    Text(text = "₹${(product.basePrice * multi).toInt()}", fontSize = 11.sp, color = priceColorAnimate, fontWeight = FontWeight.Bold)
                                    Text(text = stockStatus.first, fontSize = 8.sp, fontWeight = FontWeight.Black, color = stockColorAnimate, letterSpacing = 0.2.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    product.highlights.forEach { highlight ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Promise", tint = Color(0xFF4A7C59), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = highlight, fontSize = 12.sp, color = Color.DarkGray, fontWeight = FontWeight.Medium)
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
                        onProductClick = { newProduct -> viewModel.selectProduct(newProduct) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Bottom purchase panel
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(text = "Total Price:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                    AnimatedContent(
                                        targetState = totalPrice.toInt(),
                                        transitionSpec = {
                                            slideInVertically { h -> h } + fadeIn() togetherWith slideOutVertically { h -> -h } + fadeOut()
                                        },
                                        label = "totalPriceTicker"
                                    ) { targetPrice ->
                                        Text(text = "₹$targetPrice", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color(0xFFBD4B2A))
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
                                        Text(text = "SAVED ₹$savedAmount", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                    }
                                }
                            }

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
                                            slideInVertically { h -> h } + fadeIn() togetherWith slideOutVertically { h -> -h } + fadeOut()
                                        } else {
                                            slideInVertically { h -> -h } + fadeIn() togetherWith slideOutVertically { h -> h } + fadeOut()
                                        }.using(SizeTransform(clip = false))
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
                                    Icon(imageVector = Icons.Default.Add, contentDescription = "Increase Quantity", tint = Color(0xFFBD4B2A), modifier = Modifier.size(14.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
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
                                    .border(BorderStroke(1.dp, if (isFav) Color(0xFFE57373) else Color(0xFFE5DDD3)), RoundedCornerShape(12.dp))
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

                            // Add to Cart
                            var isAddingToCart by remember { mutableStateOf(false) }
                            val addToCartScale by animateFloatAsState(targetValue = if (isAddingToCart) 0.95f else 1.0f, label = "addToCartScale")

                            Button(
                                onClick = {
                                    isAddingToCart = true
                                    viewModel.addToCart(product, quantity, selectedWeight)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF4A7C59)),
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
                                        onDismiss()
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                    if (isAddingToCart) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color(0xFF4A7C59), strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Adding...", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    } else {
                                        Icon(imageVector = Icons.Default.AddShoppingCart, contentDescription = "Add to Cart", modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Add to Cart", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // Buy Now
                            var isBuyingNow by remember { mutableStateOf(false) }
                            val buyNowScale by animateFloatAsState(targetValue = if (isBuyingNow) 0.95f else 1.0f, label = "buyNowScale")

                            Button(
                                onClick = {
                                    isBuyingNow = true
                                    viewModel.addToCart(product, quantity, selectedWeight)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD4B2A), contentColor = Color.White),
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
                                        onBuyNowClick()
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                    Icon(imageVector = Icons.Default.FlashOn, contentDescription = "Buy Now", modifier = Modifier.size(18.dp))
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
            .background(Brush.verticalGradient(colors = listOf(Color(0xFFFCF9F2), Color(0xFFF5EFEB)))),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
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
                            Box(modifier = Modifier.size(160.dp), contentAlignment = Alignment.Center) {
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
                            IngredientsCloseupDrawing(modifier = Modifier.size(160.dp), category = product.category)
                        }
                        AchaariGallerySlideType.SUN_CURED_STORY -> {
                            SunCuredStoryDrawing(modifier = Modifier.size(170.dp))
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x8D1E100C))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(imageVector = Icons.Default.ZoomIn, contentDescription = "Tap to zoom", tint = Color.White, modifier = Modifier.size(12.dp))
                    Text(text = "TAP TO ZOOM", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                }
            }
        }

        Row(
            modifier = Modifier.padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            slides.forEachIndexed { index, _ ->
                val isSelected = index == pagerState.currentPage
                val width by animateDpAsState(targetValue = if (isSelected) 14.dp else 6.dp, animationSpec = spring(stiffness = Spring.StiffnessMedium), label = "dotWidth")
                val alpha by animateFloatAsState(targetValue = if (isSelected) 1.0f else 0.4f, animationSpec = tween(150), label = "dotAlpha")
                Box(
                    modifier = Modifier
                        .size(width = width, height = 6.dp)
                        .clip(CircleShape)
                        .background(color = Color(0xFFBD4B2A).copy(alpha = alpha))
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
    Canvas(modifier = modifier.size((22 * sizeMultiplier).dp)) {
        val w = size.width
        val h = size.height
        val jarPath = Path().apply {
            moveTo(w * 0.25f, h * 0.12f)
            lineTo(w * 0.75f, h * 0.12f)
            lineTo(w * 0.75f, h * 0.24f)
            lineTo(w * 0.25f, h * 0.24f)
            close()
            moveTo(w * 0.32f, h * 0.24f)
            lineTo(w * 0.68f, h * 0.24f)
            lineTo(w * 0.82f, h * 0.45f)
            lineTo(w * 0.82f, h * 0.88f)
            quadraticTo(w * 0.82f, h * 0.95f, w * 0.72f, h * 0.95f)
            lineTo(w * 0.28f, h * 0.95f)
            quadraticTo(w * 0.18f, h * 0.95f, w * 0.18f, h * 0.88f)
            lineTo(w * 0.18f, h * 0.45f)
            close()
        }
        drawPath(path = jarPath, color = tint, style = Stroke(width = 1.5.dp.toPx()))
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
            if (productId == "p_mango") Pair("Only 3 Left", Color(0xFFC62828)) else Pair("Only 8 Left", Color(0xFFE65100))
        }
        weight.contains("450") || weight.contains("500") -> Pair("Low Stock", Color(0xFFE65100))
        else -> Pair("In Stock", Color(0xFF2E7D32))
    }
}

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

        Box(modifier = Modifier.fillMaxSize().background(Color(0xFC110907))) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(24.dp)
                    .size(44.dp)
                    .background(Color.White.copy(alpha = 0.15f), CircleShape)
            ) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Close Preview", tint = Color.White)
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 32.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.4f))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(text = "${pagerState.currentPage + 1} / ${slides.size}", color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.75f).align(Alignment.Center)
            ) { page ->
                val slide = slides[page]
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    ZoomableContainer(modifier = Modifier.weight(1f).fillMaxWidth().padding(20.dp)) {
                        when (slide.type) {
                            AchaariGallerySlideType.MAIN_JAR -> {
                                Box(modifier = Modifier.size(240.dp), contentAlignment = Alignment.Center) {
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
                                IngredientsCloseupDrawing(modifier = Modifier.size(240.dp), category = product.category)
                            }
                            AchaariGallerySlideType.SUN_CURED_STORY -> {
                                SunCuredStoryDrawing(modifier = Modifier.size(250.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = slide.title, color = Color.White, fontSize = 18.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = slide.subtitle, color = Color(0xFFFFE0B2), fontSize = 12.sp, lineHeight = 16.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 16.dp))
                }
            }

            Row(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 40.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                slides.forEachIndexed { index, _ ->
                    val isSelected = index == pagerState.currentPage
                    val width by animateDpAsState(targetValue = if (isSelected) 24.dp else 8.dp, animationSpec = spring(stiffness = Spring.StiffnessMedium), label = "dotWidth")
                    val color by animateColorAsState(targetValue = if (isSelected) Color(0xFFFFD54F) else Color.White.copy(alpha = 0.3f), animationSpec = tween(150), label = "dotColor")
                    Box(modifier = Modifier.size(width = width, height = 8.dp).clip(CircleShape).background(color))
                }
            }
        }
    }
}

@Composable
fun ZoomableContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Transparent)
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(1f, 4f)
                    offset = if (scale == 1f) Offset.Zero else Offset(x = offset.x + pan.x * scale, y = offset.y + pan.y * scale)
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = {
                    if (scale > 1f) {
                        scale = 1f
                        offset = Offset.Zero
                    } else {
                        scale = 2.5f
                    }
                })
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(scaleX = scale, scaleY = scale, translationX = offset.x, translationY = offset.y),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

@Composable
fun IngredientsCloseupDrawing(
    modifier: Modifier = Modifier,
    category: String = "Pickles"
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val minDim = w.coerceAtMost(h)
        val center = Offset(w / 2f, h / 2f)

        drawCircle(color = Color(0xFFEFE6DD), radius = minDim * 0.44f, center = center)
        drawCircle(color = Color(0xFFD7CCC8), radius = minDim * 0.44f, center = center, style = Stroke(width = minDim * 0.03f))

        val p = Path().apply {
            moveTo(center.x - minDim * 0.4f, center.y)
            lineTo(center.x + minDim * 0.4f, center.y)
            moveTo(center.x, center.y - minDim * 0.4f)
            lineTo(center.x, center.y + minDim * 0.4f)
        }
        drawPath(path = p, color = Color(0xFFBCAAA4).copy(alpha = 0.5f), style = Stroke(width = 2f))

        // Mustard Seeds (top left)
        val topLeftCenter = Offset(center.x - minDim * 0.18f, center.y - minDim * 0.18f)
        drawCircle(color = Color(0xFF3E2723).copy(alpha = 0.15f), radius = minDim * 0.14f, center = topLeftCenter)
        val seedOffsets = listOf(
            Offset(-15f, -10f), Offset(10f, 15f), Offset(-5f, 20f), Offset(20f, -15f),
            Offset(-20f, -25f), Offset(5f, -5f), Offset(-25f, 5f), Offset(25f, 15f),
            Offset(0f, -20f), Offset(-10f, 10f), Offset(15f, -10f), Offset(-12f, -15f)
        )
        seedOffsets.forEach { offset ->
            drawCircle(color = Color(0xFF1E100C), radius = minDim * 0.015f, center = topLeftCenter + (offset * (minDim / 200f)))
        }

        // Fennel/Cumin (top right)
        val topRightCenter = Offset(center.x + minDim * 0.18f, center.y - minDim * 0.18f)
        drawCircle(color = Color(0xFFD4E157).copy(alpha = 0.25f), radius = minDim * 0.14f, center = topRightCenter)
        for (i in 0 until 12) {
            val angle = i * 30f
            val rad = Math.toRadians(angle.toDouble())
            val px = topRightCenter.x + (Math.cos(rad) * minDim * 0.08f).toFloat()
            val py = topRightCenter.y + (Math.sin(rad) * minDim * 0.08f).toFloat()
            drawOval(
                color = Color(0xFF827717),
                topLeft = Offset(px - minDim * 0.01f, py - minDim * 0.02f),
                size = Size(minDim * 0.02f, minDim * 0.04f)
            )
        }

        // Whole Red Chillies or Golden Ghee (bottom left)
        val bottomLeftCenter = Offset(center.x - minDim * 0.18f, center.y + minDim * 0.18f)
        if (category == "Ghee") {
            drawCircle(color = Color(0xFFFFD54F), radius = minDim * 0.14f, center = bottomLeftCenter)
            drawCircle(color = Color(0xFFF57F17), radius = minDim * 0.14f, center = bottomLeftCenter, style = Stroke(width = 2f))
        } else {
            drawCircle(color = Color(0xFFFFEBEE), radius = minDim * 0.14f, center = bottomLeftCenter)
            val chilliPath = Path().apply {
                moveTo(bottomLeftCenter.x - minDim * 0.1f, bottomLeftCenter.y + minDim * 0.08f)
                quadraticTo(bottomLeftCenter.x + minDim * 0.08f, bottomLeftCenter.y - minDim * 0.08f, bottomLeftCenter.x + minDim * 0.1f, bottomLeftCenter.y - minDim * 0.1f)
                quadraticTo(bottomLeftCenter.x - minDim * 0.02f, bottomLeftCenter.y + minDim * 0.02f, bottomLeftCenter.x - minDim * 0.1f, bottomLeftCenter.y + minDim * 0.08f)
            }
            drawPath(path = chilliPath, color = Color(0xFFC62828))
            drawLine(
                color = Color(0xFF2E7D32),
                start = Offset(bottomLeftCenter.x + minDim * 0.09f, bottomLeftCenter.y - minDim * 0.09f),
                end = Offset(bottomLeftCenter.x + minDim * 0.14f, bottomLeftCenter.y - minDim * 0.14f),
                strokeWidth = minDim * 0.015f
            )
        }

        // Fenugreek Seeds / Rock Salt (bottom right)
        val bottomRightCenter = Offset(center.x + minDim * 0.18f, center.y + minDim * 0.18f)
        drawCircle(color = Color(0xFFFFECB3).copy(alpha = 0.4f), radius = minDim * 0.14f, center = bottomRightCenter)
        for (i in 0..8) {
            val offset = Offset(((i % 3) - 1) * 22f, ((i / 3) - 1) * 22f)
            drawRoundRect(
                color = Color(0xFFFF8F00),
                topLeft = bottomRightCenter + (offset * (minDim / 200f)) - Offset(minDim * 0.015f, minDim * 0.015f),
                size = Size(minDim * 0.03f, minDim * 0.03f),
                cornerRadius = CornerRadius(minDim * 0.005f)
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

        val sunCenter = Offset(w * 0.75f, h * 0.28f)
        drawCircle(color = Color(0xFFFFF9C4).copy(alpha = 0.5f), radius = minDim * 0.35f, center = sunCenter)
        drawCircle(color = Color(0xFFFFE082).copy(alpha = 0.8f), radius = minDim * 0.22f, center = sunCenter)
        drawCircle(color = Color(0xFFFFCA28), radius = minDim * 0.14f, center = sunCenter)

        for (i in 0 until 8) {
            val angle = i * 45f
            val rad = Math.toRadians(angle.toDouble())
            val startX = sunCenter.x + (Math.cos(rad) * minDim * 0.18f).toFloat()
            val startY = sunCenter.y + (Math.sin(rad) * minDim * 0.18f).toFloat()
            val endX = sunCenter.x + (Math.cos(rad) * minDim * 0.38f).toFloat()
            val endY = sunCenter.y + (Math.sin(rad) * minDim * 0.38f).toFloat()
            drawLine(
                color = Color(0xFFFFD54F).copy(alpha = 0.6f),
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = minDim * 0.015f
            )
        }

        val shelfPath = Path().apply {
            moveTo(w * 0.1f, h * 0.85f)
            lineTo(w * 0.9f, h * 0.85f)
            lineTo(w * 0.85f, h * 0.94f)
            lineTo(w * 0.15f, h * 0.94f)
            close()
        }
        drawPath(path = shelfPath, color = Color(0xFFD7CCC8))
        drawPath(path = shelfPath, color = Color(0xFF8D6E63), style = Stroke(width = minDim * 0.015f))

        val jarLeft = w * 0.28f
        val jarTop = h * 0.44f
        val jarW = minDim * 0.28f
        val jarH = minDim * 0.40f

        drawRoundRect(color = Color(0x228D6E63), topLeft = Offset(jarLeft, jarTop), size = Size(jarW, jarH), cornerRadius = CornerRadius(jarW * 0.15f))
        drawRoundRect(
            color = Color(0xFFBD4B2A),
            topLeft = Offset(jarLeft, jarTop),
            size = Size(jarW, jarH),
            cornerRadius = CornerRadius(jarW * 0.15f),
            style = Stroke(width = minDim * 0.02f)
        )
        drawRoundRect(
            color = Color(0xFF3E2723),
            topLeft = Offset(jarLeft + jarW * 0.15f, jarTop - jarH * 0.15f),
            size = Size(jarW * 0.70f, jarH * 0.15f),
            cornerRadius = CornerRadius(jarW * 0.05f)
        )

        val wavePath = Path().apply {
            moveTo(jarLeft + jarW * 0.3f, jarTop - jarH * 0.2f)
            quadraticTo(jarLeft + jarW * 0.2f, jarTop - jarH * 0.32f, jarLeft + jarW * 0.32f, jarTop - jarH * 0.44f)
            moveTo(jarLeft + jarW * 0.7f, jarTop - jarH * 0.2f)
            quadraticTo(jarLeft + jarW * 0.6f, jarTop - jarH * 0.32f, jarLeft + jarW * 0.72f, jarTop - jarH * 0.44f)
        }
        drawPath(path = wavePath, color = Color(0xFFFFB74D).copy(alpha = 0.8f), style = Stroke(width = minDim * 0.015f))
    }
}

@Composable
fun AchaariTrustSection(
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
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
            TrustItem("Traditional Recipe", "Centuries-old grandmother secrets.", Icons.Default.Home, Color(0xFF5D4037)),
            TrustItem("Premium Ingredients", "Sourced directly from native crops.", Icons.Default.Star, Color(0xFFFFB300)),
            TrustItem("Secure Packaging", "Hermetically sealed glass jars.", Icons.Default.Lock, Color(0xFF4A7C59)),
            TrustItem("Fast Shipping", "Dispatched in 24 hours with tracking.", Icons.Default.ArrowForward, Color(0xFFE65100)),
            TrustItem("Return Policy", "Love the taste or easy refund.", Icons.Default.Refresh, Color(0xFF00796B))
        )

        trustItems.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { item ->
                    Card(
                        modifier = Modifier.weight(1f).shadow(1.dp, RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFE5DDD3).copy(alpha = 0.5f))
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(item.color.copy(alpha = 0.08f))
                                    .border(BorderStroke(1.dp, item.color.copy(alpha = 0.2f)), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = item.icon, contentDescription = item.title, tint = item.color, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(text = item.title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723))
                                Spacer(modifier = Modifier.height(1.dp))
                                Text(text = item.description, fontSize = 9.sp, color = Color.Gray, lineHeight = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
                if (pair.size < 2) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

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
            .shadow(1.dp, RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFE5DDD3).copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(imageVector = Icons.Default.LocationOn, contentDescription = "Delivery Location", tint = Color(0xFFBD4B2A), modifier = Modifier.size(20.dp))
                Text(text = "Delivery Availability", color = Color(0xFF3E2723), fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (deliveryInfo == null) {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "Enter PIN Code to check delivery dates & charges", fontSize = 11.sp, color = Color.Gray)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = inputPincode,
                            onValueChange = { newValue ->
                                if (newValue.length <= 6 && newValue.all { it.isDigit() }) inputPincode = newValue
                            },
                            placeholder = { Text("e.g. 400001", color = Color.LightGray, fontSize = 13.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).height(50.dp).testTag("pincode_input_field"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFBD4B2A),
                                unfocusedBorderColor = Color.LightGray,
                                cursorColor = Color(0xFFBD4B2A)
                            ),
                            trailingIcon = {
                                if (inputPincode.isNotEmpty()) {
                                    IconButton(onClick = { inputPincode = "" }) {
                                        Icon(imageVector = Icons.Default.Close, contentDescription = "Clear", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                    }
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )

                        Button(
                            onClick = { viewModel.checkDeliveryAvailability(inputPincode) },
                            enabled = inputPincode.length == 6 && !isChecking,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD4B2A), disabledContainerColor = Color.LightGray),
                            modifier = Modifier.height(50.dp).testTag("pincode_check_button"),
                            contentPadding = PaddingValues(horizontal = 16.dp)
                        ) {
                            if (isChecking) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Text(text = "CHECK", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }

                    error?.let {
                        Text(text = it, color = Color(0xFFE53935), fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 2.dp))
                    }
                }
            } else {
                val info = deliveryInfo!!
                val sdf = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
                val calendar = Calendar.getInstance()
                calendar.add(Calendar.DAY_OF_YEAR, info.estimatedDays)
                val deliveryDateStr = sdf.format(calendar.time)

                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF5EFEB).copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(if (info.isAvailable) Color(0xFF4A7C59) else Color(0xFFE53935)))
                            Text(text = "PIN: ${info.pincode}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723))
                        }

                        Text(
                            text = "Change PIN",
                            color = Color(0xFFBD4B2A),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier.clickable { viewModel.clearDeliveryInfo() }.testTag("change_pincode_button")
                        )
                    }

                    if (!info.isAvailable) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Default.Warning, contentDescription = "Unavailable", tint = Color(0xFFE53935), modifier = Modifier.size(16.dp))
                            Text(text = info.message ?: "Delivery not available to this PIN code.", fontSize = 12.sp, color = Color(0xFFE53935), fontWeight = FontWeight.Medium)
                        }
                    } else {
                        // 1. Delivery Estimate
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = "Check", tint = Color(0xFF4A7C59), modifier = Modifier.size(16.dp))
                            Column {
                                Text(text = "Delivered by $deliveryDateStr (${info.estimatedDays} days)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                Text(text = info.message ?: "Standard Home Delivery", fontSize = 11.sp, color = Color.Gray)
                            }
                        }

                        // 2. COD Status
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = if (info.codAvailable) Icons.Default.CheckCircle else Icons.Default.Info, contentDescription = "COD Status", tint = if (info.codAvailable) Color(0xFF4A7C59) else Color(0xFFFFB300), modifier = Modifier.size(16.dp))
                            Text(text = if (info.codAvailable) "Cash on Delivery (COD) Available" else "Prepaid Payment Only (COD not available)", fontSize = 12.sp, color = if (info.codAvailable) Color(0xFF3E2723) else Color(0xFF795548), fontWeight = FontWeight.Medium)
                        }

                        // 3. Shipping Charges & Free Shipping Eligibility
                        val subtotal = product.basePrice
                        val remainingForFree = info.freeShippingThreshold - subtotal
                        val isFree = subtotal >= info.freeShippingThreshold

                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Default.Info, contentDescription = "Shipping info", tint = Color(0xFFFFB300), modifier = Modifier.size(16.dp))
                            Column {
                                Text(text = if (isFree) "Shipping Charge: FREE" else "Shipping Charge: ₹${info.shippingCharge.toInt()}", fontSize = 12.sp, color = Color(0xFF3E2723), fontWeight = FontWeight.Bold)
                                if (isFree) {
                                    Text(text = "Congratulations! Eligible for FREE Shipping.", fontSize = 11.sp, color = Color(0xFF4A7C59), fontWeight = FontWeight.Medium)
                                } else {
                                    Text(text = "Add ₹${remainingForFree.toInt()} more worth of products for FREE Shipping! (Orders above ₹${info.freeShippingThreshold.toInt()})", fontSize = 11.sp, color = Color(0xFFBD4B2A), fontWeight = FontWeight.Normal)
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

    val sortedReviews = remember(reviews, sortOption) {
        when (sortOption) {
            "Highest Rated" -> reviews.sortedByDescending { it.rating }
            "Lowest Rated" -> reviews.sortedBy { it.rating }
            "Latest" -> reviews
            else -> reviews.sortedByDescending { it.helpfulCount }
        }
    }

    Column(modifier = modifier.fillMaxWidth().padding(vertical = 16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(text = "CUSTOMER REVIEWS", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFFBD4B2A), letterSpacing = 1.2.sp)
                Text(text = "What Our Family Says", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723), fontFamily = FontFamily.Serif)
            }

            Button(
                onClick = { showWriteReviewDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD4B2A)),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Write Review", tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Write Review", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (totalReviews == 0) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFCF9F2).copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFE5DDD3).copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(text = "🍯", fontSize = 36.sp)
                    Text(text = "No Reviews Yet", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723))
                    Text(text = "Be the first to share your experience! Your honest feedback helps others discover authentic tastes.", fontSize = 11.sp, color = Color.Gray, textAlign = TextAlign.Center, lineHeight = 15.sp, modifier = Modifier.padding(horizontal = 12.dp))
                    Button(onClick = { showWriteReviewDialog = true }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A7C59)), shape = RoundedCornerShape(20.dp)) {
                        Text(text = "Share Your Feedback", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFE5DDD3).copy(alpha = 0.5f))
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(0.4f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text(text = String.format("%.1f", averageRating), fontSize = 42.sp, fontWeight = FontWeight.Black, color = Color(0xFF3E2723), fontFamily = FontFamily.Serif)
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                            for (i in 1..5) {
                                val filled = i <= averageRating.toInt()
                                Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = if (filled) Color(0xFFFFB300) else Color(0xFFE5DDD3), modifier = Modifier.size(14.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Based on $displayReviewCount reviews", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                    }

                    Box(modifier = Modifier.width(1.dp).height(80.dp).background(Color(0xFFE5DDD3).copy(alpha = 0.5f)).padding(horizontal = 8.dp))
                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(0.6f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (star in 5 downTo 1) {
                            val count = reviews.count { it.rating == star }
                            val pct = if (totalReviews > 0) count.toFloat() / totalReviews else when (star) {
                                5 -> 0.85f; 4 -> 0.10f; 3 -> 0.03f; 2 -> 0.01f; else -> 0.01f
                            }

                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(text = "$star ★", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723), modifier = Modifier.width(22.dp))
                                LinearProgressIndicator(progress = { pct }, modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp)), color = Color(0xFFFFB300), trackColor = Color(0xFFFCF9F2), strokeCap = StrokeCap.Round)
                                Text(text = "${(pct * 100).toInt()}%", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Medium, modifier = Modifier.width(24.dp), textAlign = TextAlign.End)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Sort:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    val options = listOf("Most Relevant", "Latest", "Highest Rated", "Lowest Rated")
                    items(options) { opt ->
                        val isSelected = sortOption == opt
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) Color(0xFFBD4B2A) else Color(0xFFFCF9F2))
                                .border(BorderStroke(1.dp, if (isSelected) Color(0xFFBD4B2A) else Color(0xFFE5DDD3)), RoundedCornerShape(16.dp))
                                .clickable {
                                    if (sortOption != opt) {
                                        coroutineScope.launch {
                                            isSortingLoading = true
                                            sortOption = opt
                                            delay(500)
                                            isSortingLoading = false
                                        }
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(text = opt, fontSize = 10.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, color = if (isSelected) Color.White else Color(0xFF3E2723))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (isSortingLoading) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    repeat(2) {
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Color(0xFFE5DDD3).copy(alpha = 0.3f))) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFFCF9F2)))
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(modifier = Modifier.width(80.dp).height(10.dp).background(Color(0xFFFCF9F2)))
                                        Box(modifier = Modifier.width(40.dp).height(8.dp).background(Color(0xFFFCF9F2)))
                                    }
                                }
                                Box(modifier = Modifier.fillMaxWidth().height(12.dp).background(Color(0xFFFCF9F2)))
                            }
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    sortedReviews.forEach { review ->
                        AchaariReviewCard(review = review, onImageClick = { selectedImageUrlForPreview = it }, onHelpfulClick = { viewModel.toggleHelpful(product.id, review.id) })
                    }
                }
            }
        }
    }

    if (showWriteReviewDialog) {
        AchaariWriteReviewDialog(
            productId = product.id,
            isSubmitting = isSubmitting,
            onDismiss = { showWriteReviewDialog = false },
            onSubmit = { name, rating, title, text, mockImage ->
                viewModel.submitReview(productId = product.id, userName = name, rating = rating, title = title, reviewText = text, imageUrls = if (mockImage != null) listOf(mockImage) else emptyList())
                showWriteReviewDialog = false
            }
        )
    }

    if (selectedImageUrlForPreview != null) {
        Dialog(onDismissRequest = { selectedImageUrlForPreview = null }) {
            Card(modifier = Modifier.fillMaxWidth(0.95f).wrapContentHeight().shadow(12.dp, RoundedCornerShape(16.dp)), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.Black)) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(model = selectedImageUrlForPreview, contentDescription = "Customer Review Photo", modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(16.dp)), contentScale = ContentScale.Crop)
                    IconButton(
                        onClick = { selectedImageUrlForPreview = null },
                        modifier = Modifier.align(Alignment.TopEnd).padding(12.dp).size(32.dp).background(Color.Black.copy(alpha = 0.6f), CircleShape)
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close Preview", tint = Color.White, modifier = Modifier.size(16.dp))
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
        modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFE5DDD3).copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val initials = review.userName.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString("").uppercase()
                    Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFBD4B2A).copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                        Text(text = if (initials.isNotEmpty()) initials else "U", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBD4B2A))
                    }
                    
                    Column {
                        Text(text = review.userName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723))
                        if (review.verifiedPurchase) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Verified", tint = Color(0xFF4A7C59), modifier = Modifier.size(10.dp))
                                Text(text = "Verified Buyer", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4A7C59))
                            }
                        }
                    }
                }
                Text(text = review.date, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                    for (i in 1..5) {
                        val filled = i <= review.rating
                        Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = if (filled) Color(0xFFFFB300) else Color(0xFFE5DDD3), modifier = Modifier.size(12.dp))
                    }
                }
                Text(text = review.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            Text(text = review.reviewText, fontSize = 11.sp, color = Color.DarkGray, lineHeight = 15.sp)

            if (review.imageUrls.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    items(review.imageUrls) { url ->
                        Card(modifier = Modifier.size(56.dp).clickable { onImageClick(url) }, shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, Color(0xFFE5DDD3))) {
                            AsyncImage(model = url, contentDescription = "Review Photo", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (review.isHelpfulClicked) Color(0xFFBD4B2A).copy(alpha = 0.08f) else Color.Transparent)
                        .clickable(onClick = onHelpfulClick)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(imageVector = if (review.isHelpfulClicked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, contentDescription = "Helpful Button", tint = if (review.isHelpfulClicked) Color(0xFFBD4B2A) else Color.Gray, modifier = Modifier.size(13.dp))
                    Text(text = if (review.helpfulCount > 0) "Helpful (${review.helpfulCount})" else "Helpful", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (review.isHelpfulClicked) Color(0xFFBD4B2A) else Color.Gray)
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
    var selectedMockImage by remember { mutableStateOf<String?>(null) }

    val mockImages = listOf(
        "https://images.unsplash.com/photo-1596797038530-2c107229654b?auto=format&fit=crop&q=80&w=300",
        "https://images.unsplash.com/photo-1589135303604-b93b8c7a2849?auto=format&fit=crop&q=80&w=300",
        "https://images.unsplash.com/photo-1544816155-12df9643f363?auto=format&fit=crop&q=80&w=300"
    )

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(modifier = Modifier.fillMaxWidth(0.92f).padding(vertical = 16.dp).shadow(16.dp, RoundedCornerShape(24.dp)), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Share Your Experience", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723), fontFamily = FontFamily.Serif)
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "Your Rating", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray, letterSpacing = 0.5.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        for (i in 1..5) {
                            val active = i <= rating
                            Icon(imageVector = if (active) Icons.Filled.Star else Icons.Outlined.Star, contentDescription = "Rate $i stars", tint = if (active) Color(0xFFFFB300) else Color(0xFFE5DDD3), modifier = Modifier.size(36.dp).clickable { rating = i })
                        }
                    }
                    val ratingLabel = when (rating) {
                        1 -> "Disappointed"; 2 -> "Could be better"; 3 -> "Good & Authentic"; 4 -> "Delighted!"; else -> "Absolute Perfection!"
                    }
                    Text(text = ratingLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBD4B2A))
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "Your Name", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723))
                    OutlinedTextField(value = name, onValueChange = { name = it }, placeholder = { Text("e.g. Ramesh Kumar", fontSize = 12.sp) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFBD4B2A), unfocusedBorderColor = Color(0xFFE5DDD3), focusedContainerColor = Color(0xFFFFFDF9)), singleLine = true)
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "Review Title", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723))
                    OutlinedTextField(value = title, onValueChange = { title = it }, placeholder = { Text("e.g. Absolute nostalgic flavor!", fontSize = 12.sp) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFBD4B2A), unfocusedBorderColor = Color(0xFFE5DDD3), focusedContainerColor = Color(0xFFFFFDF9)), singleLine = true)
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "Detailed Review", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723))
                    OutlinedTextField(value = text, onValueChange = { text = it }, placeholder = { Text("Write your detailed experience here...", fontSize = 12.sp) }, modifier = Modifier.fillMaxWidth().height(100.dp), shape = RoundedCornerShape(10.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFBD4B2A), unfocusedBorderColor = Color(0xFFE5DDD3), focusedContainerColor = Color(0xFFFFFDF9)), maxLines = 5)
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "Add Review Photo (Optional)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723))
                    if (selectedMockImage == null) {
                        Button(onClick = { selectedMockImage = mockImages.random() }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFCF9F2)), border = BorderStroke(1.dp, Color(0xFFE5DDD3)), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.AddCircle, contentDescription = "Add Photo", tint = Color(0xFFBD4B2A), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "Simulate Adding Photo", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723))
                            }
                        }
                    } else {
                        Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFFFCF9F2)).border(BorderStroke(1.dp, Color(0xFFE5DDD3)), RoundedCornerShape(10.dp)).padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Card(modifier = Modifier.size(44.dp), shape = RoundedCornerShape(6.dp)) {
                                    AsyncImage(model = selectedMockImage, contentDescription = "Selected Photo", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                }
                                Text(text = "pickle_photo_attached.jpg", fontSize = 10.sp, color = Color.DarkGray, fontWeight = FontWeight.Medium)
                            }
                            IconButton(onClick = { selectedMockImage = null }, modifier = Modifier.size(24.dp)) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Remove", tint = Color.Red, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(20.dp), modifier = Modifier.weight(1f), border = BorderStroke(1.dp, Color(0xFFE5DDD3))) {
                        Text(text = "Cancel", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { if (text.isNotBlank()) onSubmit(name, rating, title, text, selectedMockImage) },
                        enabled = text.isNotBlank() && !isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD4B2A), disabledContainerColor = Color(0xFFE5DDD3)),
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
fun AchaariRecommendationsContainer(
    product: Product,
    viewModel: AchaariViewModel,
    onProductClick: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AchaariFrequentlyBoughtTogetherSection(product = product, viewModel = viewModel, modifier = Modifier.fillMaxWidth())
        Divider(color = Color(0xFFE5DDD3).copy(alpha = 0.5f), thickness = 1.dp)
        AchaariSimilarProductsSection(product = product, viewModel = viewModel, onProductClick = onProductClick, modifier = Modifier.fillMaxWidth())
        Divider(color = Color(0xFFE5DDD3).copy(alpha = 0.5f), thickness = 1.dp)
        AchaariRecentlyViewedSection(currentProduct = product, viewModel = viewModel, onProductClick = onProductClick, modifier = Modifier.fillMaxWidth())
        Divider(color = Color(0xFFE5DDD3).copy(alpha = 0.5f), thickness = 1.dp)
        AchaariCustomersAlsoBoughtSection(product = product, viewModel = viewModel, onProductClick = onProductClick, modifier = Modifier.fillMaxWidth())
    }
}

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
    val discountedTotal = if (bothSelected) originalTotal * 0.9 else originalTotal
    val totalSavings = originalTotal - discountedTotal

    Column(modifier = modifier.fillMaxWidth().padding(vertical = 16.dp)) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = "PERFECT PAIRINGS", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFFBD4B2A), letterSpacing = 1.2.sp)
            Text(text = "Frequently Bought Together", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723), fontFamily = FontFamily.Serif)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(16.dp)), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)), border = BorderStroke(1.dp, Color(0xFFE5DDD3).copy(alpha = 0.6f)), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(0.42f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFFCF9F2)).padding(8.dp), contentAlignment = Alignment.Center) {
                            if (product.category == "Pickles" || product.category == "Vinegar") {
                                PickleJarDrawing(modifier = Modifier.fillMaxSize(), accentColor = Color(0xFFBD4B2A))
                            } else {
                                GheePotDrawing(modifier = Modifier.fillMaxSize())
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = isCurrentChecked, onCheckedChange = { isCurrentChecked = it }, colors = CheckboxDefaults.colors(checkedColor = Color(0xFFBD4B2A)), modifier = Modifier.scale(0.8f))
                            Text(text = product.name.substringBefore(" ("), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(text = "₹${currentPrice.toInt()}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBD4B2A))
                    }

                    Icon(imageVector = Icons.Default.Add, contentDescription = "Plus", tint = Color.Gray, modifier = Modifier.weight(0.16f).size(20.dp))

                    Column(modifier = Modifier.weight(0.42f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFFCF9F2)).padding(8.dp), contentAlignment = Alignment.Center) {
                            if (complementaryProduct.category == "Pickles" || complementaryProduct.category == "Vinegar") {
                                PickleJarDrawing(modifier = Modifier.fillMaxSize(), accentColor = Color(0xFFFFB300))
                            } else {
                                GheePotDrawing(modifier = Modifier.fillMaxSize())
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = isComplementaryChecked, onCheckedChange = { isComplementaryChecked = it }, colors = CheckboxDefaults.colors(checkedColor = Color(0xFFBD4B2A)), modifier = Modifier.scale(0.8f))
                            Text(text = complementaryProduct.name.substringBefore(" ("), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(text = "₹${compPrice.toInt()}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBD4B2A))
                    }
                }

                Divider(color = Color(0xFFE5DDD3).copy(alpha = 0.5f), thickness = 1.dp)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(verticalArrangement = Arrangement.Center) {
                        Text(text = "Total Price:", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "₹${discountedTotal.toInt()}", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF3E2723))
                            if (bothSelected) {
                                Text(text = "₹${originalTotal.toInt()}", fontSize = 11.sp, color = Color.Gray, textDecoration = TextDecoration.LineThrough)
                            }
                        }
                        if (bothSelected) {
                            Box(modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFFE8F5E9)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                                Text(text = "Combo Saved ₹${totalSavings.toInt()} (10% Off)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4A7C59))
                            }
                        }
                    }

                    Button(
                        onClick = {
                            coroutineScope.launch {
                                if (isCurrentChecked) viewModel.addToCart(product, 1, product.weightOptions.first())
                                if (isComplementaryChecked) viewModel.addToCart(complementaryProduct, 1, complementaryProduct.weightOptions.first())
                                showBundleAddedToast = true
                                delay(2000)
                                showBundleAddedToast = false
                            }
                        },
                        enabled = isCurrentChecked || isComplementaryChecked,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD4B2A)),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Text(text = if (showBundleAddedToast) "Added Pair!" else "Add Pair to Cart", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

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

    Column(modifier = modifier.fillMaxWidth().padding(vertical = 16.dp)) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = "EXPLORE SIMILAR", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFFBD4B2A), letterSpacing = 1.2.sp)
            Text(text = "Similar Products", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723), fontFamily = FontFamily.Serif)
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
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

@Composable
fun AchaariRecentlyViewedSection(
    currentProduct: Product,
    viewModel: AchaariViewModel,
    onProductClick: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val favorites by viewModel.favorites.collectAsState()
    val recentlyViewedRaw by viewModel.recentlyViewed.collectAsState()
    
    val listToShow = remember(recentlyViewedRaw, currentProduct.id) {
        recentlyViewedRaw.filter { it.id != currentProduct.id }
    }

    if (listToShow.isEmpty()) return

    Column(modifier = modifier.fillMaxWidth().padding(vertical = 16.dp)) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = "YOUR STAPLES", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFFBD4B2A), letterSpacing = 1.2.sp)
            Text(text = "Recently Viewed", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723), fontFamily = FontFamily.Serif)
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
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

    Column(modifier = modifier.fillMaxWidth().padding(vertical = 16.dp)) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = "DISCOVER POPULAR", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFFBD4B2A), letterSpacing = 1.2.sp)
            Text(text = "Customers Also Bought", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723), fontFamily = FontFamily.Serif)
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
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
            .then(if (!isOutOfStock) Modifier.clickable { onProductClick() } else Modifier)
            .shadow(1.dp, RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFE5DDD3).copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFFCF9F2))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                if (product.category == "Pickles" || product.category == "Vinegar") {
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

                if (isOutOfStock) {
                    Box(modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.6f)), contentAlignment = Alignment.Center) {
                        Box(modifier = Modifier.background(Color(0xFFE53935), RoundedCornerShape(2.dp)).padding(horizontal = 4.dp, vertical = 2.dp)) {
                            Text(text = "SOLD OUT", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = "ACHAARI BROTHERS", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBD4B2A), letterSpacing = 0.5.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = product.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(text = "Pack of ${product.weightOptions.first()}", fontSize = 10.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "₹$discountedPrice", fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color(0xFFBD4B2A))
                    Text(text = "₹$mrpPrice", fontSize = 10.sp, color = Color.LightGray, textDecoration = TextDecoration.LineThrough)
                }
            }

            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onFavoriteToggle, modifier = Modifier.size(28.dp).background(Color(0xFFFCF9F2), CircleShape)) {
                    Icon(imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = "Fav", tint = if (isFavorite) Color(0xFFBD4B2A) else Color.Gray, modifier = Modifier.size(14.dp))
                }

                if (!isOutOfStock) {
                    IconButton(onClick = onAddToCartDirect, modifier = Modifier.size(28.dp).background(Color(0xFFBD4B2A), RoundedCornerShape(8.dp))) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}
