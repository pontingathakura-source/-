package com.example.data.repository

import com.example.data.db.*
import com.example.data.model.CartItemDetail
import com.example.data.model.Coupon
import com.example.data.model.CustomerReview
import com.example.data.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class ShopRepository(private val db: AppDatabase) {

    private val productDao = db.productDao()
    private val cartDao = db.cartDao()
    private val wishlistDao = db.wishlistDao()
    private val orderDao = db.orderDao()
    private val userProfileDao = db.userProfileDao()
    private val recentlyViewedDao = db.recentlyViewedDao()
    private val searchHistoryDao = db.searchHistoryDao()

    suspend fun seedDatabaseIfEmpty() {
        val existing = productDao.getAllProducts().first()
        if (existing.isEmpty()) {
            productDao.insertProducts(InitialData.sampleProducts.map { it.toEntity() })
        }
        val profile = userProfileDao.getUserProfile().first()
        if (profile == null) {
            userProfileDao.saveUserProfile(UserProfileEntity())
        }
    }

    val allProducts: Flow<List<Product>> = productDao.getAllProducts().map { list ->
        list.map { Product.fromEntity(it) }
    }

    val bestSellers: Flow<List<Product>> = productDao.getBestSellers().map { list ->
        list.map { Product.fromEntity(it) }
    }

    val trendingProducts: Flow<List<Product>> = productDao.getTrending().map { list ->
        list.map { Product.fromEntity(it) }
    }

    val flashSales: Flow<List<Product>> = productDao.getFlashSales().map { list ->
        list.map { Product.fromEntity(it) }
    }

    suspend fun getProductById(id: String): Product? {
        val entity = productDao.getProductById(id)
        return entity?.let { Product.fromEntity(it) }
    }

    fun getProductsByCategory(category: String): Flow<List<Product>> {
        return if (category.isEmpty() || category.lowercase() == "all") {
            allProducts
        } else {
            productDao.getProductsByCategory(category).map { list ->
                list.map { Product.fromEntity(it) }
            }
        }
    }

    // Cart operations
    val cartItems: Flow<List<CartItemDetail>> = cartDao.getCartItems().map { cartList ->
        cartList.mapNotNull { cartEntity ->
            val productEntity = productDao.getProductById(cartEntity.productId)
            if (productEntity != null) {
                CartItemDetail(cartEntity, Product.fromEntity(productEntity))
            } else null
        }
    }

    suspend fun addToCart(productId: String, size: String, color: String, quantity: Int = 1) {
        val cartId = "${productId}_${size}_$color"
        cartDao.insertCartItem(
            CartEntity(
                id = cartId,
                productId = productId,
                selectedSize = size,
                selectedColor = color,
                quantity = quantity
            )
        )
    }

    suspend fun updateCartQuantity(cartId: String, newQty: Int) {
        if (newQty <= 0) {
            cartDao.deleteCartItem(cartId)
        } else {
            cartDao.updateQuantity(cartId, newQty)
        }
    }

    suspend fun removeFromCart(cartId: String) {
        cartDao.deleteCartItem(cartId)
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }

    // Wishlist operations
    val wishlistProductIds: Flow<List<String>> = wishlistDao.getWishlistItems().map { list ->
        list.map { it.productId }
    }

    suspend fun toggleWishlist(productId: String) {
        val existing = wishlistDao.getWishlistItems().first().find { it.productId == productId }
        if (existing != null) {
            wishlistDao.removeFromWishlist(productId)
        } else {
            wishlistDao.addToWishlist(WishlistEntity(productId))
        }
    }

    // Orders
    val orders: Flow<List<OrderEntity>> = orderDao.getAllOrders()

    suspend fun placeOrder(
        items: List<CartItemDetail>,
        deliveryAddress: String,
        paymentMethod: String,
        discountApplied: Int
    ): OrderEntity {
        val totalProductsPrice = items.sumOf { it.product.price * it.cartEntity.quantity }
        val finalAmount = (totalProductsPrice - discountApplied).coerceAtLeast(0)
        val orderId = "CC-${System.currentTimeMillis().toString().takeLast(6)}"

        val summary = items.joinToString("; ") {
            "${it.product.title} (${it.cartEntity.selectedSize}, ${it.cartEntity.selectedColor}) x${it.cartEntity.quantity}"
        }

        val order = OrderEntity(
            orderId = orderId,
            timestamp = System.currentTimeMillis(),
            totalAmount = finalAmount,
            deliveryFee = 0, // Free 5 KM Delivery
            deliveryAddress = deliveryAddress,
            paymentMethod = paymentMethod,
            status = "Confirmed",
            itemsSummary = summary
        )

        orderDao.insertOrder(order)
        clearCart()
        userProfileDao.addRewardPoints(finalAmount / 10) // 10% cash reward points!
        return order
    }

    // User Profile
    val userProfile: Flow<UserProfileEntity?> = userProfileDao.getUserProfile()

    suspend fun saveProfile(profile: UserProfileEntity) {
        userProfileDao.saveUserProfile(profile)
    }

    suspend fun setLanguage(lang: String) {
        userProfileDao.updateLanguage(lang)
    }

    suspend fun setDarkMode(isDark: Boolean) {
        userProfileDao.updateDarkMode(isDark)
    }

    suspend fun addRewardPoints(points: Int) {
        userProfileDao.addRewardPoints(points)
    }

    // Recently Viewed
    val recentlyViewedProducts: Flow<List<Product>> = recentlyViewedDao.getRecentlyViewed().map { list ->
        list.mapNotNull { item ->
            productDao.getProductById(item.productId)?.let { Product.fromEntity(it) }
        }
    }

    suspend fun addRecentlyViewed(productId: String) {
        recentlyViewedDao.insertRecentlyViewed(
            RecentlyViewedEntity(productId = productId, viewedAt = System.currentTimeMillis())
        )
    }

    // Search History
    val searchHistory: Flow<List<String>> = searchHistoryDao.getSearchHistory().map { list ->
        list.map { it.query }
    }

    suspend fun addSearchQuery(query: String) {
        if (query.isNotBlank()) {
            searchHistoryDao.insertSearchQuery(
                SearchHistoryEntity(query = query.trim(), searchedAt = System.currentTimeMillis())
            )
        }
    }

    suspend fun clearSearchHistory() {
        searchHistoryDao.clearHistory()
    }

    fun getCoupons(): List<Coupon> = InitialData.coupons
    fun getReviews(): List<CustomerReview> = InitialData.customerReviews

    // Owner Operations
    suspend fun saveProduct(product: Product) {
        productDao.insertProduct(product.toEntity())
    }

    suspend fun deleteProduct(productId: String) {
        productDao.deleteProductById(productId)
    }

    suspend fun updateOrderStatus(orderId: String, status: String) {
        orderDao.updateOrderStatus(orderId, status)
    }
}
