package com.example.ui.screens.orders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OrderEntity
import com.example.ui.AchaariViewModel
import com.example.ui.components.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
