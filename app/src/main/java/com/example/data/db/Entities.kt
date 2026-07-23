package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val title: String,
    val titleHindi: String,
    val category: String, // Men, Women, Kids, Accessories
    val subcategory: String, // Shirts, Kurti, Saree, Shoes, Jeans, etc.
    val price: Int,
    val originalPrice: Int,
    val discountPercent: Int,
    val rating: Float,
    val reviewCount: Int,
    val colorHex: String,
    val description: String,
    val descriptionHindi: String,
    val sizes: String, // CSV e.g. "S,M,L,XL,XXL"
    val colors: String, // CSV e.g. "Black,Blue,Gold"
    val isBestSeller: Boolean = false,
    val isTrending: Boolean = false,
    val isNewArrival: Boolean = false,
    val isFlashSale: Boolean = false,
    val brand: String = "Crazy Collection"
)

@Entity(tableName = "cart_items")
data class CartEntity(
    @PrimaryKey val id: String, // productId_size_color
    val productId: String,
    val selectedSize: String,
    val selectedColor: String,
    val quantity: Int
)

@Entity(tableName = "wishlist_items")
data class WishlistEntity(
    @PrimaryKey val productId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val timestamp: Long = System.currentTimeMillis(),
    val totalAmount: Int,
    val deliveryFee: Int,
    val deliveryAddress: String,
    val paymentMethod: String,
    val status: String, // Processing, Confirmed, Out for Delivery, Delivered
    val itemsSummary: String
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val mobileNumber: String = "",
    val name: String = "",
    val password: String = "",
    val address: String = "",
    val landmark: String = "",
    val pincode: String = "281401",
    val isAutoLoggedIn: Boolean = false,
    val savedLanguage: String = "EN", // "EN" or "HI"
    val rewardPoints: Int = 250,
    val isDarkMode: Boolean = false
)

@Entity(tableName = "recently_viewed")
data class RecentlyViewedEntity(
    @PrimaryKey val productId: String,
    val viewedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val query: String,
    val searchedAt: Long = System.currentTimeMillis()
)
