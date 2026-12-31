# ShopSphere (v1.1.2)

**Made by [Paras Dhiman](https://github.com/Paras367)** • **Repository:** [github.com/Paras367/ShopSphere](https://github.com/Paras367/ShopSphere)

**ShopSphere** is a modern, native Android **demo storefront** built **just for Kotlin development learning** using **Kotlin**, **Jetpack Compose**, and **Material Design 3**. It features an animated Deep Navy & Electric Blue launch screen, an editorial shopping UI, **100% locally bundled product and banner imagery** (zero external image URLs), full **MVVM** architecture, **Room Database** guest demo persistence, and optional **Firebase Authentication (Google Sign-In)** + **Cloud Firestore** sync.

---

## Key Features

- **Animated Launch Screen**
  - Deep Navy & Electric Blue splash UI with rotating orbital rings, animated brand mark reveal, progress shimmer track, version badge (`1.1.2`), and creator credit.

- **Home Discovery Hub**
  - Editorial brand header, delivery location picker bottom sheet, floating search bar, and animated cart badge.
  - Auto-advancing promotional banner carousel with smooth pill indicators and direct category CTAs.
  - Value assurance strip (Free Delivery, Curated Quality, Easy Returns).
  - Photo-backed **Shop by Category** tiles across all 8 departments (`Electronics`, `Fashion`, `Shoes`, `Beauty`, `Home & Kitchen`, `Sports`, `Accessories`, `Books`).
  - Curated horizontal carousels for **Trending Now**, **Best Sellers**, **Special Discounts**, **Recommended for You**, and **Recently Viewed**.
- **Catalog, Filtering & Search**
  - Toggle between responsive **Grid** and **List** layouts with tactile press animations.
  - Sort by popularity, rating, or price; filter via bottom sheet by price range, minimum rating, brand, and in-stock status.
  - Dedicated search screen with category chips, recent search history, and popular suggestions.
- **Product Detail Experience**
  - Rounded image gallery pager with `1 / N` counter badge and clickable thumbnail strip.
  - Color/edition chips, size selectors, `48.dp`-accessible quantity stepper, assurance badges, alternating-row specifications table, verified customer reviews, and similar products carousel.
  - Elevated bottom action bar with live order savings calculation, **Add to Cart**, and **Buy Now**.
- **Shopping Cart & Wishlist**
  - Animated free-delivery progress tracker (`FREE` delivery at ₹999 or above).
  - Full cart quantity management, item removal, and itemized summary card displaying product discounts and total savings.
  - Persistent wishlist with one-tap **Move to Cart**.
- **Multi-Step Checkout & Orders**
  - Connected 4-step progress stepper: **Address → Summary → Payment → Confirmation**.
  - Demo payment interface (**Cash on Delivery**, **UPI Demo**, **Card Demo**) clearly labeled as simulated—no real charges or credentials are collected.
  - Unique order ID generation, order history list, and step-by-step order tracking timeline.
- **Account & Cloud Sync**
  - Opens directly into the full shopping experience in **Guest Demo Mode**—no login required on startup.
  - Cart items, wishlist favorites, saved addresses, and demo orders persist locally on-device via **Room Database**.
  - Optional **Sign In / Login** screen accessible from the **Profile** tab demonstrates Google Sign-In (Jetpack **Credential Manager** + **Firebase Authentication**) with **Cloud Firestore** sync.
  - Profile screen with avatar hero header, quick stats (`Orders`, `Wishlist`, `In Cart`), payment preferences, notifications toggle, Help & Support FAQs, and About screen.
- **100% Local Visual Assets**
  - All promotional banners and product category studio photos are stored directly in `app/src/main/res/drawable/` and loaded offline with **Coil 2**.
  - `resolveProductDrawableRes(...)` maps `local://` asset keys (and gracefully falls back by `productId` prefix or category for any legacy order records) so the app makes **zero external image network requests**.

---

## Tech Stack

| Layer | Technology |
| --- | --- |
| Language | Kotlin |
| UI Framework | Jetpack Compose + Material Design 3 |
| Architecture | MVVM (`ViewModel` + `StateFlow` / `collectAsStateWithLifecycle`) |
| Navigation | Navigation Compose (with animated screen transitions) |
| Image Loading | Coil 2 (`io.coil-kt:coil-compose`) loading local `R.drawable.*` assets |
| Authentication | Firebase Authentication + Google Sign-In (Jetpack Credential Manager) |
| Cloud Persistence | Cloud Firestore with user-scoped security rules |
| Local Storage | Room Database & DataStore Preferences |
| Build System | Gradle (Kotlin DSL) with Version Catalog (`gradle/libs.versions.toml`) |

---

## Project Structure

```text
app/src/main/
├── java/com/example/
│   ├── ShopSphereApp.kt                 # Application class & lazy AppContainer DI
│   ├── MainActivity.kt                  # Edge-to-edge host activity
│   ├── auth/
│   │   └── GoogleAuthHelper.kt          # Credential Manager Google Sign-In helper
│   ├── data/
│   │   ├── local/                       # Room database, DAOs, and DataStore prefs
│   │   ├── remote/                      # Firestore DTOs & error handling helpers
│   │   ├── repository/                  # Auth, Cart, Wishlist, Catalog & Order repos
│   │   └── sample/
│   │       └── SampleCatalogData.kt     # 32 curated products using local:// assets
│   ├── domain/
│   │   └── PricingCalculator.kt         # Totals, discounts, free delivery & formatting
│   ├── model/                           # Domain models & enums
│   ├── ui/
│   │   ├── components/
│   │   │   ├── CommonComponents.kt      # Logo, RatingBadge, PriceRow, BottomBar, Sheets
│   │   │   ├── ProductCard.kt           # ProductGridCard & ProductListCard
│   │   │   └── ProductImage.kt          # Coil 2 local drawable resolver & renderer
│   │   ├── navigation/                  # NavHost & route definitions
│   │   ├── screens/
│   │   │   ├── auth/                    # AuthGateScreen & auth views
│   │   │   ├── cart/                    # Shopping Cart & CartSummaryCard
│   │   │   ├── catalog/                 # Product Listing & Filter bottom sheet
│   │   │   ├── checkout/                # 4-step Checkout flow & confirmation
│   │   │   ├── detail/                  # Product Detail gallery, specs & reviews
│   │   │   ├── home/                    # Home discovery feed
│   │   │   ├── profile/                 # Profile, Addresses, Orders, Help & About
│   │   │   ├── search/                  # Search, history & category chips
│   │   │   └── wishlist/                # Saved favorites
│   │   └── theme/                       # Material 3 Color, Theme, Shape & Typography
│   └── viewmodel/                       # Feature ViewModels & UI state classes
└── res/drawable/
    ├── img_banner_tech_1795888052081.jpg
    ├── img_banner_fashion_1795888051733.jpg
    ├── img_banner_home_1795888053447.jpg
    ├── img_cat_shoes.jpg
    ├── img_cat_beauty.jpg
    ├── img_cat_sports.jpg
    ├── img_cat_accessories.jpg
    └── img_cat_books.jpg
```

---

## Local Asset Strategy

Every product in `SampleCatalogData.kt` references a local drawable key (e.g. `local://img_cat_shoes`) instead of a remote web URL. Multi-image product detail galleries pair the product's primary studio photo with a complementary local lifestyle image. All artwork is compiled into the APK inside `app/src/main/res/drawable/`, ensuring instant loading, crisp offline rendering, and zero dependency on third-party image CDNs.

---

## Firebase & Data Security

- User-owned collections live under `users/{uid}/` (`cartItems`, `wishlist`, `addresses`, `orders`).
- Access is authenticated through **Google Sign-In** (anonymous auth is intentionally disabled) and enforced by `firestore.rules`.
- Database schema documentation is stored in `firebase-blueprint.json`, with local emulator rules tests in `firestore.test.js`.

To run the Firestore security rules tests locally (when the Firebase CLI emulator is available):

```bash
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```

---

## Build & Run

1. Open the project in Android Studio (or run directly in Google AI Studio Build).
2. Ensure `app/google-services.json` is configured for your Firebase project with Google Sign-In enabled and your debug SHA-1 registered.
3. Build and install the debug APK:

```bash
./gradlew assembleDebug
```

> **Note:** Checkout payment methods (Cash on Delivery, UPI Demo, and Card Demo) are simulated for demonstration purposes only. No real payments are processed and no financial credentials are collected.

---

## About & Author

- **Version:** `1.1.2`
- **Made by:** **Paras Dhiman**
- **GitHub Profile:** https://github.com/Paras367
- **Repository:** https://github.com/Paras367/ShopSphere
- **Purpose:** This is a **Demo StoreFront** built by Paras Dhiman purely for **Kotlin development learning**.
