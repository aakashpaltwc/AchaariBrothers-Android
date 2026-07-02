package com.example.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.AchaariViewModel
import com.example.ui.components.*
import com.example.ui.screens.profile.ProfileDetailRow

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
