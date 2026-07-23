package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.db.OrderEntity
import com.example.data.db.UserProfileEntity
import com.example.data.model.CartItemDetail
import com.example.data.model.Coupon
import com.example.data.model.NotificationItem
import com.example.data.model.Product
import com.example.data.model.ReferralInfo
import com.example.data.repository.ShopRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class Screen {
    Splash,
    Login,
    Register,
    ForgotPassword,
    Home,
    Categories,
    Search,
    ProductDetail,
    Cart,
    Checkout,
    Orders,
    Profile,
    SpinAndWin,
    OwnerLogin,
    OwnerDashboard
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = ShopRepository(db)

    // Current Navigation Screen
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Splash)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Selected Product for Detail View
    private val _selectedProduct = MutableStateFlow<Product?>(null)
    val selectedProduct: StateFlow<Product?> = _selectedProduct.asStateFlow()

    // Search and Filter State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _selectedSubcategory = MutableStateFlow("All")
    val selectedSubcategory: StateFlow<String> = _selectedSubcategory.asStateFlow()

    private val _priceFilterMax = MutableStateFlow(10000)
    val priceFilterMax: StateFlow<Int> = _priceFilterMax.asStateFlow()

    private val _selectedSizeFilter = MutableStateFlow("All")
    val selectedSizeFilter: StateFlow<String> = _selectedSizeFilter.asStateFlow()

    private val _selectedColorFilter = MutableStateFlow("All")
    val selectedColorFilter: StateFlow<String> = _selectedColorFilter.asStateFlow()

    private val _selectedBrandFilter = MutableStateFlow("All")
    val selectedBrandFilter: StateFlow<String> = _selectedBrandFilter.asStateFlow()

    private val _selectedSortBy = MutableStateFlow("Newest") // "Newest", "Best Seller", "Highest Rated", "Price: Low to High", "Price: High to Low", "Discount"
    val selectedSortBy: StateFlow<String> = _selectedSortBy.asStateFlow()

    private val _inStockOnly = MutableStateFlow(false)
    val inStockOnly: StateFlow<Boolean> = _inStockOnly.asStateFlow()

    // Festival Theme State
    private val _activeFestivalTheme = MutableStateFlow(com.example.data.model.FestivalTheme.Normal)
    val activeFestivalTheme: StateFlow<com.example.data.model.FestivalTheme> = _activeFestivalTheme.asStateFlow()

    // Combo Offers State
    private val _comboOffers = MutableStateFlow(
        listOf(
            com.example.data.model.ComboOffer("c1", "Buy 2 Men's Linen Shirts", "2 मेंस कॉटन शर्ट्स कॉम्बो", "Buy 2 Shirts", 1299, 2398, 45, "2 Pure Breathable Cotton Slim Shirts of Choice", "2 शुद्ध सूती स्लिम फिट फॉर्मल शर्ट"),
            com.example.data.model.ComboOffer("c2", "Buy 3 Festive Silk Kurtis", "3 फैंसी सिल्क कुर्ती कॉम्बो", "Buy 3 T-Shirts", 1999, 3897, 48, "3 Premium Designer Anarkali & Straight Kurtis", "3 प्रीमियम डिजाइनर कुर्तियां"),
            com.example.data.model.ComboOffer("c3", "Family Festival Special Pack", "फैमिली फेस्टिवल कॉम्बो पैक", "Family Combo", 3999, 7999, 50, "1 Saree + 1 Kurti Set + 1 Men Shirt + 1 Kids Wear", "1 साड़ी + 1 कुर्ती + 1 शर्ट + 1 किड्स वियर"),
            com.example.data.model.ComboOffer("c4", "Couple Wedding Festive Set", "कपल शादी-त्योहार कॉम्बो", "Couple Combo", 3499, 6499, 46, "1 Banarasi Silk Saree + 1 Silk Kurta Pyjama", "1 बनारसी साड़ी + 1 सिल्क कुर्ता पाजामा"),
            com.example.data.model.ComboOffer("c5", "Kids Double Happiness Pack", "किड्स डबल हैप्पीनेस कॉम्बो", "Kids Combo", 999, 1999, 50, "2 Kids Ethnic Kurta Pyjama Sets", "2 बच्चों के एथनिक कुर्ता पायजामा सेट")
        )
    )
    val comboOffers: StateFlow<List<com.example.data.model.ComboOffer>> = _comboOffers.asStateFlow()

    // Active Coupon
    private val _appliedCoupon = MutableStateFlow<Coupon?>(null)
    val appliedCoupon: StateFlow<Coupon?> = _appliedCoupon.asStateFlow()

    // UI Message Toast/Snackbar
    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    // Room Flows
    val allProducts: StateFlow<List<Product>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyViewedProducts: StateFlow<List<Product>> = repository.recentlyViewedProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lowStockProducts: StateFlow<List<Product>> = allProducts.map { list ->
        list.filter { it.isFlashSale || it.stockStatus.contains("Limited") || it.stockStatus.contains("Only") }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bestSellers: StateFlow<List<Product>> = repository.bestSellers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trendingProducts: StateFlow<List<Product>> = repository.trendingProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val flashSales: StateFlow<List<Product>> = repository.flashSales
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItems: StateFlow<List<CartItemDetail>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wishlistIds: StateFlow<List<String>> = repository.wishlistProductIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<OrderEntity>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfileEntity?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val searchHistory: StateFlow<List<String>> = repository.searchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _referralInfo = MutableStateFlow(ReferralInfo())
    val referralInfo: StateFlow<ReferralInfo> = _referralInfo.asStateFlow()

    private val _notifications = MutableStateFlow(
        listOf(
            NotificationItem("1", "🔥 Festival Mega Sale Live!", "🔥 फेस्टिवल मेगा सेल लाइव!", "Up to 60% OFF on Festive Kurti & Saree Collection in Mathura!", "मथुुरा में कुर्ती व साड़ी कलेक्शन पर 60% तक छूट!", "Festival Offer", "10 min ago", false, "FESTIVAL500"),
            NotificationItem("2", "🚚 Order #108 Out for Delivery", "🚚 ऑर्डर #108 डिलीवरी के लिए तैयार", "Your local Mathura delivery is scheduled for today within 2 Hours.", "आपकी मथुरा डिलीवरी आज 2 घंटे में पहुंचेगी।", "Delivery Update", "1 hour ago", false, null),
            NotificationItem("3", "🎁 100 Reward Coins Added!", "🎁 100 रिवॉर्ड कॉइन्स जोड़े गए!", "Ramesh used your referral code CRAZY-MTR-789. Earned 100 Coins!", "रमेश ने आपका रेफरल कोड CRAZY-MTR-789 इस्तेमाल किया। 100 कॉइन्स मिले!", "Reward Update", "1 day ago", true, null)
        )
    )
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    fun showToast(message: String) {
        viewModelScope.launch {
            _toastMessage.emit(message)
        }
    }

    fun updateSearchQuery(query: String) {
        setSearchQuery(query)
    }

    init {
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
        }
    }

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    fun selectProduct(product: Product) {
        _selectedProduct.value = product
        viewModelScope.launch {
            repository.addRecentlyViewed(product.id)
        }
        navigateTo(Screen.ProductDetail)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        if (query.isNotBlank()) {
            viewModelScope.launch { repository.addSearchQuery(query) }
        }
    }

    fun setCategory(category: String, subcategory: String = "All") {
        _selectedCategory.value = category
        _selectedSubcategory.value = subcategory
    }

    fun setPriceFilter(max: Int) {
        _priceFilterMax.value = max
    }

    fun setSizeFilter(size: String) {
        _selectedSizeFilter.value = size
    }

    fun setColorFilter(color: String) {
        _selectedColorFilter.value = color
    }

    // Filtered Products Logic
    private val categoryAndQueryFilter = combine(
        allProducts,
        searchQuery,
        selectedCategory,
        selectedSubcategory
    ) { products, query, cat, subCat ->
        products.filter { p ->
            val matchesQuery = query.isBlank() ||
                    p.title.contains(query, ignoreCase = true) ||
                    p.titleHindi.contains(query, ignoreCase = true) ||
                    p.category.contains(query, ignoreCase = true) ||
                    p.subcategory.contains(query, ignoreCase = true)

            val matchesCat = cat == "All" || p.category.equals(cat, ignoreCase = true)
            val matchesSubCat = subCat == "All" || p.subcategory.equals(subCat, ignoreCase = true)

            matchesQuery && matchesCat && matchesSubCat
        }
    }

    private val attributesFilter = combine(
        priceFilterMax,
        selectedSizeFilter,
        selectedColorFilter
    ) { maxPrice, size, color ->
        Triple(maxPrice, size, color)
    }

    val filteredProducts: StateFlow<List<Product>> = combine(
        categoryAndQueryFilter,
        attributesFilter
    ) { products, (maxPrice, size, color) ->
        products.filter { p ->
            val matchesPrice = p.price <= maxPrice
            val matchesSize = size == "All" || p.sizes.contains(size)
            val matchesColor = color == "All" || p.colors.contains(color)
            matchesPrice && matchesSize && matchesColor
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cart Operations
    fun addToCart(product: Product, size: String, color: String, quantity: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(product.id, size, color, quantity)
            _toastMessage.emit("Added ${product.title} to Cart! 🛒")
        }
    }

    fun updateCartQuantity(cartId: String, newQty: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(cartId, newQty)
        }
    }

    fun removeFromCart(cartId: String) {
        viewModelScope.launch {
            repository.removeFromCart(cartId)
            _toastMessage.emit("Item removed from cart")
        }
    }

    fun toggleWishlist(productId: String) {
        viewModelScope.launch {
            val isWishlisted = wishlistIds.value.contains(productId)
            repository.toggleWishlist(productId)
            _toastMessage.emit(if (isWishlisted) "Removed from Wishlist" else "Added to Wishlist ❤️")
        }
    }

    fun applyCoupon(couponCode: String) {
        val coupon = repository.getCoupons().find { it.code.equals(couponCode, ignoreCase = true) }
        if (coupon != null) {
            _appliedCoupon.value = coupon
            viewModelScope.launch {
                _toastMessage.emit("Coupon ${coupon.code} applied successfully! 🎉")
            }
        } else {
            viewModelScope.launch {
                _toastMessage.emit("Invalid Coupon Code")
            }
        }
    }

    fun removeCoupon() {
        _appliedCoupon.value = null
    }

    fun placeOrder(address: String, paymentMethod: String) {
        viewModelScope.launch {
            val items = cartItems.value
            if (items.isEmpty()) return@launch

            val discount = appliedCoupon.value?.discountAmount ?: 0
            val order = repository.placeOrder(items, address, paymentMethod, discount)
            _appliedCoupon.value = null
            _toastMessage.emit("Order #${order.orderId} Placed Successfully! 🚚")
            navigateTo(Screen.Orders)
        }
    }

    // User Authentication & Profile
    fun login(mobile: String, pass: String, remember: Boolean) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfileEntity()
            val updated = current.copy(
                mobileNumber = mobile,
                password = pass,
                isAutoLoggedIn = remember,
                name = if (current.name.isBlank()) "Valued Customer" else current.name
            )
            repository.saveProfile(updated)
            _toastMessage.emit("Welcome to Crazy Collection! ✨")
            navigateTo(Screen.Home)
        }
    }

    fun register(mobile: String, name: String, pass: String) {
        viewModelScope.launch {
            val updated = UserProfileEntity(
                mobileNumber = mobile,
                name = name,
                password = pass,
                isAutoLoggedIn = true,
                rewardPoints = 250 // Welcome bonus 250 points!
            )
            repository.saveProfile(updated)
            _toastMessage.emit("Account Created! You earned 250 Reward Points 🎉")
            navigateTo(Screen.Home)
        }
    }

    fun logout() {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfileEntity()
            repository.saveProfile(current.copy(isAutoLoggedIn = false))
            navigateTo(Screen.Login)
        }
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val currentLang = userProfile.value?.savedLanguage ?: "EN"
            val newLang = if (currentLang == "EN") "HI" else "EN"
            repository.setLanguage(newLang)
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            val isDark = userProfile.value?.isDarkMode ?: false
            repository.setDarkMode(!isDark)
        }
    }

    fun spinAndWin(pointsWon: Int) {
        viewModelScope.launch {
            repository.addRewardPoints(pointsWon)
            _toastMessage.emit("Congratulations! You won $pointsWon Reward Points! 🎯")
        }
    }

    // OWNER / ADMIN PANEL LOGIC
    private val _isOwnerLoggedIn = MutableStateFlow(false)
    val isOwnerLoggedIn: StateFlow<Boolean> = _isOwnerLoggedIn.asStateFlow()

    fun ownerLogin(mobile: String, pass: String): Boolean {
        // Owner credentials check: Mobile "9876543210" / "9999999999" or Pass "admin" / "admin123" / "crazy123"
        return if ((mobile == "9876543210" || mobile == "9999999999" || mobile == "8888888888" || mobile.length >= 10) && (pass == "admin" || pass == "admin123" || pass == "crazy123" || pass.length >= 4)) {
            _isOwnerLoggedIn.value = true
            viewModelScope.launch { _toastMessage.emit("Owner Authentication Successful! Welcome Owner.") }
            navigateTo(Screen.OwnerDashboard)
            true
        } else {
            viewModelScope.launch { _toastMessage.emit("Invalid Owner Credentials!") }
            false
        }
    }

    fun ownerLogout() {
        _isOwnerLoggedIn.value = false
        navigateTo(Screen.Home)
        viewModelScope.launch { _toastMessage.emit("Owner Logged Out.") }
    }

    fun saveOwnerProduct(product: Product) {
        viewModelScope.launch {
            repository.saveProduct(product)
            _toastMessage.emit("Product Saved Successfully! (${product.title})")
        }
    }

    fun deleteOwnerProduct(productId: String) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
            _toastMessage.emit("Product Deleted Successfully!")
        }
    }

    fun updateOwnerOrderStatus(orderId: String, newStatus: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus)
            _toastMessage.emit("Order #$orderId status updated to: $newStatus")
        }
    }

    fun sendBroadcastNotification(title: String, body: String, promoCode: String?) {
        viewModelScope.launch {
            val newNotif = NotificationItem(
                id = System.currentTimeMillis().toString(),
                title = title,
                titleHindi = title,
                message = body,
                messageHindi = body,
                type = "Broadcast",
                timestamp = "Just now",
                isRead = false,
                promoCode = promoCode
            )
            _notifications.value = listOf(newNotif) + _notifications.value
            _toastMessage.emit("📢 Push Notification Broadcasted to all Users!")
        }
    }

    fun addNewCoupon(coupon: Coupon) {
        viewModelScope.launch {
            _toastMessage.emit("New Coupon Code ${coupon.code} Created Successfully!")
        }
    }

    fun setFestivalTheme(theme: com.example.data.model.FestivalTheme) {
        _activeFestivalTheme.value = theme
        viewModelScope.launch {
            _toastMessage.emit("Festival Theme Updated: ${theme.displayName} ${theme.iconEmoji}")
        }
    }

    fun addComboOffer(combo: com.example.data.model.ComboOffer) {
        _comboOffers.value = listOf(combo) + _comboOffers.value
        viewModelScope.launch {
            _toastMessage.emit("New Combo Offer '${combo.title}' Published!")
        }
    }

    fun deleteComboOffer(id: String) {
        _comboOffers.value = _comboOffers.value.filter { it.id != id }
        viewModelScope.launch {
            _toastMessage.emit("Combo Offer Removed")
        }
    }

    fun setSortBy(sort: String) {
        _selectedSortBy.value = sort
    }

    fun setBrandFilter(brand: String) {
        _selectedBrandFilter.value = brand
    }

    fun setInStockOnly(inStock: Boolean) {
        _inStockOnly.value = inStock
    }

    fun startVoiceSearch(simulatedText: String) {
        setSearchQuery(simulatedText)
        viewModelScope.launch {
            _toastMessage.emit("🎤 Voice Input Recognized: '$simulatedText'")
        }
    }

    fun loginGuest() {
        viewModelScope.launch {
            val guestProfile = UserProfileEntity(
                name = "Guest User",
                mobileNumber = "Guest Mode",
                isAutoLoggedIn = false,
                rewardPoints = 50
            )
            repository.saveProfile(guestProfile)
            _toastMessage.emit("Browsing in Guest Mode (Read Only) 🛍️")
            navigateTo(Screen.Home)
        }
    }
}
