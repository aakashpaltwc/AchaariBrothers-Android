package com.example.ui.screens.support

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AchaariViewModel
import com.example.ui.components.*
import com.example.ui.screens.home.AchaariTrustSection

// --- SUPPORT TAB SCREEN ---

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
