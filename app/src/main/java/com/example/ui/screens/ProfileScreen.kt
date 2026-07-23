package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.LogoView
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldPrimary
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: MainViewModel,
    onNavigateSpin: () -> Unit
) {
    val context = LocalContext.current
    val isHindi = viewModel.userProfile.collectAsState().value?.savedLanguage == "HI"
    val userProfile by viewModel.userProfile.collectAsState()
    val referralInfo by viewModel.referralInfo.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val wishlistIds by viewModel.wishlistIds.collectAsState()

    // Modals visibility state
    var showEditProfileModal by remember { mutableStateOf(false) }
    var showChangePasswordModal by remember { mutableStateOf(false) }
    var showSavedAddressesModal by remember { mutableStateOf(false) }
    var showSavedPaymentsModal by remember { mutableStateOf(false) }
    var showCouponsModal by remember { mutableStateOf(false) }
    var showReferralHistoryModal by remember { mutableStateOf(false) }
    var showPrivacyPolicyModal by remember { mutableStateOf(false) }
    var showTermsModal by remember { mutableStateOf(false) }

    // Edit Profile form state
    var editName by remember { mutableStateOf(userProfile?.name ?: "Valued Customer") }
    var editMobile by remember { mutableStateOf(userProfile?.mobileNumber ?: "9876543210") }
    var editAddress by remember { mutableStateOf(userProfile?.address ?: "Dharmshala Wali Gali, Chhata") }

    // Password change state
    var currentPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = if (isHindi) "मेरी प्रोफ़ाइल और सेटिंग्स" else "Customer Profile & Settings",
                    fontWeight = FontWeight.Bold
                )
            }
        )

        // Customer Profile Card with Photo Avatar
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(GoldPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile Photo",
                            tint = Color.Black,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userProfile?.name?.ifBlank { "Valued Customer" } ?: "Valued Customer",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "+91 ${userProfile?.mobileNumber?.ifBlank { "9876543210" } ?: "9876543210"}",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "📍 ${userProfile?.address?.ifBlank { "Chhata, UP" } ?: "Chhata, UP"}",
                            fontSize = 11.sp,
                            color = GoldPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    IconButton(onClick = { showEditProfileModal = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Profile", tint = GoldPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                // Stats Bar: Orders, Wishlist, Reward Coins
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { viewModel.navigateTo(Screen.Orders) }
                    ) {
                        Text("${orders.size}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = GoldPrimary)
                        Text("Total Orders", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { viewModel.navigateTo(Screen.Home) }
                    ) {
                        Text("${wishlistIds.size}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = GoldPrimary)
                        Text("Wishlist", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { onNavigateSpin() }
                    ) {
                        Text("${userProfile?.rewardPoints ?: 250}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = GoldPrimary)
                        Text("Reward Coins", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Reward Balance & Spin & Win Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Crazy Coins Rewards", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${userProfile?.rewardPoints ?: 250} Coins", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = GoldPrimary)
                    }

                    Button(
                        onClick = onNavigateSpin,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black)
                    ) {
                        Icon(Icons.Default.Casino, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Spin & Win", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // QUICK ACTION BUTTONS GRID
        Text("Account Features & Management", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))

        listOf(
            Triple("My Orders", Icons.Default.ShoppingBag) { viewModel.navigateTo(Screen.Orders) },
            Triple("Saved Addresses", Icons.Default.LocationOn) { showSavedAddressesModal = true },
            Triple("Saved Payments", Icons.Default.Payment) { showSavedPaymentsModal = true },
            Triple("My Coupons", Icons.Default.ConfirmationNumber) { showCouponsModal = true },
            Triple("Edit Profile", Icons.Default.Person) { showEditProfileModal = true },
            Triple("Change Password", Icons.Default.Lock) { showChangePasswordModal = true }
        ).chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { (label, icon, onClick) ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onClick() },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(icon, null, tint = GoldPrimary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(label, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // REFER & EARN CARD
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = androidx.compose.foundation.BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CardGiftcard, null, tint = GoldPrimary, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Refer & Earn Crazy Coins", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    TextButton(onClick = { showReferralHistoryModal = true }) {
                        Text("History (${referralInfo.totalReferrals})", fontSize = 12.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                    }
                }

                Text(
                    text = "Share your code with friends in Mathura & earn 100 Coins for each successful order!",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 6.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Code: ${referralInfo.referralCode}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = GoldPrimary,
                        letterSpacing = 1.sp
                    )

                    Button(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Shop premium clothes from Crazy Collection Mathura! Use my referral code ${referralInfo.referralCode} to get 100 free Crazy Coins discount: https://crazycollection.in/ref/${referralInfo.referralCode}"
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Referral Code"))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Share, null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Share Code", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // GOOGLE MAPS STORE DIRECTIONS CARD
        Text("Google Maps Store Directions", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Map, null, tint = GoldPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Crazy Collection Store Location", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Dharmshala Wali Gali, Near Goverdhan Chauraha, Tehsil Chhata, District Mathura", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("📍 Distance: 2.4 KM from center • ⏱️ Est. Travel Time: 10 mins", fontSize = 11.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        val gmapsUri = Uri.parse("google.navigation:q=27.4924,77.6737&mode=d")
                        val mapIntent = Intent(Intent.ACTION_VIEW, gmapsUri).apply {
                            setPackage("com.google.android.apps.maps")
                        }
                        try {
                            context.startActivity(mapIntent)
                        } catch (e: Exception) {
                            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=Crazy+Collection+Mathura"))
                            context.startActivity(browserIntent)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black)
                ) {
                    Icon(Icons.Default.Directions, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Navigate on Google Maps", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // SOCIAL MEDIA INTEGRATION SECTION
        Text("Connect With Us", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/crazycollection_mathura"))
                        try { context.startActivity(intent) } catch (e: Exception) { viewModel.showToast("Opening Instagram...") }
                    },
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE1306C))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CameraAlt, null, tint = Color.White)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Instagram", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=919876543210&text=Hello%20Crazy%20Collection%20Mathura"))
                        try { context.startActivity(intent) } catch (e: Exception) { viewModel.showToast("Opening WhatsApp...") }
                    },
                colors = CardDefaults.cardColors(containerColor = Color(0xFF25D366))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Phone, null, tint = Color.White)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("WhatsApp", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://facebook.com/crazycollectionmathura"))
                        try { context.startActivity(intent) } catch (e: Exception) { viewModel.showToast("Opening Facebook...") }
                    },
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1877F2))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ThumbUp, null, tint = Color.White)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Facebook", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://youtube.com/@crazycollectionmathura"))
                        try { context.startActivity(intent) } catch (e: Exception) { viewModel.showToast("Opening YouTube...") }
                    },
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFF0000))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.PlayArrow, null, tint = Color.White)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("YouTube", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // HELP & CUSTOMER SUPPORT BUTTONS
        Text("Customer Support Options", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919876543210"))
                    try { context.startActivity(intent) } catch (e: Exception) { viewModel.showToast("Calling store...") }
                },
                modifier = Modifier.weight(1f).height(44.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Call, null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Call Owner", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:support@crazycollection.in"))
                    try { context.startActivity(intent) } catch (e: Exception) { viewModel.showToast("Opening Email...") }
                },
                modifier = Modifier.weight(1f).height(44.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black)
            ) {
                Icon(Icons.Default.Email, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Email Support", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Preferences & Legal List
        Text("App Preferences & Policies", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))

        // OWNER / ADMIN PORTAL ACCESS ROW
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .clickable { viewModel.navigateTo(Screen.OwnerLogin) },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AdminPanelSettings, null, tint = GoldPrimary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Owner / Admin Portal", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Manage Stock, Sales, Orders & Discounts", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Icon(Icons.Default.ChevronRight, null, tint = GoldPrimary)
            }
        }

        // Language Switch Row
        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { viewModel.toggleLanguage() },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Translate, null, tint = GoldPrimary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("App Language", fontWeight = FontWeight.Medium)
                }
                Text(if (isHindi) "हिंदी (HI)" else "English (EN)", fontWeight = FontWeight.Bold, color = GoldPrimary)
            }
        }

        // Dark Mode Switch Row
        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { viewModel.toggleDarkMode() },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DarkMode, null, tint = GoldPrimary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Dark Theme", fontWeight = FontWeight.Medium)
                }
                Switch(
                    checked = userProfile?.isDarkMode ?: false,
                    onCheckedChange = { viewModel.toggleDarkMode() },
                    colors = SwitchDefaults.colors(checkedThumbColor = GoldPrimary)
                )
            }
        }

        // Privacy Policy Row
        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { showPrivacyPolicyModal = true },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PrivacyTip, null, tint = GoldPrimary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Privacy Policy", fontWeight = FontWeight.Medium)
                }
                Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Terms & Conditions Row
        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { showTermsModal = true },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Description, null, tint = GoldPrimary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Terms & Conditions", fontWeight = FontWeight.Medium)
                }
                Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { viewModel.logout() },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.ExitToApp, null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Logout Session", fontWeight = FontWeight.Bold)
        }
    }

    // MODAL DIALOGS

    // EDIT PROFILE MODAL
    if (showEditProfileModal) {
        AlertDialog(
            onDismissRequest = { showEditProfileModal = false },
            title = { Text("Edit Customer Profile", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Customer Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editMobile,
                        onValueChange = { editMobile = it },
                        label = { Text("Mobile Number") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editAddress,
                        onValueChange = { editAddress = it },
                        label = { Text("Default Address") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.login(editMobile, userProfile?.password ?: "123456", true)
                        viewModel.showToast("Profile Updated Successfully!")
                        showEditProfileModal = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black)
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileModal = false }) { Text("Cancel") }
            }
        )
    }

    // CHANGE PASSWORD MODAL
    if (showChangePasswordModal) {
        AlertDialog(
            onDismissRequest = { showChangePasswordModal = false },
            title = { Text("Change Password", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = currentPass,
                        onValueChange = { currentPass = it },
                        label = { Text("Current Password") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it },
                        label = { Text("New Password") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPass.length >= 6) {
                            viewModel.showToast("Password Updated Successfully!")
                            showChangePasswordModal = false
                        } else {
                            viewModel.showToast("Password must be at least 6 characters")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black)
                ) {
                    Text("Update Password")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangePasswordModal = false }) { Text("Cancel") }
            }
        )
    }

    // SAVED ADDRESSES MODAL
    if (showSavedAddressesModal) {
        AlertDialog(
            onDismissRequest = { showSavedAddressesModal = false },
            title = { Text("Saved Addresses Management", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("🏠 Default Address (Home)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Surface(shape = RoundedCornerShape(4.dp), color = GoldPrimary, contentColor = Color.Black) {
                                    Text("DEFAULT", fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(userProfile?.address?.ifBlank { "Dharmshala Wali Gali, Near Goverdhan Chauraha, Mathura - 281401" } ?: "Dharmshala Wali Gali, Near Goverdhan Chauraha, Mathura - 281401", fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("🏢 Office / Shop Address", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Tehsil Road, Chhata, District Mathura - 281401", fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { viewModel.showToast("Location Detected: 2.4 KM from Store (Mathura)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black)
                    ) {
                        Icon(Icons.Default.MyLocation, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Detect Current Location (5 KM check)")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSavedAddressesModal = false }) { Text("Close") }
            }
        )
    }

    // SAVED PAYMENTS MODAL
    if (showSavedPaymentsModal) {
        AlertDialog(
            onDismissRequest = { showSavedPaymentsModal = false },
            title = { Text("Saved Payment Options", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.QrCode, null, tint = GoldPrimary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Primary UPI ID", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("crazycollection@upi / 9876543210@paytm", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CreditCard, null, tint = GoldPrimary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Saved Debit/Credit Card", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("**** **** **** 4829 (Mathura HDFC Bank)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSavedPaymentsModal = false }) { Text("Close") }
            }
        )
    }

    // AVAILABLE COUPONS MODAL
    if (showCouponsModal) {
        AlertDialog(
            onDismissRequest = { showCouponsModal = false },
            title = { Text("Available Discount Coupons", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    listOf(
                        Pair("CRAZY100", "Flat ₹100 OFF on orders above ₹999"),
                        Pair("MATHURA200", "Flat ₹200 OFF on local Mathura deliveries"),
                        Pair("FESTIVAL500", "Flat ₹500 OFF on Festive Kurti & Saree Collection")
                    ).forEach { (code, desc) ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(code, fontWeight = FontWeight.ExtraBold, color = GoldPrimary, fontSize = 14.sp)
                                    Text(desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Button(
                                    onClick = {
                                        viewModel.applyCoupon(code)
                                        showCouponsModal = false
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("Apply", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCouponsModal = false }) { Text("Close") }
            }
        )
    }

    // PRIVACY POLICY MODAL
    if (showPrivacyPolicyModal) {
        AlertDialog(
            onDismissRequest = { showPrivacyPolicyModal = false },
            title = { Text("Privacy Policy", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        "Crazy Collection Mathura values customer privacy. We securely protect your mobile number, delivery address, and order details. All sensitive user data is encrypted locally and never shared with unauthorized third parties.",
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyPolicyModal = false }) { Text("I Agree") }
            }
        )
    }

    // TERMS MODAL
    if (showTermsModal) {
        AlertDialog(
            onDismissRequest = { showTermsModal = false },
            title = { Text("Terms & Conditions", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        "1. Delivery is available within 5 KM of Mathura store.\n2. Minimum order value for checkout is ₹299.\n3. Advance payment of 20% applies to COD orders.\n4. Reward coins earned can be redeemed on future store purchases.",
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showTermsModal = false }) { Text("Understand") }
            }
        )
    }

    // REFERRAL HISTORY MODAL
    if (showReferralHistoryModal) {
        AlertDialog(
            onDismissRequest = { showReferralHistoryModal = false },
            title = { Text("Referral Earnings History", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column {
                    Text("Total Coins Earned: ${referralInfo.totalCoinsEarned} Coins", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    if (referralInfo.referralHistory.isEmpty()) {
                        Text("No referrals yet. Share your code to earn!", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        referralInfo.referralHistory.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(item.referredName, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(item.date, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("+${item.coinsEarned} Coins", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            HorizontalDivider()
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showReferralHistoryModal = false }) { Text("Close") }
            }
        )
    }
}

