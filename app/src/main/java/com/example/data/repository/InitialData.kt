package com.example.data.repository

import com.example.data.model.Coupon
import com.example.data.model.CustomerReview
import com.example.data.model.Product

object InitialData {
    val sampleProducts = listOf(
        // WOMEN - Kurti, Saree, Lehenga, Night Suit, Accessories
        Product(
            id = "w1",
            title = "Designer Silk Anarkali Kurti Set",
            titleHindi = "डिजाइनर सिल्क अनारकली कुर्ती सेट",
            category = "Women",
            subcategory = "Kurti",
            price = 1299,
            originalPrice = 2499,
            discountPercent = 48,
            rating = 4.8f,
            reviewCount = 142,
            colorHex = "#800020", // Burgundy
            description = "Premium georgette embroidered Anarkali kurti with matching dupatta. Perfect for festivals and weddings in Chhata.",
            descriptionHindi = "प्रीमियम जॉर्जेट एम्ब्रॉयडर्ड अनारकली कुर्ती दुपट्टे के साथ। त्यौहारों और शादियों के लिए उत्तम।",
            sizes = listOf("S", "M", "L", "XL", "XXL"),
            colors = listOf("Burgundy", "Royal Blue", "Emerald Green"),
            isBestSeller = true,
            isTrending = true,
            isNewArrival = true
        ),
        Product(
            id = "w2",
            title = "Banarasi Silk Saree with Zari Border",
            titleHindi = "बनारसी सिल्क साड़ी जरी बॉर्डर के साथ",
            category = "Women",
            subcategory = "Saree",
            price = 2199,
            originalPrice = 4500,
            discountPercent = 51,
            rating = 4.9f,
            reviewCount = 98,
            colorHex = "#FFD700", // Gold
            description = "Traditional rich woven Banarasi silk saree with gold zari palla. Includes unstitched blouse piece.",
            descriptionHindi = "पारंपरिक बनारसी सिल्क साड़ी गोल्ड जरी वर्क के साथ। ब्लाउज पीस शामिल।",
            sizes = listOf("Free Size"),
            colors = listOf("Gold Crimson", "Maroon", "Mustard Yellow"),
            isBestSeller = true,
            isFlashSale = true
        ),
        Product(
            id = "w3",
            title = "Bridal Heavy Embroidered Lehenga Choli",
            titleHindi = "ब्राइडल हैवी एम्ब्रॉयडर्ड लहंगा चोली",
            category = "Women",
            subcategory = "Lehenga",
            price = 4999,
            originalPrice = 9999,
            discountPercent = 50,
            rating = 4.9f,
            reviewCount = 64,
            colorHex = "#C41E3A", // Velvet Red
            description = "Exquisite bridal lehenga with intricate sequin and zari embroidery work.",
            descriptionHindi = "शानदार ब्राइडल लहंगा मखमली फ़ैब्रिक और जरी कढ़ाई के साथ।",
            sizes = listOf("Semi-Stitched"),
            colors = listOf("Royal Red", "Deep Maroon", "Wine"),
            isTrending = true
        ),
        Product(
            id = "w4",
            title = "Soft Satin Print Night Suit Set",
            titleHindi = "सॉफ्ट सैटिन प्रिंटेड नाइट सूट सेट",
            category = "Women",
            subcategory = "Night Suit",
            price = 699,
            originalPrice = 1299,
            discountPercent = 46,
            rating = 4.6f,
            reviewCount = 82,
            colorHex = "#FFB6C1", // Light Pink
            description = "Ultra comfortable and smooth satin fabric 2-piece lounge night suit.",
            descriptionHindi = "अत्यंत आरामदायक और मुलायम सैटिन नाइट सूट 2-पीस सेट।",
            sizes = listOf("M", "L", "XL"),
            colors = listOf("Pink", "Navy Blue", "Peach"),
            isFlashSale = true
        ),

        // MEN - Shirts, T-Shirts, Jeans, Blazer, Cargo, Track Pants
        Product(
            id = "m1",
            title = "Premium Cotton Slim Fit Formal Shirt",
            titleHindi = "प्रीमियम कॉटन स्लिम फिट फॉर्मल शर्ट",
            category = "Men",
            subcategory = "Shirts",
            price = 799,
            originalPrice = 1499,
            discountPercent = 46,
            rating = 4.7f,
            reviewCount = 210,
            colorHex = "#1E3A8A", // Deep Blue
            description = "100% breathable pure cotton crisp button-down formal shirt for office and occasions.",
            descriptionHindi = "100% शुद्ध सूती फॉर्मल शर्ट, ऑफिस और खास मौकों के लिए उत्तम।",
            sizes = listOf("38", "40", "42", "44"),
            colors = listOf("White", "Sky Blue", "Dark Navy"),
            isBestSeller = true,
            isNewArrival = true
        ),
        Product(
            id = "m2",
            title = "Oversized Pure Cotton Graphic T-Shirt",
            titleHindi = "ओवरसाइज़्ड प्योर कॉटन ग्राफिक टी-शर्ट",
            category = "Men",
            subcategory = "T-Shirts",
            price = 499,
            originalPrice = 999,
            discountPercent = 50,
            rating = 4.8f,
            reviewCount = 315,
            colorHex = "#262626", // Jet Black
            description = "Trendy heavy cotton streetwear oversized graphic tee.",
            descriptionHindi = "ट्रेंडी हैवी कॉटन स्ट्रीटवियर ओवरसाइज़्ड ग्राफिक टी-शर्ट।",
            sizes = listOf("S", "M", "L", "XL"),
            colors = listOf("Black", "Beige", "Olive"),
            isTrending = true,
            isFlashSale = true
        ),
        Product(
            id = "m3",
            title = "Stretchable Dark Blue Denim Jeans",
            titleHindi = "स्ट्रैचेबल डार्क ब्लू डेनिम जींस",
            category = "Men",
            subcategory = "Jeans",
            price = 999,
            originalPrice = 1999,
            discountPercent = 50,
            rating = 4.7f,
            reviewCount = 188,
            colorHex = "#1C2833", // Dark Indigo
            description = "Durable stretch Denim jeans with modern tapered fit.",
            descriptionHindi = "टिकाऊ स्ट्रैचेबल डेनिम जींस, मॉडर्न स्लिम फिट के साथ।",
            sizes = listOf("28", "30", "32", "34", "36"),
            colors = listOf("Dark Blue", "Light Fade", "Charcoal Black"),
            isBestSeller = true
        ),
        Product(
            id = "m4",
            title = "6-Pocket Tactical Cargo Track Pants",
            titleHindi = "6-पॉकेट टैक्टिकल कार्गो ट्रैक पैंट",
            category = "Men",
            subcategory = "Cargo",
            price = 849,
            originalPrice = 1699,
            discountPercent = 50,
            rating = 4.6f,
            reviewCount = 112,
            colorHex = "#3B5323", // Army Green
            description = "Comfortable stretch twill cargo pants with deep utility pockets.",
            descriptionHindi = "आरामदायक कॉटन कार्गो पैंट 6 गहरे पॉकेट के साथ।",
            sizes = listOf("M", "L", "XL", "XXL"),
            colors = listOf("Army Green", "Black", "Khaki"),
            isTrending = true
        ),
        Product(
            id = "m5",
            title = "Royal Velvet Partywear Tuxedo Blazer",
            titleHindi = "रॉयल वेलवेट पार्टीवेयर ब्लेज़र",
            category = "Men",
            subcategory = "Blazer",
            price = 2999,
            originalPrice = 5999,
            discountPercent = 50,
            rating = 4.9f,
            reviewCount = 76,
            colorHex = "#0B0C10", // Black Velvet
            description = "Luxury tailored fit velvet tuxedo blazer with satin lapel collar.",
            descriptionHindi = "लक्जरी वेलवेट पार्टीवेयर ब्लेज़र, शादी और पार्टी के लिए।",
            sizes = listOf("38", "40", "42", "44"),
            colors = listOf("Black", "Maroon", "Midnight Blue"),
            isNewArrival = true
        ),
        Product(
            id = "m6",
            title = "Dry-Fit Athletic Track Suit Set",
            titleHindi = "ड्राई-फिट एथलेटिक ट्रैक सूट सेट",
            category = "Men",
            subcategory = "Track Pants",
            price = 1199,
            originalPrice = 2299,
            discountPercent = 48,
            rating = 4.7f,
            reviewCount = 94,
            colorHex = "#34495E", // Slate Grey
            description = "Lightweight quick-dry zippered track jacket and track pants set.",
            descriptionHindi = "हल्का ड्राई-फिट ट्रैक सूट सेट जिम और रनिंग के लिए।",
            sizes = listOf("M", "L", "XL", "XXL"),
            colors = listOf("Grey", "Navy", "Black"),
            isFlashSale = true
        ),

        // KIDS - Kids Fashion, Shoes
        Product(
            id = "k1",
            title = "Kids Festive Sherwani Kurta Pyjama",
            titleHindi = "बच्चों का फेस्टिव शेरवानी कुर्ता पाजामा",
            category = "Kids",
            subcategory = "Kids Fashion",
            price = 899,
            originalPrice = 1799,
            discountPercent = 50,
            rating = 4.8f,
            reviewCount = 104,
            colorHex = "#DAA520", // Golden Yellow
            description = "Cute silk blended festive kurta pyjama with embroidered Modi jacket.",
            descriptionHindi = "बच्चों के लिए सुंदर सिल्क कुर्ता पाजामा मोदी जैकेट के साथ।",
            sizes = listOf("2-3 Yrs", "4-5 Yrs", "6-7 Yrs", "8-9 Yrs"),
            colors = listOf("Gold Cream", "Red Gold", "Blue Silver"),
            isBestSeller = true,
            isNewArrival = true
        ),
        Product(
            id = "k2",
            title = "Kids Light Up Sneaker Shoes",
            titleHindi = "बच्चों के लिए एलईडी लाइट शूज",
            category = "Kids",
            subcategory = "Shoes",
            price = 649,
            originalPrice = 1299,
            discountPercent = 50,
            rating = 4.7f,
            reviewCount = 88,
            colorHex = "#FF4500", // Orange Red
            description = "Fun rechargeable LED flashing light casual sneakers for boys and girls.",
            descriptionHindi = "बच्चों के लिए मजेदार लाइट वाले आरामदायक शूज।",
            sizes = listOf("Size 5", "Size 6", "Size 7", "Size 8"),
            colors = listOf("Red Blue", "Pink White", "Black Gold"),
            isTrending = true
        ),

        // FOOTWEAR & ACCESSORIES - Shoes, Sandals, Slippers, Belts, Wallets, Perfumes
        Product(
            id = "f1",
            title = "Air Cushion Casual Sports Running Shoes",
            titleHindi = "एयर कुशन स्पोर्ट्स रनिंग शूज",
            category = "Men",
            subcategory = "Shoes",
            price = 1199,
            originalPrice = 2499,
            discountPercent = 52,
            rating = 4.8f,
            reviewCount = 230,
            colorHex = "#111111", // Black
            description = "Ultra comfortable shock absorbing air sole sneakers for workout and daily wear.",
            descriptionHindi = "अत्यंत आरामदायक एयर सोल स्पोर्ट्स शूज रोजाना उपयोग के लिए।",
            sizes = listOf("6", "7", "8", "9", "10"),
            colors = listOf("Black Gold", "Grey White", "Navy Blue"),
            isBestSeller = true
        ),
        Product(
            id = "a1",
            title = "Genuine Leather Belt & Wallet Gift Combo",
            titleHindi = "असली लेदर बेल्ट और वॉलेट कॉम्बो",
            category = "Accessories",
            subcategory = "Wallets",
            price = 599,
            originalPrice = 1299,
            discountPercent = 54,
            rating = 4.9f,
            reviewCount = 175,
            colorHex = "#5C4033", // Brown
            description = "Premium top-grain leather reversible buckle belt and RFID blocking bi-fold wallet.",
            descriptionHindi = "प्रीमियम असली लेदर बेल्ट और पर्स का शानदार कॉम्बो बॉक्स।",
            sizes = listOf("Universal"),
            colors = listOf("Dark Brown", "Classic Black"),
            isBestSeller = true,
            isFlashSale = true
        ),
        Product(
            id = "a2",
            title = "Crazy Gold Long Lasting Unisex Perfume (100ml)",
            titleHindi = "क्रेजी गोल्ड लॉन्ग लास्टिंग परफ्यूम (100ml)",
            category = "Accessories",
            subcategory = "Perfumes",
            price = 499,
            originalPrice = 999,
            discountPercent = 50,
            rating = 4.9f,
            reviewCount = 289,
            colorHex = "#D4AF37",
            description = "Luxury signature French fragrance with amber, oud, and sandalwood note notes. Stays fresh up to 24 hours.",
            descriptionHindi = "24 घंटे तक ताजा रहने वाली प्रीमियम लग्जरी खुशबू।",
            sizes = listOf("100ml"),
            colors = listOf("Gold Bottle"),
            isBestSeller = true,
            isTrending = true
        )
    )

    val coupons = listOf(
        Coupon(
            code = "CRAZY100",
            discountAmount = 100,
            minOrderValue = 999,
            description = "Flat ₹100 OFF on orders above ₹999",
            descriptionHindi = "₹999 से अधिक के ऑर्डर पर फ्लैट ₹100 की छूट"
        ),
        Coupon(
            code = "CHHATA200",
            discountAmount = 200,
            minOrderValue = 1999,
            description = "Special ₹200 OFF for local Chhata customers",
            descriptionHindi = "छाता ग्राहकों के लिए विशेष ₹200 की छूट"
        ),
        Coupon(
            code = "FESTIVE15",
            discountAmount = 150,
            minOrderValue = 1499,
            description = "Festive Season Discount on clothing",
            descriptionHindi = "त्योहारों के मौसम में कपड़ों पर विशेष छूट"
        )
    )

    val customerReviews = listOf(
        CustomerReview(
            id = "r1",
            name = "Ramesh Agrawal",
            location = "Goverdhan Chauraha, Mathura",
            rating = 5,
            comment = "Best clothing store in Chhata and Mathura! Clothes quality is premium and price is very reasonable.",
            commentHindi = "गोवर्धन चौराहा मथुरा की सबसे बढ़िया दुकान! कपड़े का कपड़ा बहुत बढ़िया है।",
            date = "Yesterday"
        ),
        CustomerReview(
            id = "r2",
            name = "Pooja Sharma",
            location = "Tehsil Chhata, Mathura",
            rating = 5,
            comment = "Delivered to Dharmshala Wali Gali within 2 hours! Free delivery service is super helpful.",
            commentHindi = "केवल 2 घंटे में होम डिलीवरी मिल गई। सर्विस बहुत ही अच्छी है।",
            date = "2 days ago"
        ),
        CustomerReview(
            id = "r3",
            name = "Sanjay Verma",
            location = "Dharmshala Wali Gali",
            rating = 5,
            comment = "The Crazy AI chatbot gave me great recommendation for Kurti gift. My wife loved it!",
            commentHindi = "क्रेजी AI चैटबॉट ने मुझे सही सलाह दी। बहुत ही शानदार ऐप है।",
            date = "3 days ago"
        )
    )
}
