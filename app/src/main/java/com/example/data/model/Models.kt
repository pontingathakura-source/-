package com.example.data.model

import com.example.data.db.CartEntity
import com.example.data.db.OrderEntity
import com.example.data.db.ProductEntity
import com.example.data.db.UserProfileEntity

data class Product(
    val id: String,
    val title: String,
    val titleHindi: String,
    val category: String,
    val subcategory: String,
    val price: Int,
    val originalPrice: Int,
    val discountPercent: Int,
    val rating: Float,
    val reviewCount: Int,
    val colorHex: String,
    val description: String,
    val descriptionHindi: String,
    val sizes: List<String>,
    val colors: List<String>,
    val isBestSeller: Boolean = false,
    val isTrending: Boolean = false,
    val isNewArrival: Boolean = false,
    val isFlashSale: Boolean = false,
    val brand: String = "Crazy Collection",
    val fabric: String = "100% Pure Cotton",
    val stockStatus: String = "In Stock",
    val badge: String = if (isNewArrival) "NEW" else if (isBestSeller) "BEST SELLER" else if (isTrending) "TRENDING" else if (isFlashSale) "HOT DEAL" else "In Stock"
) {
    fun toEntity(): ProductEntity {
        return ProductEntity(
            id = id,
            title = title,
            titleHindi = titleHindi,
            category = category,
            subcategory = subcategory,
            price = price,
            originalPrice = originalPrice,
            discountPercent = discountPercent,
            rating = rating,
            reviewCount = reviewCount,
            colorHex = colorHex,
            description = description,
            descriptionHindi = descriptionHindi,
            sizes = sizes.joinToString(","),
            colors = colors.joinToString(","),
            isBestSeller = isBestSeller,
            isTrending = isTrending,
            isNewArrival = isNewArrival,
            isFlashSale = isFlashSale,
            brand = brand
        )
    }

    companion object {
        fun fromEntity(entity: ProductEntity): Product {
            return Product(
                id = entity.id,
                title = entity.title,
                titleHindi = entity.titleHindi,
                category = entity.category,
                subcategory = entity.subcategory,
                price = entity.price,
                originalPrice = entity.originalPrice,
                discountPercent = entity.discountPercent,
                rating = entity.rating,
                reviewCount = entity.reviewCount,
                colorHex = entity.colorHex,
                description = entity.description,
                descriptionHindi = entity.descriptionHindi,
                sizes = entity.sizes.split(",").map { it.trim() },
                colors = entity.colors.split(",").map { it.trim() },
                isBestSeller = entity.isBestSeller,
                isTrending = entity.isTrending,
                isNewArrival = entity.isNewArrival,
                isFlashSale = entity.isFlashSale,
                brand = entity.brand,
                fabric = "100% Premium Pure Cotton",
                stockStatus = if (entity.isFlashSale) "Limited Stock (Only 3 Left)" else "In Stock",
                badge = if (entity.isNewArrival) "NEW" else if (entity.isBestSeller) "BEST SELLER" else if (entity.isTrending) "TRENDING" else if (entity.isFlashSale) "HOT DEAL" else "POPULAR"
            )
        }
    }
}

data class CartItemDetail(
    val cartEntity: CartEntity,
    val product: Product,
    val isSavedForLater: Boolean = false
)

data class CustomerReview(
    val id: String,
    val name: String,
    val location: String,
    val rating: Int,
    val comment: String,
    val commentHindi: String,
    val date: String,
    val photoUrl: String? = null,
    val videoUrl: String? = null
)

data class Coupon(
    val code: String,
    val discountAmount: Int,
    val minOrderValue: Int,
    val description: String,
    val descriptionHindi: String
)

data class NotificationItem(
    val id: String,
    val title: String,
    val titleHindi: String,
    val message: String,
    val messageHindi: String,
    val type: String, // "New Collection", "Festival Offer", "Order Update", "Delivery Update", "Coupon", "Broadcast", "Reward Update", "Spin Reminder"
    val timestamp: String,
    var isRead: Boolean = false,
    val promoCode: String? = null
)

data class ReferralHistoryItem(
    val referredName: String,
    val date: String,
    val coinsEarned: Int
)

data class ReferralInfo(
    val referralCode: String = "CRAZY-MTR-789",
    val shareUrl: String = "https://crazycollection.in/ref/CRAZY-MTR-789",
    val totalReferrals: Int = 3,
    val totalCoinsEarned: Int = 300,
    val referralHistory: List<ReferralHistoryItem> = listOf(
        ReferralHistoryItem("Ramesh Agarwal (Mathura)", "12 Jul 2026", 100),
        ReferralHistoryItem("Pooja Sharma (Tehsil Chhata)", "15 Jul 2026", 100),
        ReferralHistoryItem("Sanjay Verma (Goverdhan)", "20 Jul 2026", 100)
    )
)

data class CoinHistoryItem(
    val title: String,
    val date: String,
    val amount: Int,
    val isEarned: Boolean
)

data class ComboOffer(
    val id: String,
    val title: String,
    val titleHindi: String,
    val comboType: String, // "Buy 2 Shirts", "Buy 3 T-Shirts", "Family Combo", "Couple Combo", "Festival Combo", "Kids Combo", "Wedding Combo"
    val offerPrice: Int,
    val originalPrice: Int,
    val savingsPercent: Int,
    val itemsDescription: String,
    val itemsDescriptionHindi: String,
    val validTill: String = "Limited Period Offer",
    val imageUrl: String = "combo_banner.jpg"
)

enum class FestivalTheme(
    val displayName: String,
    val bannerText: String,
    val iconEmoji: String,
    val primaryColorHex: Long
) {
    Normal("Normal Store Theme", "Crazy Collection • Chhata Luxury Store", "✨", 0xFFD4AF37),
    RakshaBandhan("Raksha Bandhan", "🎀 Special Rakhi Gift Packs & Designer Suits!", "🎀", 0xFFFF4D6D),
    Janmashtami("Janmashtami", "🪶 Kanha Special Festive Dhoti & Silk Sarees!", "🪶", 0xFF1D3557),
    Diwali("Diwali Grand Sale", "🪔 Deepawali Royal Silk Sarees & Sherwanis!", "🪔", 0xFFE76F51),
    Holi("Holi Special", "🎨 Colorful Holi Casual Cotton & White Suits!", "🎨", 0xFF2A9D8F),
    Eid("Eid Mubarak", "🌙 Festival Kurta Pyjama & Designer Anarkali!", "🌙", 0xFF06D6A0),
    Christmas("Christmas", "🎄 Winter Warm Jackets & Party Blazers!", "🎄", 0xFFD62828),
    NewYear("New Year Party", "🥳 Happy New Year Glamour Partywear!", "🥳", 0xFF7209B7)
}

