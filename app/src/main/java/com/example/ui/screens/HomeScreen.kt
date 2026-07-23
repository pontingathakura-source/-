package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.NotificationItem
import com.example.data.model.Product
import com.example.ui.components.LogoView
import com.example.ui.components.ProductCard
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigate: (Screen) -> Unit
) {
    val isHindi = viewModel.userProfile.collectAsState().value?.savedLanguage == "HI"
    val allProducts by viewModel.allProducts.collectAsState()
    val bestSellers by viewModel.bestSellers.collectAsState()
    val trendingProducts by viewModel.trendingProducts.collectAsState()
    val flashSales by viewModel.flashSales.collectAsState()
    val wishlistIds by viewModel.wishlistIds.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    var showVoiceSearchDialog by remember { mutableStateOf(false) }
    var showNotificationDialog by remember { mutableStateOf(false) }
    var isListeningVoice by remember { mutableStateOf(false) }
    var voiceQuery by remember { mutableStateOf("") }

    // Sample Banners List
    val banners = listOf(
        BannerData("New Collection 2026", "नया कलेक्शन 2026", "Fresh Arrivals in Chhata Store", "छाता स्टोर में नए कपड़े आए हैं", Color(0xFF1E3A8A), Icons.Default.NewReleases),
        BannerData("Festival Special Offers", "त्योहार ऑफर", "Up to 50% OFF + 10% Cashback", "50% छूट + 10% कैश बैक", Color(0xFFB91C1C), Icons.Default.Celebration),
        BannerData("Raksha Bandhan Offers", "रक्षाबंधन ऑफर", "Special Discounts on Kurtis & Sarees", "कुर्ती और साड़ी पर विशेष छूट", Color(0xFFC2410C), Icons.Default.CardGiftcard),
        BannerData("Diwali Grand Sale", "दिवाली सेल", "Flat 40% OFF on Men & Women Wear", "मेंस व वूमेंस पर फ्लैट 40% ऑफ", Color(0xFF854D0E), Icons.Default.AutoAwesome),
        BannerData("Wedding Collection", "वेडिंग कलेक्शन", "Lehengas, Sherwanis & Blazers", "लहंगा, शेरवानी और ब्लेजर", Color(0xFF701A75), Icons.Default.Checkroom),
        BannerData("Winter Collection", "विंटर कलेक्शन", "Jackets, Sweaters & Hoodies", "जैकेट, स्वेटर और हुडी", Color(0xFF065F46), Icons.Default.AcUnit)
    )

    var currentBannerIndex by remember { mutableIntStateOf(0) }

    // Auto Advance Banner
    LaunchedEffect(Unit) {
        while (true) {
            delay(4000)
            currentBannerIndex = (currentBannerIndex + 1) % banners.size
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
    ) {
        // --- TOP BAR HEADER ---
        Surface(
            tonalElevation = 6.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LogoView(size = 44.dp)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Language Switcher Toggle
                        TextButton(
                            onClick = { viewModel.toggleLanguage() },
                            colors = ButtonDefaults.textButtonColors(contentColor = GoldPrimary)
                        ) {
                            Icon(Icons.Default.Translate, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isHindi) "English" else "हिंदी",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        // Notification Icon with badge
                        BadgedBox(
                            badge = {
                                Badge(containerColor = CrimsonAccent) {
                                    Text("3", color = Color.White, fontSize = 10.sp)
                                }
                            }
                        ) {
                            IconButton(onClick = { showNotificationDialog = true }) {
                                Icon(Icons.Default.Notifications, "Notifications", tint = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // SEARCH BAR WITH VOICE SEARCH BUTTON
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { onNavigate(Screen.Search) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isHindi) "कुर्ती, साड़ी, शर्ट्स खोजें..." else "Search Kurtis, Sarees, Shirts...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = {
                            showVoiceSearchDialog = true
                            isListeningVoice = true
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Voice Search",
                            tint = GoldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Location Bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Location",
                        tint = GoldPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isHindi) "धर्मशाला वाली गली, मथुरा • 5KM फ्री डिलीवरी" else "Dharmshala Wali Gali, Mathura • Free 5KM Delivery",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // --- SCROLLING BANNERS CAROUSEL (New Collection, Festival, Rakhi, Diwali, Wedding, Winter) ---
        val banner = banners[currentBannerIndex]
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(160.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(banner.color, banner.color.copy(alpha = 0.6f))
                    )
                )
                .border(1.dp, GoldPrimary.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GoldPrimary,
                    contentColor = Color.Black
                ) {
                    Text(
                        text = if (isHindi) banner.titleHindi else banner.titleEn,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = if (isHindi) banner.descHindi else banner.descEn,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Crazy Collection • CHHATA Store",
                        fontSize = 11.sp,
                        color = GoldLight
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    // Banner Page Indicator Dots
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        banners.indices.forEach { idx ->
                            Box(
                                modifier = Modifier
                                    .size(if (idx == currentBannerIndex) 8.dp else 5.dp)
                                    .clip(CircleShape)
                                    .background(if (idx == currentBannerIndex) GoldPrimary else Color.White.copy(alpha = 0.5f))
                            )
                        }
                    }
                }
            }

            Icon(
                imageVector = banner.icon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.15f),
                modifier = Modifier
                    .size(110.dp)
                    .align(Alignment.BottomEnd)
            )
        }

        // --- FESTIVAL THEME DYNAMIC BANNER ---
        val activeFestivalTheme by viewModel.activeFestivalTheme.collectAsState()
        val comboOffers by viewModel.comboOffers.collectAsState()
        val recentlyViewedProducts by viewModel.recentlyViewedProducts.collectAsState()

        if (activeFestivalTheme != com.example.data.model.FestivalTheme.Normal) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color(activeFestivalTheme.primaryColorHex).copy(alpha = 0.2f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(activeFestivalTheme.primaryColorHex))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = activeFestivalTheme.iconEmoji,
                        fontSize = 24.sp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = activeFestivalTheme.displayName,
                            fontWeight = FontWeight.Bold,
                            color = GoldPrimary,
                            fontSize = 14.sp
                        )
                        Text(
                            text = activeFestivalTheme.bannerText,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // --- COMBO OFFERS CAROUSEL SECTION ---
        if (comboOffers.isNotEmpty()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🎁", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isHindi) "विशेष कॉम्बो ऑफर (Combo Deals)" else "Exclusive Combo Offers",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = GoldPrimary,
                        contentColor = Color.Black
                    ) {
                        Text(
                            text = "Save up to 50%",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(comboOffers) { combo ->
                        Card(
                            modifier = Modifier.width(260.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = CrimsonAccent,
                                        contentColor = Color.White
                                    ) {
                                        Text(
                                            text = combo.comboType,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = "${combo.savingsPercent}% OFF",
                                        color = GoldPrimary,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = if (isHindi) combo.titleHindi else combo.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 1
                                )

                                Text(
                                    text = if (isHindi) combo.itemsDescriptionHindi else combo.itemsDescription,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(
                                            text = "₹${combo.offerPrice}",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp,
                                            color = GoldPrimary
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "₹${combo.originalPrice}",
                                            fontSize = 12.sp,
                                            color = Color.Gray,
                                            textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            viewModel.showToast("Combo '${combo.title}' added to interest list! 🎁")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Claim Deal", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- RECENTLY VIEWED PRODUCTS SECTION (Up to 50 items limit) ---
        if (recentlyViewedProducts.isNotEmpty()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.History, null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isHindi) "हाल ही में देखे गए (Recently Viewed)" else "Recently Viewed Products",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Text(
                        text = "${recentlyViewedProducts.size} items",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(recentlyViewedProducts) { product ->
                        ProductCard(
                            product = product,
                            isWishlisted = wishlistIds.contains(product.id),
                            isHindi = isHindi,
                            onClick = { viewModel.selectProduct(product) },
                            onWishlistToggle = { viewModel.toggleWishlist(product.id) },
                            onAddToCart = { viewModel.addToCart(product, product.sizes.firstOrNull() ?: "M", product.colors.firstOrNull() ?: "Standard") },
                            modifier = Modifier.width(160.dp)
                        )
                    }
                }
            }
        }
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isHindi) "श्रेणियाँ (Categories)" else "Explore Categories",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = if (isHindi) "सभी देखें" else "View All",
                    color = GoldPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onNavigate(Screen.Categories) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val categoryItems = listOf(
                CategoryItemData("Men", "पुरुष", "150+ Items", Icons.Default.Man, Color(0xFF1E3A8A)),
                CategoryItemData("Women", "महिलाएं", "220+ Items", Icons.Default.Woman, Color(0xFF831843)),
                CategoryItemData("Kids", "बच्चे", "90+ Items", Icons.Default.ChildCare, Color(0xFFC2410C)),
                CategoryItemData("Shirts", "शर्ट्स", "80+ Items", Icons.Default.Checkroom, Color(0xFF047857)),
                CategoryItemData("T-Shirts", "टी-शर्ट्स", "110+ Items", Icons.Default.DryCleaning, Color(0xFFB91C1C)),
                CategoryItemData("Jeans", "जींस", "95+ Items", Icons.Default.Accessibility, Color(0xFF1D4ED8)),
                CategoryItemData("Pants", "पैंट्स", "60+ Items", Icons.Default.Straighten, Color(0xFF374151)),
                CategoryItemData("Saree", "साड़ी", "130+ Items", Icons.Default.SelfImprovement, Color(0xFF701A75)),
                CategoryItemData("Kurti", "कुर्ती", "140+ Items", Icons.Default.Person, Color(0xFFBE185D)),
                CategoryItemData("Footwear", "जूते चप्पल", "75+ Items", Icons.Default.RollerSkating, Color(0xFF854D0E)),
                CategoryItemData("Accessories", "एक्सेसरीज", "100+ Items", Icons.Default.ShoppingBag, Color(0xFF065F46))
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(categoryItems) { cat ->
                    Surface(
                        onClick = {
                            viewModel.setCategory(cat.nameEn)
                            onNavigate(Screen.Categories)
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = cat.bgColor.copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, cat.bgColor.copy(alpha = 0.4f)),
                        modifier = Modifier.width(105.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(cat.bgColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(cat.icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (isHindi) cat.nameHi else cat.nameEn,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                            Text(
                                text = cat.count,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- FLASH SALE BANNER & PRODUCTS ---
        if (flashSales.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FlashOn, null, tint = CrimsonAccent)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isHindi) "फ्लैश सेल • सीमित स्टॉक" else "Flash Sale • Limited Stock",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = CrimsonAccent
                            )
                        )
                    }

                    Text(
                        text = "Ends in 03:45:12",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(flashSales) { product ->
                        ProductCard(
                            product = product,
                            isWishlisted = wishlistIds.contains(product.id),
                            isHindi = isHindi,
                            onClick = { viewModel.selectProduct(product) },
                            onWishlistToggle = { viewModel.toggleWishlist(product.id) },
                            onAddToCart = {
                                viewModel.addToCart(
                                    product,
                                    product.sizes.firstOrNull() ?: "Free",
                                    product.colors.firstOrNull() ?: "Default"
                                )
                            },
                            onShare = { viewModel.showToast("Product Link Copied: ${product.title}") },
                            modifier = Modifier.width(170.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- SPIN & WIN BANNER ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clickable { onNavigate(Screen.SpinAndWin) },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1E1E28)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Casino,
                        contentDescription = null,
                        tint = GoldPrimary,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isHindi) "डेली स्पिन एंड विन पुरस्कार 🎯" else "Daily Spin & Win Rewards 🎯",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (isHindi) "जीतें 1000 तक कॉइन्स व कूपन" else "Win up to 1000 Reward Coins & Coupons",
                            color = GoldLight,
                            fontSize = 12.sp
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.ArrowForwardIos,
                    contentDescription = null,
                    tint = GoldPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- TRENDING COLLECTION SLIDER ---
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isHindi) "ट्रेंडिंग कलेक्शन 🔥" else "Trending Collection 🔥",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = if (isHindi) "सब देखें" else "See All",
                    color = GoldPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onNavigate(Screen.Categories) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(trendingProducts) { product ->
                    ProductCard(
                        product = product,
                        isWishlisted = wishlistIds.contains(product.id),
                        isHindi = isHindi,
                        onClick = { viewModel.selectProduct(product) },
                        onWishlistToggle = { viewModel.toggleWishlist(product.id) },
                        onAddToCart = {
                            viewModel.addToCart(
                                product,
                                product.sizes.firstOrNull() ?: "Free",
                                product.colors.firstOrNull() ?: "Default"
                            )
                        },
                        onShare = { viewModel.showToast("Product Link Copied: ${product.title}") },
                        modifier = Modifier.width(170.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- REWARD POINTS BANNER ---
        userProfile?.let { profile ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (isHindi) "आपके रिवॉर्ड प्वाइंट्स 🌟" else "Your Reward Balance 🌟",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${profile.rewardPoints} Reward Coins",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GoldPrimary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = GoldPrimary,
                        contentColor = Color.Black
                    ) {
                        Text(
                            text = "1 Coin = ₹1",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- BEST SELLERS GRID ---
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = if (isHindi) "बेस्ट सेलर 🏆" else "Best Sellers 🏆",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                bestSellers.chunked(2).forEach { rowProducts ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowProducts.forEach { product ->
                            ProductCard(
                                product = product,
                                isWishlisted = wishlistIds.contains(product.id),
                                isHindi = isHindi,
                                onClick = { viewModel.selectProduct(product) },
                                onWishlistToggle = { viewModel.toggleWishlist(product.id) },
                                onAddToCart = {
                                    viewModel.addToCart(
                                        product,
                                        product.sizes.firstOrNull() ?: "Free",
                                        product.colors.firstOrNull() ?: "Default"
                                    )
                                },
                                onShare = { viewModel.showToast("Product Link Copied: ${product.title}") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowProducts.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- CUSTOMER REVIEWS SLIDER ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(vertical = 16.dp)
        ) {
            Text(
                text = if (isHindi) "ग्राहकों की राय ⭐" else "Customer Reviews ⭐",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(viewModel.repository.getReviews()) { review ->
                    Card(
                        modifier = Modifier.width(260.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PersonPin, null, tint = GoldPrimary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(review.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(review.location, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (isHindi) review.commentHindi else review.comment,
                                fontSize = 12.sp,
                                maxLines = 3
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- STORE FOOTER ---
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LogoView(size = 40.dp)

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "📍 Dharmshala Wali Gali, Near Goverdhan Chauraha",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tehsil Chhata, District Mathura, UP - 281401",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "⏰ Timings: 09:00 AM - 10:00 PM Daily",
                    fontSize = 11.sp,
                    color = GoldPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Crazy Collection • Production Ready Android Application",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }

        Spacer(modifier = Modifier.height(60.dp))
    }

    // --- VOICE SEARCH DIALOG ---
    if (showVoiceSearchDialog) {
        AlertDialog(
            onDismissRequest = { showVoiceSearchDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Mic, null, tint = CrimsonAccent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Voice Search Assistant", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .background(CrimsonAccent.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.GraphicEq, null, tint = CrimsonAccent, modifier = Modifier.size(36.dp))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isHindi) "बोलकर खोजें (जैसे 'सिल्क कुर्ती', 'साड़ी', 'शर्ट्स')" else "Listening... Say 'Silk Kurti', 'Banarasi Saree', 'Formal Shirt'",
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = voiceQuery,
                        onValueChange = { voiceQuery = it },
                        placeholder = { Text("Or type voice search query...") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val queryToSearch = if (voiceQuery.isNotBlank()) voiceQuery else "Kurti"
                        viewModel.updateSearchQuery(queryToSearch)
                        showVoiceSearchDialog = false
                        onNavigate(Screen.Search)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black)
                ) {
                    Text("Search Now", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showVoiceSearchDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // --- NOTIFICATIONS CENTER DIALOG ---
    if (showNotificationDialog) {
        val sampleNotifications = listOf(
            NotificationItem("n1", "Festival Sale Live!", "त्योहारों की बंपर सेल!", "Get 50% OFF on Banarasi Sarees & Anarkali Kurtis.", "बनारसी साड़ी और कुर्ती पर 50% की बंपर छूट।", "Festival Offer", "10 min ago", promoCode = "FESTIVE15"),
            NotificationItem("n2", "Order Out for Delivery", "ऑर्डर डिलीवरी पर निकला", "Your order CC-982341 is out for delivery in Mathura.", "आपका ऑर्डर मथुरा में डिलीवरी के लिए निकल चुका है।", "Order Update", "1 hour ago"),
            NotificationItem("n3", "New Coupon Unlocked", "नया कूपन उपलब्ध!", "Use code CRAZY100 for ₹100 instant discount.", "कोड CRAZY100 का उपयोग करें ₹100 की छूट पाएं।", "Coupon", "Yesterday", promoCode = "CRAZY100")
        )

        AlertDialog(
            onDismissRequest = { showNotificationDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Notifications, null, tint = GoldPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Notifications & Offers", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    sampleNotifications.forEach { notif ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isHindi) notif.titleHindi else notif.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = GoldPrimary
                                    )
                                    Text(notif.timestamp, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isHindi) notif.messageHindi else notif.message,
                                    fontSize = 11.sp
                                )
                                notif.promoCode?.let { code ->
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = CrimsonAccent,
                                        contentColor = Color.White
                                    ) {
                                        Text(
                                            text = "Code: $code",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showNotificationDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black)
                ) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

private data class BannerData(
    val titleEn: String,
    val titleHindi: String,
    val descEn: String,
    val descHindi: String,
    val color: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private data class CategoryItemData(
    val nameEn: String,
    val nameHi: String,
    val count: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val bgColor: Color
)
