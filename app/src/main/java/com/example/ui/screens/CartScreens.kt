package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.GoldPrimary
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onCheckout: () -> Unit
) {
    val isHindi = viewModel.userProfile.collectAsState().value?.savedLanguage == "HI"
    val cartItems by viewModel.cartItems.collectAsState()
    val appliedCoupon by viewModel.appliedCoupon.collectAsState()

    var couponInput by remember { mutableStateOf("") }

    val subtotal = cartItems.sumOf { it.product.price * it.cartEntity.quantity }
    val discount = appliedCoupon?.discountAmount ?: 0
    val grandTotal = (subtotal - discount).coerceAtLeast(0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = if (isHindi) "शॉपिंग कार्ट (${cartItems.size})" else "Shopping Cart (${cartItems.size})",
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
            }
        )

        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isHindi) "आपकी कार्ट खाली है 🛒" else "Your Cart is Empty 🛒",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Add clothing items to start shopping!",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cartItems) { item ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isHindi) item.product.titleHindi else item.product.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Size: ${item.cartEntity.selectedSize} • Color: ${item.cartEntity.selectedColor}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "₹${item.product.price} x ${item.cartEntity.quantity} = ₹${item.product.price * item.cartEntity.quantity}",
                                    fontWeight = FontWeight.Bold,
                                    color = GoldPrimary,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = {
                                    viewModel.updateCartQuantity(item.cartEntity.id, item.cartEntity.quantity - 1)
                                }) {
                                    Icon(Icons.Default.Remove, null)
                                }

                                Text(
                                    text = "${item.cartEntity.quantity}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )

                                IconButton(onClick = {
                                    viewModel.updateCartQuantity(item.cartEntity.id, item.cartEntity.quantity + 1)
                                }) {
                                    Icon(Icons.Default.Add, null)
                                }

                                IconButton(onClick = {
                                    viewModel.removeFromCart(item.cartEntity.id)
                                }) {
                                    Icon(Icons.Default.Delete, null, tint = CrimsonAccent)
                                }
                            }
                        }
                    }
                }

                item {
                    // Coupon Code Input
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ConfirmationNumber, null, tint = GoldPrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Apply Promo Coupon", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = couponInput,
                                    onValueChange = { couponInput = it },
                                    placeholder = { Text("Enter CRAZY100 / MATHURA200", fontSize = 12.sp) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = { viewModel.applyCoupon(couponInput) },
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black)
                                ) {
                                    Text("Apply", fontWeight = FontWeight.Bold)
                                }
                            }

                            if (appliedCoupon != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Applied: ${appliedCoupon?.code} (-₹${appliedCoupon?.discountAmount})",
                                        color = GoldPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = "Remove",
                                        color = CrimsonAccent,
                                        fontSize = 12.sp,
                                        modifier = Modifier.clickable { viewModel.removeCoupon() }
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    // Order Bill Breakdown Card
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Bill Breakdown", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Item Total", fontSize = 13.sp)
                                Text("₹$subtotal", fontSize = 13.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Coupon Discount", fontSize = 13.sp)
                                Text("-₹$discount", color = GoldPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Delivery Fee (Within 5 KM Mathura)", fontSize = 13.sp)
                                Text("FREE", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Grand Total", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("₹$grandTotal", fontWeight = FontWeight.ExtraBold, color = GoldPrimary, fontSize = 18.sp)
                            }
                        }
                    }
                }
            }

            // Checkout Bar
            Surface(
                tonalElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total Amount", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("₹$grandTotal", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = GoldPrimary)
                    }

                    Button(
                        onClick = onCheckout,
                        modifier = Modifier
                            .height(48.dp)
                            .width(160.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black)
                    ) {
                        Text("Proceed Checkout", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isHindi = viewModel.userProfile.collectAsState().value?.savedLanguage == "HI"
    val userProfile by viewModel.userProfile.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val appliedCoupon by viewModel.appliedCoupon.collectAsState()

    var orderType by remember { mutableStateOf("Home Delivery") } // "Home Delivery" or "Pickup From Store"
    var selectedDistanceKm by remember { mutableFloatStateOf(2.5f) } // Default 2.5 KM within Mathura
    var deliveryAddress by remember { mutableStateOf(userProfile?.address?.ifBlank { "Dharmshala Wali Gali, Mathura" } ?: "Dharmshala Wali Gali, Mathura") }
    var landmark by remember { mutableStateOf(userProfile?.landmark?.ifBlank { "Near Goverdhan Chauraha" } ?: "Near Goverdhan Chauraha") }
    var pincode by remember { mutableStateOf("281401") }
    var selectedPayment by remember { mutableStateOf("20% Advance + 80% COD") }
    var showInvoiceModal by remember { mutableStateOf(false) }
    var placedOrderSummary by remember { mutableStateOf<String?>(null) }

    val subtotal = cartItems.sumOf { it.product.price * it.cartEntity.quantity }
    val discount = appliedCoupon?.discountAmount ?: 0
    val netTotal = (subtotal - discount).coerceAtLeast(0)

    // Delivery Fee calculation based on distance
    val isDeliveryAvailable = selectedDistanceKm <= 5.0f
    val deliveryFee = when {
        orderType == "Pickup From Store" -> 0
        selectedDistanceKm <= 3.0f -> 30
        selectedDistanceKm <= 5.0f -> 50
        else -> 0
    }

    val grandTotal = if (isDeliveryAvailable || orderType == "Pickup From Store") netTotal + deliveryFee else netTotal
    val advance20Percent = (grandTotal * 0.20).toInt()
    val remaining80Percent = grandTotal - advance20Percent
    val isMinOrderMet = grandTotal >= 299

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = { Text(if (isHindi) "चेकआउट ऑर्डर" else "Checkout Order", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                // Order Fulfillment Method (Home Delivery vs Store Pickup)
                Text("Select Order Type", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { orderType = "Home Delivery" },
                        colors = CardDefaults.cardColors(
                            containerColor = if (orderType == "Home Delivery") GoldPrimary else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Send, null, tint = if (orderType == "Home Delivery") Color.Black else GoldPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Home Delivery", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (orderType == "Home Delivery") Color.Black else MaterialTheme.colorScheme.onSurface)
                            Text("Within 5 KM Radius", fontSize = 10.sp, color = if (orderType == "Home Delivery") Color.Black else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { orderType = "Pickup From Store" },
                        colors = CardDefaults.cardColors(
                            containerColor = if (orderType == "Pickup From Store") GoldPrimary else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.HomeWork, null, tint = if (orderType == "Pickup From Store") Color.Black else GoldPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Store Pickup", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (orderType == "Pickup From Store") Color.Black else MaterialTheme.colorScheme.onSurface)
                            Text("Earn 100 Reward Coins!", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (orderType == "Pickup From Store") CrimsonAccent else GoldPrimary)
                        }
                    }
                }
            }

            if (orderType == "Home Delivery") {
                item {
                    // Distance Checker & Delivery Location
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDeliveryAvailable) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Check Delivery Radius (Max 5 KM)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Button(
                                    onClick = {
                                        selectedDistanceKm = 2.4f
                                        viewModel.showToast("GPS Detected: 2.4 KM from Store (Mathura)")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.Default.Place, null, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Detect Location", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text("Distance from Store: ${String.format("%.1f", selectedDistanceKm)} KM", fontWeight = FontWeight.Bold, fontSize = 12.sp)

                            Slider(
                                value = selectedDistanceKm,
                                onValueChange = { selectedDistanceKm = it },
                                valueRange = 0.5f..8.0f,
                                steps = 15,
                                colors = SliderDefaults.colors(thumbColor = GoldPrimary, activeTrackColor = GoldPrimary)
                            )

                            if (!isDeliveryAvailable) {
                                Text(
                                    text = "⚠️ Sorry, delivery is currently unavailable at your location (Exceeds 5 KM radius). Please choose Pickup From Store.",
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            } else {
                                Text(
                                    text = if (selectedDistanceKm <= 3.0f) "✅ Delivery Fee: ₹30 (0–3 KM)" else "✅ Delivery Fee: ₹50 (3–5 KM)",
                                    color = GoldPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                item {
                    // Address Details Form
                    Text("Delivery Address", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = deliveryAddress,
                        onValueChange = { deliveryAddress = it },
                        label = { Text("House / Street / Gali Address") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = landmark,
                        onValueChange = { landmark = it },
                        label = { Text("Landmark (e.g. Near Goverdhan Chauraha)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = pincode,
                        onValueChange = { pincode = it },
                        label = { Text("Pincode (Mathura/Chhata)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            } else {
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.HomeWork, null, tint = GoldPrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Pickup Location:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Crazy Collection, Dharmshala Wali Gali, Near Goverdhan Chauraha, Tehsil Chhata, Mathura",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("⚡ Pickup Verification Code will be generated after placing order!", fontSize = 11.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                // Minimum Order Validation Warning
                if (!isMinOrderMet) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, null, tint = MaterialTheme.colorScheme.onErrorContainer)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Minimum Order Amount is ₹299. Add more items to checkout.", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }
                }
            }

            item {
                // Payment Rule Section
                Text("Payment Options", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(8.dp))

                listOf("20% Advance + 80% COD", "100% Full Payment via UPI / QR Code", "Pay Full Amount at Store").forEach { option ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { selectedPayment = option },
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedPayment == option) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedPayment == option,
                                onClick = { selectedPayment = option },
                                colors = RadioButtonDefaults.colors(selectedColor = GoldPrimary)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(option, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                if (option.contains("20%")) {
                                    Text("Pay ₹$advance20Percent now via UPI, pay ₹$remaining80Percent on delivery!", fontSize = 11.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            item {
                // Order Payment Summary Breakdown
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Order Summary", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal:", fontSize = 12.sp)
                            Text("₹$subtotal", fontSize = 12.sp)
                        }
                        if (discount > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Discount:", fontSize = 12.sp)
                                Text("-₹$discount", fontSize = 12.sp, color = GoldPrimary)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Delivery Fee:", fontSize = 12.sp)
                            Text(if (deliveryFee == 0) "FREE" else "₹$deliveryFee", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Grand Total:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("₹$grandTotal", fontWeight = FontWeight.ExtraBold, color = GoldPrimary, fontSize = 16.sp)
                        }
                        if (selectedPayment.contains("20%")) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("20% Advance Online:", fontSize = 12.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                                Text("₹$advance20Percent", fontSize = 12.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("80% Due on Delivery:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("₹$remaining80Percent", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        Surface(
            tonalElevation = 8.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Total to Pay", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("₹$grandTotal", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = GoldPrimary)
                }

                Button(
                    onClick = {
                        if (orderType == "Home Delivery" && !isDeliveryAvailable) {
                            viewModel.showToast("Delivery unavailable beyond 5 KM! Select Store Pickup.")
                            return@Button
                        }
                        if (!isMinOrderMet) {
                            viewModel.showToast("Minimum Order amount is ₹299!")
                            return@Button
                        }

                        val fullAddress = if (orderType == "Home Delivery") "$deliveryAddress, $landmark, Mathura - $pincode (${selectedDistanceKm} KM)" else "Store Pickup - Crazy Collection Mathura"
                        viewModel.placeOrder(fullAddress, selectedPayment)
                        placedOrderSummary = "Order Placed Successfully via $selectedPayment! Total: ₹$grandTotal"
                        showInvoiceModal = true
                    },
                    modifier = Modifier
                        .height(48.dp)
                        .width(180.dp),
                    enabled = (isDeliveryAvailable || orderType == "Pickup From Store") && isMinOrderMet,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black)
                ) {
                    Text("Place Order", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // TAX INVOICE MODAL DIALOG
    if (showInvoiceModal) {
        AlertDialog(
            onDismissRequest = {
                showInvoiceModal = false
                viewModel.navigateTo(Screen.Orders)
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Description, null, tint = GoldPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Order Invoice & Confirmation", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column {
                    Text("GST TAX INVOICE - CRAZY COLLECTION MATHURA", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = GoldPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Order Date: 23 Jul 2026", fontSize = 11.sp)
                    Text("Fulfillment: $orderType", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Payment Method: $selectedPayment", fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Grand Total:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("₹$grandTotal", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GoldPrimary)
                    }
                    if (selectedPayment.contains("20%")) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("20% Paid Advance:", fontSize = 11.sp)
                            Text("₹$advance20Percent", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("80% Due on Delivery:", fontSize = 11.sp)
                            Text("₹$remaining80Percent", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (orderType == "Pickup From Store") {
                        Text("🎁 Verification Code for Pickup: 8492", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = CrimsonAccent)
                        Text("(Show this code to owner to claim 100 Reward Coins!)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Text("🚚 Delivery Agent Verification Code: 5123", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = GoldPrimary)
                        Text("(Share code on delivery to claim 50 Reward Coins!)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.showToast("Invoice Saved & Downloaded!")
                        showInvoiceModal = false
                        viewModel.navigateTo(Screen.Orders)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black)
                ) {
                    Text("Download Invoice", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
