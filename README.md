# Crazy Collection – Ultra Master Application

**Crazy Collection** is a production-ready, full-stack Android & Mobile E-Commerce solution designed specifically for fashion, ethnic wear, and local retail stores (Mathura, UP). Built with modern Jetpack Compose, Kotlin, Coroutines, Room Database, and full Firebase Cloud Integration architecture.

---

## 🌟 Key System Architecture & Features

### 1. Customer Shopping Experience
* **Dynamic Product Catalog**: Ethnic wear, sarees, kurtis, western wear, kids' collections, and seasonal festive banners with instant search and voice search support.
* **Smart Category & Subcategory Filtering**: Fast sorting by price, popularity, and stock status.
* **Wishlist & Cart Management**: Instant cart additions, quantity modifiers, coupon code application, and coin discount redemptions.
* **Flexible Checkout & COD Advance**:
  * 20% Advance Payment for Cash on Delivery (COD) orders with remaining balance tracking.
  * Choice between **🛵 Local Home Delivery (0–5 KM)** and **🏪 Store Pickup**.
  * Dynamic delivery charge calculation (0–3 KM = ₹30, 3–5 KM = ₹50, Minimum Order = ₹299).
* **4-Digit Code Verification**: Secure delivery and pickup completion requiring verification codes (e.g. `5123` / `8492`).
* **2-Day Easy Returns**: Photo upload proof requests, status tracking, and refund approvals.
* **Gamified Loyalty System**:
  * **Reward Coins**: Earn 100 Coins on Store Pickup, 50 Coins on Home Delivery, and 100 Coins per Referral.
  * **Spin & Win**: Daily spin wheel with probabilities yielding 5 to 1,000 Coins.
  * **Refer & Earn**: Referral code sharing and anti-fraud referral tracking.
* **Crazy AI Assistant**: Multilingual (Hindi & English) AI Chatbot trained on store timings, location, active offers, reward rules, return policy, and order tracking.

---

### 2. Comprehensive Owner Control Panel
* **Metrics & Analytics Dashboard**: Today's sales, weekly/monthly revenue, total customer count, repeat order rates, and low stock alerts.
* **Product Management**: Full CRUD operations for products, stock status toggles, size options, and price controls.
* **Order Management**: 11 order tabs (*New, Pending, Confirmed, Packing, Ready, Out for Delivery, Delivered, Cancelled, Returned, Refunded*), with direct customer call, WhatsApp chat, Google Maps navigation, and code verification.
* **Delivery & Pickup Rules Engine**: Radius limits, distance fee thresholds, and coin reward adjustments.
* **Returns & Refunds Approval**: Approve/reject returns, inspect customer proof photos, and issue refunds.
* **Discounts, Coupons & Offers**: Create flat/percentage coupons, festive offers, and limited-time banners.
* **Broadcast Push Notifications**: Send instant, scheduled, flash sale, and new collection launch alerts.
* **Store & Social Settings**: Update store address, working hours, support contact numbers, Google Maps URL, Instagram, Facebook, YouTube, and WhatsApp links.
* **Crazy AI Admin Control**: Train AI prompts, greeting messages, active festival alerts, and FAQs.
* **Firestore Database Inspector**: Real-time inspection of all 26 Firestore database collections.
* **Reports, Analytics & Backup**: Download PDF sales reports, export CSV logs, and perform full JSON database backup/restore.

---

## 📁 Project Directory Structure

```
app/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/example/
│       │       ├── CrazyCollectionApp.kt          # Application Context & Room DB Initializer
│       │       ├── MainActivity.kt                # Jetpack Compose Host & Root Navigation
│       │       ├── data/
│       │       │   ├── db/
│       │       │   │   ├── AppDatabase.kt         # Room Persistence Database
│       │       │   │   ├── Daos.kt                # DAOs for Products, Orders, Cart, Coupons, Wishlist
│       │       │   │   └── Entities.kt            # Room Entities & Data Models
│       │       │   └── model/
│       │       │       └── Models.kt              # Core Data Models & Sealed States
│       │       ├── ui/
│       │       │   ├── components/            # Reusable UI Components (Logo, Badges, Search)
│       │       │   ├── screens/
│       │       │   │   ├── CustomerScreens.kt     # Catalog, Product Detail, Cart, Checkout, Profile
│       │       │   │   ├── ExtraCustomerScreens.kt# Spin & Win, Referrals, Rewards, Crazy AI Chatbot
│       │       │   │   └── OwnerScreens.kt        # 14 Owner Panel Tabs & Dialogs
│       │       │   ├── theme/                     # Color Scheme, Gold Accent, Typography
│       │       │   └── viewmodel/
│       │       │       └── MainViewModel.kt       # ViewModel & MVI State Management
│       └── res/
│           ├── values/
│           │   ├── strings.xml                    # App Name & Launcher Resource
│           │   ├── colors.xml
│           │   └── themes.xml
│           └── xml/
└── build.gradle.kts
```

---

## 🔥 Cloud Firestore Database Architecture (26 Collections)

The application communicates with Google Cloud Firestore utilizing role-based security rules across 26 collections:

1. `users` – Customer profile documents, mobile numbers, and addresses.
2. `admins` – Owner credentials & access privilege metadata.
3. `products` – Complete apparel catalog, pricing, and stock status.
4. `categories` – Apparel categories (Men, Women, Kids, Festive, Saree, Kurti).
5. `orders` – Customer order history and COD advance status.
6. `order_items` – Order itemized breakdown.
7. `cart` – Active customer shopping carts.
8. `wishlist` – Customer wishlist collections.
9. `addresses` – Customer saved delivery addresses.
10. `reviews` – Customer product ratings and feedback.
11. `ratings` – Overall store ratings.
12. `coins` – Customer loyalty reward coin balances.
13. `coin_history` – Coin earn/spend transaction logs.
14. `referrals` – Referral codes and successful invite records.
15. `spin_history` – Daily Spin & Win wheel claims.
16. `coupons` – Active discount and festival promo codes.
17. `notifications` – Broadcast push notification history.
18. `offers` – Flash sale banners and carousel cards.
19. `banners` – Home screen carousel graphics.
20. `delivery` – Delivery radius (5 KM) and distance fee config rules.
21. `returns` – Customer return requests and photo proof logs.
22. `chatbot` – Crazy AI assistant training prompts and FAQ rules.
23. `support` – Customer support tickets and inquiries.
24. `store_settings` – Store address, timings, support numbers, and policies.
25. `social_links` – Instagram, WhatsApp, Facebook, YouTube, and Maps links.
26. `analytics` – Daily, weekly, and monthly revenue performance analytics.

---

## 🔒 Firestore Security Rules Reference

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    // Helper functions
    function isAuthenticated() {
      return request.auth != null;
    }
    function isOwner() {
      return isAuthenticated() &&
             exists(/databases/$(database)/documents/admins/$(request.auth.uid));
    }
    function isSelf(userId) {
      return isAuthenticated() && request.auth.uid == userId;
    }

    // Public Read Collections (Products, Categories, Offers, Store Settings)
    match /products/{productId} {
      allow read: if true;
      allow write: if isOwner();
    }
    match /categories/{categoryId} {
      allow read: if true;
      allow write: if isOwner();
    }
    match /offers/{offerId} {
      allow read: if true;
      allow write: if isOwner();
    }
    match /banners/{bannerId} {
      allow read: if true;
      allow write: if isOwner();
    }
    match /coupons/{couponId} {
      allow read: if true;
      allow write: if isOwner();
    }
    match /store_settings/{settingId} {
      allow read: if true;
      allow write: if isOwner();
    }
    match /social_links/{linkId} {
      allow read: if true;
      allow write: if isOwner();
    }
    match /delivery/{deliveryId} {
      allow read: if true;
      allow write: if isOwner();
    }
    match /chatbot/{faqId} {
      allow read: if true;
      allow write: if isOwner();
    }

    // Customer Private Data (Users, Cart, Wishlist, Coins, Orders)
    match /users/{userId} {
      allow read, write: if isSelf(userId) || isOwner();
    }
    match /cart/{cartId} {
      allow read, write: if isAuthenticated() && resource.data.userId == request.auth.uid;
    }
    match /wishlist/{wishlistId} {
      allow read, write: if isAuthenticated() && resource.data.userId == request.auth.uid;
    }
    match /orders/{orderId} {
      allow create: if isAuthenticated();
      allow read: if isAuthenticated() && (resource.data.userId == request.auth.uid || isOwner());
      allow update, delete: if isOwner();
    }
    match /returns/{returnId} {
      allow create, read: if isAuthenticated();
      allow update, delete: if isOwner();
    }

    // Owner Only Collections (Admins, Analytics, Backups, Notifications)
    match /admins/{adminId} {
      allow read, write: if isOwner();
    }
    match /analytics/{analyticsId} {
      allow read, write: if isOwner();
    }
    match /notifications/{notificationId} {
      allow read: if isAuthenticated();
      allow write: if isOwner();
    }
  }
}
```

---

## 🚀 Building & Deployment Instructions

### Prerequisites
1. Android Studio Ladybug / Jellyfish or higher with JDK 17.
2. Android SDK (minSdk: 24, targetSdk: 34, compileSdk: 34).
3. Firebase Project setup with `google-services.json` placed in `/app/`.

### Commands
* **Build Applet / Debug APK**: Run `compile_applet` tool or `./gradlew assembleDebug`
* **Run Local Unit & Robolectric Tests**: `./gradlew :app:testDebugUnitTest`
* **Generate Release APK**: `./gradlew :app:assembleRelease`
* **Generate Release Android App Bundle (AAB)**: `./gradlew :app:bundleRelease`

---

## 🔮 Future Scalability Plan
1. **Multi-Store & Franchising**: Extend `store_settings` to support multi-location inventory.
2. **Razorpay / PhonePe Payment Gateway**: Direct SDK integration for 20% advance or 100% online payment.
3. **Delivery Partner Module**: Dedicated Delivery Boy app with real-time GPS tracking.
4. **GST Billing & Invoicing**: Automated GST tax invoice generation and printing.
5. **Inventory Barcode Scanner**: Camera-based barcode scanning for fast physical stock entry.

---

*Crazy Collection © 2026. Built for Mathura Fashion & Retail.*
